package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderItemDto {
    private Long id;
    private String sku;
    private BigDecimal price;
    private Integer quantity;
}
