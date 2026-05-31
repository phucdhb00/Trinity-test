package trinity.oppe_be.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.response.OrderCalculateResponse;
import trinity.oppe_be.dto.response.OrderDto;
import trinity.oppe_be.service.interfaces.IOrderCalculationService;
import trinity.oppe_be.service.interfaces.IOrderCheckoutService;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order calculation and checkout")
public class OrderController {

    private final IOrderCalculationService orderCalculationService;
    private final IOrderCheckoutService orderCheckoutService;

    @PostMapping("/calculate")
    @Operation(summary = "Calculate order price without saving")
    public ResponseEntity<OrderCalculateResponse> calculate(
            @Valid @RequestBody OrderCalculateRequest request) {
        return ResponseEntity.ok(orderCalculationService.calculate(request));
    }

    @PostMapping
    @Operation(summary = "Checkout: calculate and persist the order")
    public ResponseEntity<OrderDto> checkout(
            @Valid @RequestBody OrderCalculateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderCheckoutService.checkout(request));
    }
}
