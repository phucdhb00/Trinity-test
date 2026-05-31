package trinity.oppe_be.service.promotion;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import trinity.oppe_be.domain.entity.Coupon;
import trinity.oppe_be.domain.repository.CouponRepository;
import trinity.oppe_be.dto.response.AppliedDiscountDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Strategy: fixed-amount coupon discount.
 * Looks up coupon code in DB. Silently skips (returns zero) if no code provided or code is inactive.
 */
@Component
@RequiredArgsConstructor
public class CouponDiscountStrategy implements PromotionStrategy {

    private final CouponRepository couponRepository;

    @Override
    public boolean isApplicable(OrderCalculationContext ctx) {
        if (ctx.getCouponCode() == null || ctx.getCouponCode().isBlank()) {
            return false;
        }
        return couponRepository.findByCodeAndActiveTrue(ctx.getCouponCode()).isPresent();
    }

    @Override
    public AppliedDiscountDto apply(OrderCalculationContext ctx) {
        Optional<Coupon> coupon = couponRepository.findByCodeAndActiveTrue(ctx.getCouponCode());
        BigDecimal discount = coupon
                .map(c -> c.getDiscountAmount().setScale(2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);

        return AppliedDiscountDto.builder()
                .description("Coupon " + ctx.getCouponCode())
                .amount(discount)
                .build();
    }
}
