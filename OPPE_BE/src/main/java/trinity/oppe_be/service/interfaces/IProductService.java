package trinity.oppe_be.service.interfaces;

import trinity.oppe_be.dto.request.CreateProductRequest;
import trinity.oppe_be.dto.response.ProductDto;

import java.util.List;

/**
 * Interface for Product Service
 * Handles product catalog operations: list, retrieve, and create products
 */
public interface IProductService {

    /**
     * Get all products
     * @return List of all products
     */
    List<ProductDto> listAll();

    /**
     * Get product by ID
     * @param id Product ID
     * @return Product DTO
     */
    ProductDto getById(Long id);

    /**
     * Create new product
     * @param req Product creation request
     * @return Created product DTO
     */
    ProductDto create(CreateProductRequest req);
}

