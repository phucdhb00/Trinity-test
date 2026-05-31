package trinity.oppe_be.dto.response;

import lombok.Builder;
import lombok.Data;
import trinity.oppe_be.domain.enums.CustomerType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderDto {
    private Long id;
    private CustomerType customerType;
    private String couponCode;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal finalPrice;
    private LocalDateTime createdAt;
    private List<OrderItemDto> items;
}
