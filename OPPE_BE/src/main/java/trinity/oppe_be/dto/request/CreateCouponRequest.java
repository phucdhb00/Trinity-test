package trinity.oppe_be.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateCouponRequest {

    @NotBlank(message = "code is required")
    @Size(max = 50, message = "code must not exceed 50 characters")
    private String code;

    @NotNull(message = "discountAmount is required")
    @DecimalMin(value = "0.01", message = "discountAmount must be greater than 0")
    private BigDecimal discountAmount;
}
