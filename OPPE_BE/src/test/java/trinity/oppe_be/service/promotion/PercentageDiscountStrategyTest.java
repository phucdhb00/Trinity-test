package trinity.oppe_be.service.promotion;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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
class PercentageDiscountStrategyTest {

    @Mock
    private PromotionRepository promotionRepository;

    @InjectMocks
    private PercentageDiscountStrategy strategy;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // Inject real ObjectMapper
        strategy = new PercentageDiscountStrategy(promotionRepository, objectMapper);
    }

    private Promotion buildPromotion(String config) {
        return Promotion.builder()
                .id(1L)
                .type(PromotionType.PERCENTAGE_DISCOUNT)
                .description("10% off order total")
                .config(config)
                .active(true)
                .build();
    }

    private OrderCalculationContext buildCtx(double subtotal) {
        return OrderCalculationContext.builder()
                .customerType(CustomerType.NORMAL)
                .items(List.of())
                .subtotal(BigDecimal.valueOf(subtotal))
                .build();
    }

    @Test
    void isApplicable_whenActivePromotionExists_returnsTrue() {
        when(promotionRepository.findByActiveTrue())
                .thenReturn(List.of(buildPromotion("{\"discountPercent\": 10}")));

        assertThat(strategy.isApplicable(buildCtx(250))).isTrue();
    }

    @Test
    void isApplicable_whenNoActivePromotion_returnsFalse() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of());

        assertThat(strategy.isApplicable(buildCtx(250))).isFalse();
    }

    @Test
    void apply_10percentOn250_returns25() {
        Promotion promo = buildPromotion("{\"discountPercent\": 10}");
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(promo));

        AppliedDiscountDto result = strategy.apply(buildCtx(250));

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("25.00"));
        assertThat(result.getDescription()).isEqualTo("10% off order total");
    }

    @Test
    void apply_usesHalfUpRounding() {
        Promotion promo = buildPromotion("{\"discountPercent\": 10}");
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(promo));

        // 10% of 123.456 = 12.3456 → rounds to 12.35
        AppliedDiscountDto result = strategy.apply(buildCtx(123.456));
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("12.35"));
    }
}
