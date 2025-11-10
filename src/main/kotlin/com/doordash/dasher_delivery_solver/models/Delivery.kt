package com.doordash.dasher_delivery_solver.models

/**
 * Represents a delivery request with location and requirements.
 *
 * @property deliveryId Unique identifier for the delivery
 * @property pickUpLat Pickup location latitude
 * @property pickUpLng Pickup location longitude
 * @property subTotal Order subtotal in dollars
 * @property hotBagRequired Whether delivery requires hot bag
 * @property pizzaBagRequired Whether delivery requires pizza bag
 */
data class Delivery(
    val deliveryId: String,
    val pickUpLat: Double,
    val pickUpLng: Double,
    val subTotal: Double,
    val hotBagRequired: Boolean,
    val pizzaBagRequired: Boolean
)

