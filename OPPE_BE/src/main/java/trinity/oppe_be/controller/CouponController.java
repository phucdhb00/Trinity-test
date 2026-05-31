package trinity.oppe_be.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trinity.oppe_be.dto.request.CreateCouponRequest;
import trinity.oppe_be.dto.response.CouponDto;
import trinity.oppe_be.service.interfaces.ICouponService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Coupon management")
public class CouponController {

    private final ICouponService couponService;

    @GetMapping
    @Operation(summary = "List all coupons")
    public ResponseEntity<List<CouponDto>> listAll() {
        return ResponseEntity.ok(couponService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get coupon by ID")
    public ResponseEntity<CouponDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(couponService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new coupon")
    public ResponseEntity<CouponDto> create(@Valid @RequestBody CreateCouponRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(couponService.create(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a coupon (sets active=false)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
