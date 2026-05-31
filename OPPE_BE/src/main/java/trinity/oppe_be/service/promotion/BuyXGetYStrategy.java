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
 * Strategy: Buy X get Y free per individual SKU.
 * Config JSON: {"buyX": 2, "freeY": 1}
 *
 * Formula: freeCount = quantity / (buyX + freeY) * freeY  (integer division)
 * Example (Buy 2 Get 1):
 *   qty=3  → 3 / 3 * 1 = 1 free
 *   qty=6  → 6 / 3 * 1 = 2 free
 *   qty=9  → 9 / 3 * 1 = 3 free
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BuyXGetYStrategy implements PromotionStrategy {

    private final PromotionRepository promotionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public boolean isApplicable(OrderCalculationContext ctx) {
        return promotionRepository.findByActiveTrue()
                .stream()
                .anyMatch(p -> p.getType() == PromotionType.BUY_X_GET_Y);
    }

    @Override
    public AppliedDiscountDto apply(OrderCalculationContext ctx) {
        Promotion promotion = promotionRepository.findByActiveTrue()
                .stream()
                .filter(p -> p.getType() == PromotionType.BUY_X_GET_Y)
                .findFirst()
                .orElseThrow();

        Map<String, Object> config = parseConfig(promotion.getConfig());
        int buyX = Integer.parseInt(config.get("buyX").toString());
        int freeY = Integer.parseInt(config.get("freeY").toString());
        int divisor = buyX + freeY;

        BigDecimal totalDiscount = BigDecimal.ZERO;
        for (OrderCalculationContext.ResolvedItem item : ctx.getItems()) {
            int freeCount = (item.getQuantity() / divisor) * freeY;
            if (freeCount > 0) {
                totalDiscount = totalDiscount.add(
                        item.getPrice().multiply(BigDecimal.valueOf(freeCount))
                );
            }
        }
        totalDiscount = totalDiscount.setScale(2, RoundingMode.HALF_UP);

        return AppliedDiscountDto.builder()
                .description(promotion.getDescription())
                .amount(totalDiscount)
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
