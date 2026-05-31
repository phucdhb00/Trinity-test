package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductDto {
    private Long id;
    private String sku;
    private String name;
    private BigDecimal price;
}
