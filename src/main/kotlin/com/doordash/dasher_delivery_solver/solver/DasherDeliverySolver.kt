package com.doordash.dasher_delivery_solver.solver

import com.doordash.dasher_delivery_solver.constraints.HardConstraints
import com.doordash.dasher_delivery_solver.constraints.SoftConstraints
import com.doordash.dasher_delivery_solver.models.*
import com.doordash.dasher_delivery_solver.utils.GeoUtils
import com.google.ortools.Loader
import com.google.ortools.sat.*
import kotlin.math.exp

/**
 * Key for decision variables.
 */
data class MatchKey(val deliveryId: String, val dasherId: String) {
    fun toVariableName(): String = "X_${deliveryId}_${dasherId}"
}

/**
 * Main solver for dasher-delivery matching using Google OR-Tools CP-SAT.
 *
 * Algorithm:
 * 1. Create binary decision variables for feasible (delivery, dasher) pairs
 * 2. Add one-to-one matching constraints
 * 3. Define objective function with distance and rating optimization
 * 4. Solve using CP-SAT
 * 5. Extract solution
 */
class DasherDeliverySolver {
    
    init {
        Loader.loadNativeLibraries()
    }
    
    private fun log(message: String) {
        println("[DasherDeliverySolver] $message")
    }
    
    /**
     * Solve the dasher-delivery matching problem.
     */
    fun solve(deliveries: List<Delivery>, dashers: List<Dasher>): SolverResult {
        log("Starting CP-SAT solver (deliveries: ${deliveries.size}, dashers: ${dashers.size})")
        
        if (deliveries.isEmpty() || dashers.isEmpty()) {
            return SolverResult(emptyList(), deliveries, dashers)
        }
        
        val model = CpModel()
        
        // Step 1: Create decision variables
        val xVars = createDecisionVariables(model, deliveries, dashers)
        
        if (xVars.isEmpty()) {
            log("No feasible pairs found")
            return SolverResult(emptyList(), deliveries, dashers)
        }
        
        // Step 2: Add constraints
        addOneToOneConstraints(model, xVars, deliveries, dashers)
        
        // Step 3: Define objective
        defineObjective(model, xVars, deliveries, dashers)
        
        // Step 4: Solve
        val solver = CpSolver()
        solver.parameters.apply {
            maxTimeInSeconds = 30.0
            numSearchWorkers = 4
        }
        
        val status = solver.solve(model)
        
        log("Solver completed (status: $status, wall_time: ${solver.wallTime()}s)")
        
        // Step 5: Extract solution
        return if (status == CpSolverStatus.OPTIMAL || status == CpSolverStatus.FEASIBLE) {
            extractSolution(solver, xVars, deliveries, dashers)
        } else {
            SolverResult(emptyList(), deliveries, dashers)
        }
    }
    
    /**
     * Create binary decision variables for feasible pairs only.
     * Pre-filters based on hard constraints.
     */
    private fun createDecisionVariables(
        model: CpModel,
        deliveries: List<Delivery>,
        dashers: List<Dasher>
    ): Map<MatchKey, BoolVar> {
        val xVars = mutableMapOf<MatchKey, BoolVar>()
        var feasiblePairs = 0
        
        for (delivery in deliveries) {
            for (dasher in dashers) {
                if (HardConstraints.isValidMatch(delivery, dasher)) {
                    val key = MatchKey(delivery.deliveryId, dasher.dasherId)
                    xVars[key] = model.newBoolVar(key.toVariableName())
                    feasiblePairs++
                }
            }
        }
        
        log("Created decision variables (total_pairs: ${deliveries.size * dashers.size}, feasible_pairs: $feasiblePairs)")
        
        return xVars
    }
    
