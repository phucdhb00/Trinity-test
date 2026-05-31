package trinity.oppe_be.service.interfaces;

import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.response.OrderDto;

/**
 * Interface for Order Checkout Service
 * Handles complete order checkout: calculation + persistence
 */
public interface IOrderCheckoutService {

    /**
     * Process order checkout: calculate pricing and save order to database
     * @param req Order request with items and customer information
     * @return Persisted order DTO with ID and timestamps
     */
    OrderDto checkout(OrderCalculateRequest req);
}

