package trinity.oppe_be.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Product;
import trinity.oppe_be.domain.repository.ProductRepository;
import trinity.oppe_be.domain.enums.CustomerType;
import trinity.oppe_be.dto.request.OrderCalculateRequest;
import trinity.oppe_be.dto.request.OrderItemRequest;
import trinity.oppe_be.dto.response.OrderCalculateResponse;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test: loads full Spring context with H2 + Flyway migrations.
 * Verifies end-to-end calculation with all seeded promotions active.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderCalculationServiceTest {

    @Autowired
    private OrderCalculationService orderCalculationService;

    @Autowired
    private ProductRepository productRepository;

    private void seedProducts() {
        // Seeds match V2 migration — already present via Flyway on H2
        // If not seeded (H2 doesn't support JSONB ::jsonb cast), add manually:
        if (productRepository.findBySku("A100").isEmpty()) {
            productRepository.save(Product.builder().sku("A100").name("Product Alpha")
                    .price(new BigDecimal("100.00")).build());
        }
        if (productRepository.findBySku("B200").isEmpty()) {
            productRepository.save(Product.builder().sku("B200").name("Product Beta")
                    .price(new BigDecimal("50.00")).build());
        }
    }

    private OrderItemRequest item(String sku, int qty) {
        OrderItemRequest req = new OrderItemRequest();
        req.setSku(sku);
        req.setQuantity(qty);
        return req;
    }

    @Test
    void calculate_subtotalIsComputedFromDbPrices() {
        seedProducts();
        OrderCalculateRequest req = new OrderCalculateRequest();
        req.setCustomerType(CustomerType.NORMAL);
        req.setItems(List.of(item("A100", 2), item("B200", 1)));

        OrderCalculateResponse result = orderCalculationService.calculate(req);

        // A100×2=200 + B200×1=50 = 250
        assertThat(result.getSubtotal()).isEqualByComparingTo(new BigDecimal("250.00"));
    }

    @Test
    void calculate_finalPriceIsNeverNegative() {
        seedProducts();
        OrderCalculateRequest req = new OrderCalculateRequest();
        req.setCustomerType(CustomerType.VIP);
        req.setCouponCode("SUMMER10");
        req.setItems(List.of(item("B200", 1)));  // subtotal=50

        OrderCalculateResponse result = orderCalculationService.calculate(req);

        assertThat(result.getFinalPrice()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    void calculate_normalCustomer_noVipDiscount() {
        seedProducts();
        OrderCalculateRequest req = new OrderCalculateRequest();
        req.setCustomerType(CustomerType.NORMAL);
        req.setItems(List.of(item("A100", 1))); // subtotal = 100

        OrderCalculateResponse result = orderCalculationService.calculate(req);

        boolean vipApplied = result.getAppliedDiscounts().stream()
                .anyMatch(d -> d.getDescription().toLowerCase().contains("vip"));
        assertThat(vipApplied).isFalse();
    }

    @Test
    void calculate_discountsSumCorrectly() {
        seedProducts();
        OrderCalculateRequest req = new OrderCalculateRequest();
        req.setCustomerType(CustomerType.NORMAL);
        req.setItems(List.of(item("A100", 2), item("B200", 1)));

        OrderCalculateResponse result = orderCalculationService.calculate(req);

        BigDecimal expectedFinal = result.getSubtotal().subtract(result.getDiscount());
        assertThat(result.getFinalPrice()).isEqualByComparingTo(expectedFinal);
    }
}
