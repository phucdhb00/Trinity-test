package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrderCalculateResponse {
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal finalPrice;
    private List<AppliedDiscountDto> appliedDiscounts;
}
