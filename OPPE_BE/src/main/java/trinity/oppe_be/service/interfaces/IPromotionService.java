package trinity.oppe_be.service.interfaces;

import trinity.oppe_be.dto.request.CreatePromotionRequest;
import trinity.oppe_be.dto.response.PromotionDto;

import java.util.List;

/**
 * Interface for Promotion Service
 * Handles promotion operations: list, retrieve, create, and delete promotions
 */
public interface IPromotionService {

    /**
     * Get all active promotions
     * @return List of all promotions
     */
    List<PromotionDto> listAll();

    /**
     * Get promotion by ID
     * @param id Promotion ID
     * @return Promotion DTO
     */
    PromotionDto getById(Long id);

    /**
     * Create new promotion
     * @param req Promotion creation request
     * @return Created promotion DTO
     */
    PromotionDto create(CreatePromotionRequest req);

    /**
     * Deactivate promotion by ID
     * @param id Promotion ID
     */
    void delete(Long id);
}

