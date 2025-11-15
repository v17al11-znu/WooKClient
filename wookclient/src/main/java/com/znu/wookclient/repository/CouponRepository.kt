package com.znu.wookclient.repository

import com.znu.wookclient.model.coupon.Coupon
import com.znu.wookclient.util.Result

/**
 * Repository contract for WooCommerce coupon operations.
 *
 * Exposed to consumers of the library so they can supply alternative implementations that add
 * caching, analytics, or custom validation policies while keeping the same [Result]-based surface.
 */
interface CouponRepository {

    /**
     * Returns a coupon by id with error handling.
     *
     * @param id WooCommerce coupon identifier.
     * @return [Result.Success] with the coupon payload or [Result.Error] on failure.
     */
    suspend fun getCoupon(id: Long): Result<Coupon>

    /**
     * Lists coupons with optional pagination and search filters.
     *
     * @param page Result page to load, or `null` for the API default.
     * @param perPage Amount of coupons per page.
     * @param search Full-text search query applied to coupon code/description.
     * @param after ISO-8601 date used to filter coupons created after the timestamp.
     * @param before ISO-8601 date used to filter coupons created before the timestamp.
     * @param code Exact coupon code to match.
     * @return [Result.Success] with the list of coupons or [Result.Error] when the request fails.
     */
    suspend fun listCoupons(
        page: Int? = null,
        perPage: Int? = null,
        search: String? = null,
        after: String? = null,
        before: String? = null,
        code: String? = null
    ): Result<List<Coupon>>

    /**
     * Creates a coupon and wraps the response in [Result].
     *
     * @param coupon Coupon payload to create remotely.
     * @return [Result.Success] with the created coupon or [Result.Error] on failure.
     */
    suspend fun createCoupon(coupon: Coupon): Result<Coupon>

    /**
     * Updates a coupon returning the updated resource.
     *
     * @param id WooCommerce coupon identifier.
     * @param coupon Coupon payload containing the desired updates.
     * @return [Result.Success] with the updated coupon or [Result.Error] on failure.
     */
    suspend fun updateCoupon(id: Long, coupon: Coupon): Result<Coupon>

    /**
     * Deletes a coupon optionally forcing removal.
     *
     * @param id WooCommerce coupon identifier.
     * @param force When true, permanently deletes the resource rather than trashing it.
     * @return [Result.Success] with the removed coupon or [Result.Error] if deletion fails.
     */
    suspend fun deleteCoupon(id: Long, force: Boolean? = null): Result<Coupon>
}
