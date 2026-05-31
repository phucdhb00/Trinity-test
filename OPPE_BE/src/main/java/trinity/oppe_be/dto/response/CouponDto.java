package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CouponDto {
    private Long id;
    private String code;
    private BigDecimal discountAmount;
    private boolean active;
}
