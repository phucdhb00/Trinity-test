package trinity.oppe_be.service.promotion;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Promotion;
import trinity.oppe_be.domain.enums.CustomerType;
import trinity.oppe_be.domain.enums.PromotionType;
import trinity.oppe_be.domain.repository.PromotionRepository;
import trinity.oppe_be.dto.response.AppliedDiscountDto;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuyXGetYStrategyTest {

    @Mock
    private PromotionRepository promotionRepository;

    private BuyXGetYStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new BuyXGetYStrategy(promotionRepository, new ObjectMapper());
    }

    private Promotion buy2Get1Promo() {
        return Promotion.builder()
                .id(2L)
                .type(PromotionType.BUY_X_GET_Y)
                .description("Buy 2 Get 1 Free")
                .config("{\"buyX\": 2, \"freeY\": 1}")
                .active(true)
                .build();
    }

    private OrderCalculationContext.ResolvedItem item(String sku, double price, int qty) {
        return OrderCalculationContext.ResolvedItem.builder()
                .sku(sku).price(BigDecimal.valueOf(price)).quantity(qty).build();
    }

    private OrderCalculationContext ctx(List<OrderCalculationContext.ResolvedItem> items) {
        BigDecimal subtotal = items.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return OrderCalculationContext.builder()
                .customerType(CustomerType.NORMAL)
                .items(items)
                .subtotal(subtotal)
                .build();
    }

    @Test
    void buy2Get1_qty3_gives1Free() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(buy2Get1Promo()));
        // qty=3, divisor=3, freeCount=3/3*1=1, discount=1*100=100
        OrderCalculationContext context = ctx(List.of(item("A100", 100.0, 3)));

        AppliedDiscountDto result = strategy.apply(context);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void buy2Get1_qty6_gives2Free() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(buy2Get1Promo()));
        // qty=6, freeCount=6/3*1=2, discount=200
        OrderCalculationContext context = ctx(List.of(item("A100", 100.0, 6)));

        AppliedDiscountDto result = strategy.apply(context);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
    }

    @Test
    void buy2Get1_qty9_gives3Free() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(buy2Get1Promo()));
        OrderCalculationContext context = ctx(List.of(item("A100", 100.0, 9)));

        AppliedDiscountDto result = strategy.apply(context);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("300.00"));
    }

    @Test
    void buy2Get1_qty2_gives0Free() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(buy2Get1Promo()));
        // qty=2, freeCount=2/3*1=0 (integer division)
        OrderCalculationContext context = ctx(List.of(item("A100", 100.0, 2)));

        AppliedDiscountDto result = strategy.apply(context);

        assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void multipleSkus_discountSummedAcrossAll() {
        when(promotionRepository.findByActiveTrue()).thenReturn(List.of(buy2Get1Promo()));
        // A100: qty=3 → 1 free @ 100 = 100
        // B200: qty=6 → 2 free @ 50 = 100
        // total = 200
        OrderCalculationContext context = ctx(List.of(
                item("A100", 100.0, 3),
                item("B200", 50.0, 6)
        ));

        AppliedDiscountDto result = strategy.apply(context);

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
    }
}
