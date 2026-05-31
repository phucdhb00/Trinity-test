package trinity.oppe_be.service.promotion;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import trinity.oppe_be.domain.entity.Promotion;
import trinity.oppe_be.domain.enums.PromotionType;
import trinity.oppe_be.domain.repository.PromotionRepository;
import trinity.oppe_be.dto.response.AppliedDiscountDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Strategy: 10% (or N%) off the order subtotal.
 * Config JSON: {"discountPercent": 10}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PercentageDiscountStrategy implements PromotionStrategy {

    private final PromotionRepository promotionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public boolean isApplicable(OrderCalculationContext ctx) {
        return promotionRepository.findByActiveTrue()
                .stream()
                .anyMatch(p -> p.getType() == PromotionType.PERCENTAGE_DISCOUNT);
    }

    @Override
    public AppliedDiscountDto apply(OrderCalculationContext ctx) {
        Promotion promotion = promotionRepository.findByActiveTrue()
                .stream()
                .filter(p -> p.getType() == PromotionType.PERCENTAGE_DISCOUNT)
                .findFirst()
                .orElseThrow();

        Map<String, Object> config = parseConfig(promotion.getConfig());
        BigDecimal discountPercent = new BigDecimal(config.get("discountPercent").toString());
        BigDecimal amount = ctx.getSubtotal()
                .multiply(discountPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return AppliedDiscountDto.builder()
                .description(promotion.getDescription())
                .amount(amount)
                .build();
    }

    private Map<String, Object> parseConfig(String configJson) {
        try {
            return objectMapper.readValue(configJson, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to parse promotion config: {}", configJson, e);
            throw new IllegalStateException("Invalid promotion config", e);
        }
    }
}
