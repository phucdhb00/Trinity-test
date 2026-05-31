package trinity.oppe_be.service.promotion;

import lombok.Builder;
import lombok.Getter;
import trinity.oppe_be.domain.enums.CustomerType;

import java.math.BigDecimal;
import java.util.List;

/**
 * Immutable value object passed to each PromotionStrategy.
 */
@Getter
@Builder
public class OrderCalculationContext {

    private final CustomerType customerType;
    private final List<ResolvedItem> items;
    private final String couponCode;
    private final BigDecimal subtotal;

    @Getter
    @Builder
    public static class ResolvedItem {
        private final String sku;
        private final BigDecimal price;
        private final Integer quantity;
    }
}
