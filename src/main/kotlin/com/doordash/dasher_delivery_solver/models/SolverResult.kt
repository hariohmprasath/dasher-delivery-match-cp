package com.doordash.dasher_delivery_solver.models

/**
 * Result of the solver execution.
 *
 * @property matches Successfully matched delivery-dasher pairs
 * @property unmatchedDeliveries Deliveries that couldn't be matched
 * @property unmatchedDashers Dashers that weren't assigned
 */
data class SolverResult(
    val matches: List<DeliveryMatch>,
    val unmatchedDeliveries: List<Delivery>,
    val unmatchedDashers: List<Dasher>
)

