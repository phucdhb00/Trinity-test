package trinity.oppe_be.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trinity.oppe_be.dto.request.CreatePromotionRequest;
import trinity.oppe_be.dto.response.PromotionDto;
import trinity.oppe_be.service.interfaces.IPromotionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotions", description = "Promotion management")
public class PromotionController {

    private final IPromotionService promotionService;

    @GetMapping
    @Operation(summary = "List all promotions")
    public ResponseEntity<List<PromotionDto>> listAll() {
        return ResponseEntity.ok(promotionService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get promotion by ID")
    public ResponseEntity<PromotionDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(promotionService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new promotion")
    public ResponseEntity<PromotionDto> create(@Valid @RequestBody CreatePromotionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(promotionService.create(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a promotion (sets active=false)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
