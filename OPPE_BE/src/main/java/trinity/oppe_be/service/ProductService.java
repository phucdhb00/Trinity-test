package trinity.oppe_be.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.dto.request.CreateProductRequest;
import trinity.oppe_be.dto.response.ProductDto;
import trinity.oppe_be.exception.ProductNotFoundException;
import trinity.oppe_be.service.interfaces.IProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductDto> listAll() {
        return productRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        return productRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ProductNotFoundException("id=" + id));
    }

    @Transactional
    public ProductDto create(CreateProductRequest req) {
        Product product = Product.builder()
                .sku(req.getSku())
                .name(req.getName())
                .price(req.getPrice())
                .build();
        return toDto(productRepository.save(product));
    }

    private ProductDto toDto(Product p) {
        return ProductDto.builder()
                .id(p.getId())
                .sku(p.getSku())
                .name(p.getName())
                .price(p.getPrice())
                .build();
    }
}
