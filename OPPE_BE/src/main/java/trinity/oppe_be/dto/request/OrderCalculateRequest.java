package trinity.oppe_be.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import trinity.oppe_be.domain.enums.CustomerType;

import java.util.List;

@Data
public class OrderCalculateRequest {

    @NotNull(message = "customerType is required")
    private CustomerType customerType;

    @NotNull(message = "items are required")
    @NotEmpty(message = "items must not be empty")
    @Valid
    private List<OrderItemRequest> items;

    @Size(max = 50, message = "couponCode must not exceed 50 characters")
    private String couponCode;
}
