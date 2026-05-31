package trinity.oppe_be.service.interfaces;

import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.response.OrderCalculateResponse;

/**
 * Interface for Order Calculation Service
 * Handles order price calculations with promotions and discounts
 * Pure calculation service - no persistence
 */
public interface IOrderCalculationService {

    /**
     * Calculate order total with all applicable promotions and discounts
     * @param req Order calculation request containing items and customer info
     * @return Detailed order calculation response with breakdown of discounts
     */
    OrderCalculateResponse calculate(OrderCalculateRequest req);
}

