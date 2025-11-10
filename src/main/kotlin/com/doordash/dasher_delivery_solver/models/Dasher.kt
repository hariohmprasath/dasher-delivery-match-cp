package com.doordash.dasher_delivery_solver.models

/**
 * Represents a dasher with current location and capabilities.
 *
 * @property dasherId Unique identifier for the dasher
 * @property currentLat Current location latitude
 * @property currentLng Current location longitude
 * @property hasHotBag Whether dasher has hot bag equipment
 * @property hasPizzaBag Whether dasher has pizza bag equipment
 * @property hasCar Whether dasher has car (vs bike/scooter)
 * @property rating Dasher rating on 1-5 scale
 */
data class Dasher(
    val dasherId: String,
    val currentLat: Double,
    val currentLng: Double,
    val hasHotBag: Boolean,
    val hasPizzaBag: Boolean,
    val hasCar: Boolean,
    val rating: Double
)

