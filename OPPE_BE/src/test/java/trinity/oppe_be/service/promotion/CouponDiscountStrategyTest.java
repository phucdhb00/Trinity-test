package trinity.oppe_be.service.promotion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Coupon;
import trinity.oppe_be.domain.enums.CustomerType;
import trinity.oppe_be.domain.repository.CouponRepository;
import trinity.oppe_be.dto.response.AppliedDiscountDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponDiscountStrategyTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponDiscountStrategy strategy;

    private OrderCalculationContext ctxWithCoupon(String code) {
        return OrderCalculationContext.builder()
                .customerType(CustomerType.NORMAL)
                .items(List.of())
                .couponCode(code)
                .subtotal(BigDecimal.valueOf(250))
                .build();
    }

    @Test
    void isApplicable_validActiveCoupon_returnsTrue() {
        when(couponRepository.findByCodeAndActiveTrue("SUMMER10"))
                .thenReturn(Optional.of(Coupon.builder().code("SUMMER10")
                        .discountAmount(BigDecimal.TEN).active(true).build()));

        assertThat(strategy.isApplicable(ctxWithCoupon("SUMMER10"))).isTrue();
    }

    @Test
    void isApplicable_unknownCouponCode_returnsFalse() {
        when(couponRepository.findByCodeAndActiveTrue("INVALID"))
                .thenReturn(Optional.empty());

        assertThat(strategy.isApplicable(ctxWithCoupon("INVALID"))).isFalse();
    }

    @Test
    void isApplicable_nullCouponCode_returnsFalse() {
        assertThat(strategy.isApplicable(ctxWithCoupon(null))).isFalse();
    }

    @Test
    void isApplicable_blankCouponCode_returnsFalse() {
        assertThat(strategy.isApplicable(ctxWithCoupon("   "))).isFalse();
    }

    @Test
    void apply_summer10Coupon_returns10() {
        Coupon coupon = Coupon.builder().id(1L).code("SUMMER10")
                .discountAmount(new BigDecimal("10.00")).active(true).build();
        when(couponRepository.findByCodeAndActiveTrue("SUMMER10"))
                .thenReturn(Optional.of(coupon));

        AppliedDiscountDto result = strategy.apply(ctxWithCoupon("SUMMER10"));

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(result.getDescription()).contains("SUMMER10");
    }
}
