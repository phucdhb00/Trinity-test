package trinity.oppe_be.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.request.OrderItemRequest;
import trinity.oppe_be.dto.response.AppliedDiscountDto;
import trinity.oppe_be.dto.response.OrderCalculateResponse;
import trinity.oppe_be.exception.ProductNotFoundException;
import trinity.oppe_be.service.interfaces.IOrderCalculationService;
import trinity.oppe_be.service.promotion.OrderCalculationContext;
import trinity.oppe_be.service.promotion.PromotionStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Core service that orchestrates order price calculation.
 *
 * Design: Strategy Pattern
 * All PromotionStrategy beans are injected by Spring as a List.
 * Each strategy independently decides if it is applicable and computes its discount.
 * No persistence — this is a pure calculation service.
 */
@Service
@RequiredArgsConstructor
public class OrderCalculationService implements IOrderCalculationService {

    private final ProductRepository productRepository;
    private final List<PromotionStrategy> promotionStrategies;

    @Transactional(readOnly = true)
    public OrderCalculateResponse calculate(OrderCalculateRequest req) {
        // 1. Resolve items from DB (price comes from product catalog, not request)
        List<OrderCalculationContext.ResolvedItem> resolvedItems = resolveItems(req.getItems());

        // 2. Compute subtotal
        BigDecimal subtotal = resolvedItems.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // 3. Build context
        OrderCalculationContext ctx = OrderCalculationContext.builder()
                .customerType(req.getCustomerType())
                .items(resolvedItems)
                .couponCode(req.getCouponCode() != null ? req.getCouponCode().toUpperCase() : null)
                .subtotal(subtotal)
                .build();

        // 4. Apply all applicable strategies
        List<AppliedDiscountDto> appliedDiscounts = new ArrayList<>();
        for (PromotionStrategy strategy : promotionStrategies) {
            if (strategy.isApplicable(ctx)) {
                AppliedDiscountDto discount = strategy.apply(ctx);
                if (discount.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    appliedDiscounts.add(discount);
                }
            }
        }

        // 5. Sum total discount and compute final price
        BigDecimal totalDiscount = appliedDiscounts.stream()
                .map(AppliedDiscountDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalPrice = subtotal.subtract(totalDiscount)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return OrderCalculateResponse.builder()
                .subtotal(subtotal)
                .discount(totalDiscount)
                .finalPrice(finalPrice)
                .appliedDiscounts(appliedDiscounts)
                .build();
    }

    private List<OrderCalculationContext.ResolvedItem> resolveItems(List<OrderItemRequest> items) {
        return items.stream()
                .map(item -> {
                    Product product = productRepository.findBySku(item.getSku())
                            .orElseThrow(() -> new ProductNotFoundException(item.getSku()));
                    return OrderCalculationContext.ResolvedItem.builder()
                            .sku(item.getSku())
                            .price(product.getPrice())
                            .quantity(item.getQuantity())
                            .build();
                })
                .toList();
    }
}
