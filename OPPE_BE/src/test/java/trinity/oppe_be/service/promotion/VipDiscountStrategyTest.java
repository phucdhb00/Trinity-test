package trinity.oppe_be.service.promotion;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Promotion;
import trinity.oppe_be.domain.enums.CustomerType;
import trinity.oppe_be.domain.enums.PromotionType;
import trinity.oppe_be.domain.repository.PromotionRepository;
import trinity.oppe_be.dto.response.AppliedDiscountDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VipDiscountStrategyTest {

    @Mock
    private PromotionRepository promotionRepository;

    private VipDiscountStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new VipDiscountStrategy(promotionRepository, new ObjectMapper());
    }

    private Promotion vipPromo() {
        return Promotion.builder()
                .id(3L)
                .type(PromotionType.VIP_DISCOUNT)
                .description("VIP customer extra 5% discount")
                .config("{\"discountPercent\": 5}")
                .active(true)
                .build();
    }

    private OrderCalculationContext ctxFor(CustomerType type, double subtotal) {
        return OrderCalculationContext.builder()
                .customerType(type)
                .items(List.of())
                .subtotal(BigDecimal.valueOf(subtotal))
                .build();
    }

    @Test
    void isApplicable_vipWithActivePromo_returnsTrue() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(vipPromo()));
        assertThat(strategy.isApplicable(ctxFor(CustomerType.VIP, 250))).isTrue();
    }

    @Test
    void isApplicable_normalCustomer_returnsFalse_withoutQueryingDb() {
        // No DB call expected because customerType check short-circuits
        assertThat(strategy.isApplicable(ctxFor(CustomerType.NORMAL, 250))).isFalse();
    }

    @Test
    void apply_vip5percentOn250_returns12point50() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(vipPromo()));

        AppliedDiscountDto result = strategy.apply(ctxFor(CustomerType.VIP, 250));

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("12.50"));
        assertThat(result.getDescription()).contains("VIP");
    }
}
