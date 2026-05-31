package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;
import trinity.oppe_be.domain.enums.PromotionType;

import java.util.Map;

@Data
@Builder
public class PromotionDto {
    private Long id;
    private PromotionType type;
    private String description;
    private Map<String, Object> config;
    private boolean active;
}
