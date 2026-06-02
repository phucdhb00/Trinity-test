package trinity.oppe_be.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Order;
import trinity.oppe_be.domain.entity.OrderItem;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.enums.CustomerType;
import trinity.oppe_be.domain.repository.OrderRepository;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.request.OrderItemRequest;
import trinity.oppe_be.dto.response.OrderCalculateResponse;
import trinity.oppe_be.dto.response.OrderDto;
import trinity.oppe_be.exception.ProductNotFoundException;
import trinity.oppe_be.service.interfaces.IOrderCalculationService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderCheckoutServiceTest {

    @Mock
    private IOrderCalculationService orderCalculationService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    private OrderCheckoutService service;

    @BeforeEach
    void setUp() {
        service = new OrderCheckoutService(orderCalculationService, orderRepository, productRepository);
    }

    @Test
    void checkout_persistsOrderUsingCatalogPrices() {
        OrderCalculateRequest request = request();
        OrderCalculateResponse calcResponse = OrderCalculateResponse.builder()
                .subtotal(new BigDecimal("250.00"))
                .discount(new BigDecimal("15.00"))
                .finalPrice(new BigDecimal("235.00"))
                .appliedDiscounts(List.of())
                .build();

        when(orderCalculationService.calculate(request)).thenReturn(calcResponse);
        when(productRepository.findBySku("A100")).thenReturn(Optional.of(product("A100", "100.00")));
        when(productRepository.findBySku("B200")).thenReturn(Optional.of(product("B200", "50.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(100L);
            for (int i = 0; i < order.getItems().size(); i++) {
                order.getItems().get(i).setId((long) (i + 1));
            }
            return order;
        });

        OrderDto result = service.checkout(request);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertThat(saved.getSubtotal()).isEqualByComparingTo("250.00");
        assertThat(saved.getItems()).hasSize(2);

        assertThat(saved.getItems().get(0).getPrice()).isEqualByComparingTo("100.00");
        assertThat(saved.getItems().get(1).getPrice()).isEqualByComparingTo("50.00");

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getFinalPrice()).isEqualByComparingTo("235.00");
        assertThat(result.getItems()).extracting("sku").containsExactly("A100", "B200");
    }

    @Test
    void checkout_throwsWhenProductIsMissing() {
        OrderCalculateRequest request = request();
        when(orderCalculationService.calculate(request)).thenReturn(OrderCalculateResponse.builder()
                .subtotal(new BigDecimal("250.00"))
                .discount(BigDecimal.ZERO)
                .finalPrice(new BigDecimal("250.00"))
                .appliedDiscounts(List.of())
                .build());
        when(productRepository.findBySku("A100")).thenReturn(Optional.of(product("A100", "100.00")));
        when(productRepository.findBySku("B200")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.checkout(request))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("B200");
    }

    private OrderCalculateRequest request() {
        OrderItemRequest item1 = new OrderItemRequest();
        item1.setSku("A100");
        item1.setQuantity(2);

        OrderItemRequest item2 = new OrderItemRequest();
        item2.setSku("B200");
        item2.setQuantity(1);

        OrderCalculateRequest request = new OrderCalculateRequest();
        request.setCustomerType(CustomerType.NORMAL);
        request.setItems(List.of(item1, item2));
        return request;
    }

    private Product product(String sku, String price) {
        return Product.builder()
                .sku(sku)
                .name(sku)
                .price(new BigDecimal(price))
                .build();
    }
}
