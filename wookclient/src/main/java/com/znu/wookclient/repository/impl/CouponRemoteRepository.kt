package com.znu.wookclient.repository.impl

import com.znu.wookclient.services.CouponService
import com.znu.wookclient.model.coupon.Coupon
import com.znu.wookclient.repository.CouponRepository
import com.znu.wookclient.util.Result

/**
 * Baseline [CouponRepository] implementation that proxies [CouponService].
 * Supply your own implementation if you need caching, validation, or offline behavior.
 */
internal class CouponRemoteRepository(
    private val service: CouponService
) : CouponRepository {

    override suspend fun getCoupon(id: Long): Result<Coupon> = service.getCoupon(id)

    override suspend fun listCoupons(
        page: Int?,
        perPage: Int?,
        search: String?,
        after: String?,
        before: String?,
        code: String?
    ): Result<List<Coupon>> = service.listCoupons(page, perPage, search, after, before, code)

    override suspend fun createCoupon(coupon: Coupon): Result<Coupon> = service.createCoupon(coupon)

    override suspend fun updateCoupon(id: Long, coupon: Coupon): Result<Coupon> =
        service.updateCoupon(id, coupon)

    override suspend fun deleteCoupon(id: Long, force: Boolean?): Result<Coupon> =
        service.deleteCoupon(id, force)
}
