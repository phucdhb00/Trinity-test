package trinity.oppe_be.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trinity.oppe_be.domain.entity.Coupon;
import trinity.oppe_be.domain.repository.CouponRepository;
import trinity.oppe_be.dto.request.CreateCouponRequest;
import trinity.oppe_be.dto.response.CouponDto;
import trinity.oppe_be.exception.CouponNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    private CouponService service;

    @BeforeEach
    void setUp() {
        service = new CouponService(couponRepository);
    }

    @Test
    void listAll_mapsCouponsToDtos() {
        when(couponRepository.findAll()).thenReturn(List.of(
                coupon(1L, "SUMMER10", "10.00", true),
                coupon(2L, "WELCOME", "5.00", false)
        ));

        List<CouponDto> result = service.listAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("SUMMER10");
        assertThat(result.get(1).isActive()).isFalse();
    }

    @Test
    void getById_returnsDto_whenCouponExists() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(
                coupon(1L, "SUMMER10", "10.00", true)
        ));

        CouponDto result = service.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDiscountAmount()).isEqualByComparingTo("10.00");
    }

    @Test
    void getById_throws_whenCouponDoesNotExist() {
        when(couponRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(42L))
                .isInstanceOf(CouponNotFoundException.class)
                .hasMessageContaining("id=42");
    }

    @Test
    void create_uppercasesCouponCodeAndSavesIt() {
        CreateCouponRequest request = new CreateCouponRequest();
        request.setCode("summer10");
        request.setDiscountAmount(new BigDecimal("10.00"));

        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> {
            Coupon coupon = invocation.getArgument(0);
            coupon.setId(7L);
            return coupon;
        });

        CouponDto result = service.create(request);

        ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponRepository).save(captor.capture());
        assertThat(captor.getValue().getCode()).isEqualTo("SUMMER10");
        assertThat(result.getId()).isEqualTo(7L);
        assertThat(result.getCode()).isEqualTo("SUMMER10");
    }

    @Test
    void delete_marksCouponInactiveAndPersistsIt() {
        Coupon coupon = coupon(5L, "SUMMER10", "10.00", true);
        when(couponRepository.findById(5L)).thenReturn(Optional.of(coupon));

        service.delete(5L);

        ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    private Coupon coupon(Long id, String code, String amount, boolean active) {
        return Coupon.builder()
                .id(id)
                .code(code)
                .discountAmount(new BigDecimal(amount))
                .active(active)
                .build();
    }
}
