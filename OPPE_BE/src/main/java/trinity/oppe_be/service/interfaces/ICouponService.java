package trinity.oppe_be.service.interfaces;

import trinity.oppe_be.dto.request.CreateCouponRequest;
import trinity.oppe_be.dto.response.CouponDto;

import java.util.List;

/**
 * Interface for Coupon Service
 * Handles coupon operations: list, retrieve, create, and delete coupons
 */
public interface ICouponService {

    /**
     * Get all active coupons
     * @return List of all coupons
     */
    List<CouponDto> listAll();

    /**
     * Get coupon by ID
     * @param id Coupon ID
     * @return Coupon DTO
     */
    CouponDto getById(Long id);

    /**
     * Create new coupon
     * @param req Coupon creation request
     * @return Created coupon DTO
     */
    CouponDto create(CreateCouponRequest req);

    /**
     * Deactivate coupon by ID
     * @param id Coupon ID
     */
    void delete(Long id);
}

