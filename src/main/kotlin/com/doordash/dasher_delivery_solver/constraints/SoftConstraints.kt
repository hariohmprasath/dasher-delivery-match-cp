package com.doordash.dasher_delivery_solver.constraints

import com.doordash.dasher_delivery_solver.models.Dasher
import com.doordash.dasher_delivery_solver.models.Delivery
import com.doordash.dasher_delivery_solver.utils.GeoUtils
import kotlin.math.exp

/**
 * Soft constraints (scoring system) to optimize dasher-delivery matching.
 *
 * These constraints are encoded in the objective function to guide the
 * CP-SAT solver toward high-quality solutions.
 */
object SoftConstraints {
    
    /** Weight for distance component in scoring */
    private const val DISTANCE_WEIGHT = 0.6
    
    /** Weight for rating component in scoring */
    private const val RATING_WEIGHT = 0.4
    
    /** Distance beyond which score approaches 0 */
    private const val MAX_DISTANCE_KM = 10.0
    
    /**
     * Calculate overall score for a dasher-delivery match.
     * Higher score = better match.
     *
     * Score = (0.6 × DistanceScore + 0.4 × RatingScore) × 100
     *
     * @param delivery The delivery to be matched
     * @param dasher The dasher to be assigned
     * @return Score in range [0, 100]
     */
    fun calculateScore(delivery: Delivery, dasher: Dasher): Double {
        val distanceScore = calculateDistanceScore(delivery, dasher)
        val ratingScore = calculateRatingScore(dasher)
        
        return (DISTANCE_WEIGHT * distanceScore + RATING_WEIGHT * ratingScore) * 100
    }
    
    /**
     * Distance scoring: Closer dashers get higher scores.
     * Uses exponential decay function.
     *
     * Score range: [0.0, 1.0]
     */
    fun calculateDistanceScore(delivery: Delivery, dasher: Dasher): Double {
        val distance = GeoUtils.calculateDistance(
            dasher.currentLat,
            dasher.currentLng,
            delivery.pickUpLat,
            delivery.pickUpLng
        )
        
        // Exponential decay: score decreases as distance increases
        return exp(-2.0 * distance / MAX_DISTANCE_KM)
    }
    
    /**
     * Rating scoring: Higher rated dashers get higher scores.
     * Linear normalization from 1-5 scale to 0-1 scale.
     *
     * Score range: [0.0, 1.0]
     */
    fun calculateRatingScore(dasher: Dasher): Double {
        return (dasher.rating - 1.0) / 4.0
    }
}

