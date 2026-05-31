package trinity.oppe_be.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Order;
import trinity.oppe_be.domain.entity.OrderItem;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.repository.OrderRepository;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.response.OrderCalculateResponse;
import trinity.oppe_be.dto.response.OrderDto;
import trinity.oppe_be.dto.response.OrderItemDto;
import trinity.oppe_be.exception.ProductNotFoundException;
import trinity.oppe_be.service.interfaces.IOrderCalculationService;
import trinity.oppe_be.service.interfaces.IOrderCheckoutService;

import java.util.ArrayList;
import java.util.List;

/**
 * Checkout service: runs calculation, then persists Order + OrderItems.
 * Prices are always taken from the product catalog — never from the request.
 */
@Service
@RequiredArgsConstructor
public class OrderCheckoutService implements IOrderCheckoutService {

    private final IOrderCalculationService orderCalculationService;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderDto checkout(OrderCalculateRequest req) {
        // Calculate pricing (validates all SKUs exist, applies promotions)
        OrderCalculateResponse calcResult = orderCalculationService.calculate(req);

        // Build Order entity
        Order order = Order.builder()
                .customerType(req.getCustomerType())
                .couponCode(req.getCouponCode())
                .subtotal(calcResult.getSubtotal())
                .discount(calcResult.getDiscount())
                .finalPrice(calcResult.getFinalPrice())
                .items(new ArrayList<>())
                .build();

        // Build OrderItem entities with snapshot prices from product catalog
        req.getItems().forEach(itemReq -> {
            Product product = productRepository.findBySku(itemReq.getSku())
                    .orElseThrow(() -> new ProductNotFoundException(itemReq.getSku()));
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .sku(itemReq.getSku())
                    .price(product.getPrice())
                    .quantity(itemReq.getQuantity())
                    .build();
            order.getItems().add(item);
        });

        Order saved = orderRepository.save(order);
        return toDto(saved);
    }

    private OrderDto toDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(i -> OrderItemDto.builder()
                        .id(i.getId())
                        .sku(i.getSku())
                        .price(i.getPrice())
                        .quantity(i.getQuantity())
                        .build())
                .toList();

        return OrderDto.builder()
                .id(order.getId())
                .customerType(order.getCustomerType())
                .couponCode(order.getCouponCode())
                .subtotal(order.getSubtotal())
                .discount(order.getDiscount())
                .finalPrice(order.getFinalPrice())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
