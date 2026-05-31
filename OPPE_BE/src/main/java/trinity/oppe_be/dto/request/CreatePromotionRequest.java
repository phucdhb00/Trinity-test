package trinity.oppe_be.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import trinity.oppe_be.domain.enums.PromotionType;

import java.util.Map;

@Data
public class CreatePromotionRequest {

    @NotNull(message = "type is required")
    private PromotionType type;

    @NotBlank(message = "description is required")
    @Size(max = 255, message = "description must not exceed 255 characters")
    private String description;

    /**
     * Type-specific config parameters:
     *   PERCENTAGE_DISCOUNT / VIP_DISCOUNT: {"discountPercent": 10}
     *   BUY_X_GET_Y: {"buyX": 2, "freeY": 1}
     */
    @NotNull(message = "config is required")
    private Map<String, Object> config;
}
