package trinity.oppe_be.service.promotion;

import trinity.oppe_be.dto.response.AppliedDiscountDto;

/**
 * Strategy Pattern interface — each implementation handles one promotion type.
 * Spring collects all beans implementing this interface and injects them as a
 * List<PromotionStrategy> into OrderCalculationService.
 */
public interface PromotionStrategy {

    /**
     * Returns true if this strategy can fire for the given context.
     * The strategy is responsible for checking both the promotion's active flag
     * (via the DB query that loaded it) and any runtime conditions (e.g. VIP tier).
     */
    boolean isApplicable(OrderCalculationContext ctx);

    /**
     * Computes and returns the discount for this promotion.
     * Called only when isApplicable() returns true.
     */
    AppliedDiscountDto apply(OrderCalculationContext ctx);
}