    /**
     * Add one-to-one matching constraints:
     * 1. Each delivery gets at most one dasher
     * 2. Each dasher gets at most one delivery
     */
    private fun addOneToOneConstraints(
        model: CpModel,
        xVars: Map<MatchKey, BoolVar>,
        deliveries: List<Delivery>,
        dashers: List<Dasher>
    ) {
        // Constraint 1: Each delivery assigned to at most one dasher
        for (delivery in deliveries) {
            val varsForDelivery = xVars.filterKeys { it.deliveryId == delivery.deliveryId }.values
            if (varsForDelivery.isNotEmpty()) {
                model.addLessOrEqual(LinearExpr.sum(varsForDelivery.toTypedArray()), 1L)
            }
        }
        
        // Constraint 2: Each dasher assigned to at most one delivery
        for (dasher in dashers) {
            val varsForDasher = xVars.filterKeys { it.dasherId == dasher.dasherId }.values
            if (varsForDasher.isNotEmpty()) {
                model.addLessOrEqual(LinearExpr.sum(varsForDasher.toTypedArray()), 1L)
            }
        }
        
        log("Added one-to-one constraints")
    }
    
    /**
     * Define objective function: Maximize weighted score.
     * Score = (0.6 × DistanceScore + 0.4 × RatingScore) × 1000
     */
    private fun defineObjective(
        model: CpModel,
        xVars: Map<MatchKey, BoolVar>,
        deliveries: List<Delivery>,
        dashers: List<Dasher>
    ) {
        val deliveryMap = deliveries.associateBy { it.deliveryId }
        val dasherMap = dashers.associateBy { it.dasherId }
        val objectiveTerms = mutableListOf<LinearExpr>()
        
        for ((key, xVar) in xVars) {
            val delivery = deliveryMap[key.deliveryId] ?: continue
            val dasher = dasherMap[key.dasherId] ?: continue
            
            val distance = GeoUtils.calculateDistance(
                dasher.currentLat,
                dasher.currentLng,
                delivery.pickUpLat,
                delivery.pickUpLng
            )
            
            // Calculate scores
            val distanceScore = exp(-2.0 * distance / 10.0)
            val ratingScore = (dasher.rating - 1.0) / 4.0
            
            // Weighted combination (scaled to integer for CP-SAT)
            val totalScore = (0.6 * distanceScore + 0.4 * ratingScore) * 1000.0
            val intScore = totalScore.toLong()
            
            objectiveTerms.add(LinearExpr.term(xVar, intScore))
        }
        
        model.maximize(LinearExpr.sum(objectiveTerms.toTypedArray()))
        log("Defined objective with ${objectiveTerms.size} terms")
    }
    
    /**
     * Extract solution from solver.
     */
    private fun extractSolution(
        solver: CpSolver,
        xVars: Map<MatchKey, BoolVar>,
        deliveries: List<Delivery>,
        dashers: List<Dasher>
    ): SolverResult {
        val deliveryMap = deliveries.associateBy { it.deliveryId }
        val dasherMap = dashers.associateBy { it.dasherId }
        val matches = mutableListOf<DeliveryMatch>()
        val matchedDeliveryIds = mutableSetOf<String>()
        val matchedDasherIds = mutableSetOf<String>()
        
        for ((key, xVar) in xVars) {
            if (solver.value(xVar) == 1L) {
                val delivery = deliveryMap[key.deliveryId] ?: continue
                val dasher = dasherMap[key.dasherId] ?: continue
                
                val distance = GeoUtils.calculateDistance(
                    dasher.currentLat,
                    dasher.currentLng,
                    delivery.pickUpLat,
                    delivery.pickUpLng
                )
                
                val score = SoftConstraints.calculateScore(delivery, dasher)
                
                matches.add(DeliveryMatch(delivery, dasher, score, distance))
                matchedDeliveryIds.add(delivery.deliveryId)
                matchedDasherIds.add(dasher.dasherId)
            }
        }
        
        val unmatchedDeliveries = deliveries.filter { it.deliveryId !in matchedDeliveryIds }
        val unmatchedDashers = dashers.filter { it.dasherId !in matchedDasherIds }
        
        log("Solution extracted (matches: ${matches.size}, unmatched_deliveries: ${unmatchedDeliveries.size}, unmatched_dashers: ${unmatchedDashers.size})")
        
        return SolverResult(matches, unmatchedDeliveries, unmatchedDashers)
    }
}

