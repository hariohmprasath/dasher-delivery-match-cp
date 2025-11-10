package com.doordash.dasher_delivery_solver.models

/**
 * Represents a successful match between a delivery and a dasher.
 *
 * @property delivery The delivery being matched
 * @property dasher The dasher being assigned
 * @property score Match quality score (0-100)
 * @property distanceKm Distance between dasher and pickup in kilometers
 */
data class DeliveryMatch(
    val delivery: Delivery,
    val dasher: Dasher,
    val score: Double,
    val distanceKm: Double
)

