package trinity.oppe_be.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.dto.request.CreateProductRequest;
import trinity.oppe_be.dto.response.ProductDto;
import trinity.oppe_be.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(productRepository);
    }

    @Test
    void listAll_mapsProductsToDtos() {
        when(productRepository.findAll()).thenReturn(List.of(
                product(1L, "A100", "Alpha", "100.00"),
                product(2L, "B200", "Beta", "50.00")
        ));

        List<ProductDto> result = service.listAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSku()).isEqualTo("A100");
        assertThat(result.get(1).getPrice()).isEqualByComparingTo("50.00");
    }

    @Test
    void getById_returnsDto_whenProductExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(
                product(1L, "A100", "Alpha", "100.00")
        ));

        ProductDto result = service.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Alpha");
    }

    @Test
    void getById_throws_whenProductDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("id=99");
    }

    @Test
    void create_savesProductAndReturnsDto() {
        CreateProductRequest request = new CreateProductRequest();
        request.setSku("a100");
        request.setName("Alpha");
        request.setPrice(new BigDecimal("100.00"));

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(10L);
            return product;
        });

        ProductDto result = service.create(request);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getSku()).isEqualTo("a100");
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getPrice()).isEqualByComparingTo("100.00");
    }

    private Product product(Long id, String sku, String name, String price) {
        return Product.builder()
                .id(id)
                .sku(sku)
                .name(name)
                .price(new BigDecimal(price))
                .build();
    }
}
