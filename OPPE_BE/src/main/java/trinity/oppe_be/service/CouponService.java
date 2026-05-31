package trinity.oppe_be.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trinity.oppe_be.domain.entity.Coupon;
import trinity.oppe_be.domain.repository.CouponRepository;
import trinity.oppe_be.dto.request.CreateCouponRequest;
import trinity.oppe_be.dto.response.CouponDto;
import trinity.oppe_be.exception.CouponNotFoundException;
import trinity.oppe_be.service.interfaces.ICouponService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService implements ICouponService {

    private final CouponRepository couponRepository;

    @Transactional(readOnly = true)
    public List<CouponDto> listAll() {
        return couponRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponDto getById(Long id) {
        return couponRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new CouponNotFoundException("id=" + id));
    }

    @Transactional
    public CouponDto create(CreateCouponRequest req) {
        Coupon coupon = Coupon.builder()
                .code(req.getCode().toUpperCase())
                .discountAmount(req.getDiscountAmount())
                .active(true)
                .build();
        return toDto(couponRepository.save(coupon));
    }

    @Transactional
    public void delete(Long id) {
        Coupon c = couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException("id=" + id));
        c.setActive(false);
        couponRepository.save(c);
    }

    private CouponDto toDto(Coupon c) {
        return CouponDto.builder()
                .id(c.getId())
                .code(c.getCode())
                .discountAmount(c.getDiscountAmount())
                .active(c.isActive())
                .build();
    }
}
