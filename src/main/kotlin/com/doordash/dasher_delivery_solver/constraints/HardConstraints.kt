package com.doordash.dasher_delivery_solver.constraints

import com.doordash.dasher_delivery_solver.models.Dasher
import com.doordash.dasher_delivery_solver.models.Delivery

/**
 * Hard constraints that MUST be satisfied for a valid dasher-delivery match.
 *
 * These constraints are pre-filtered during variable creation to reduce
 * the problem size for the CP-SAT solver.
 */
object HardConstraints {
    
    /**
     * Validates if a dasher can fulfill a delivery based on all hard constraints.
     *
     * @param delivery The delivery to be matched
     * @param dasher The dasher to be assigned
     * @return true if all constraints are satisfied, false otherwise
     */
    fun isValidMatch(delivery: Delivery, dasher: Dasher): Boolean {
        return hotBagConstraint(delivery, dasher) &&
               pizzaBagConstraint(delivery, dasher) &&
               highValueOrderConstraint(delivery, dasher)
    }
    
    /**
     * Constraint 1: Hot bag requirement.
     * If delivery requires hot bag, dasher must have hot bag.
     */
    fun hotBagConstraint(delivery: Delivery, dasher: Dasher): Boolean {
        return !delivery.hotBagRequired || dasher.hasHotBag
    }
    
    /**
     * Constraint 2: Pizza bag requirement.
     * If delivery requires pizza bag, dasher must have pizza bag.
     */
    fun pizzaBagConstraint(delivery: Delivery, dasher: Dasher): Boolean {
        return !delivery.pizzaBagRequired || dasher.hasPizzaBag
    }
    
    /**
     * Constraint 3: High value order constraint.
     * Orders with subtotal > $100 require dasher with car.
     */
    fun highValueOrderConstraint(delivery: Delivery, dasher: Dasher): Boolean {
        return delivery.subTotal <= 100.0 || dasher.hasCar
    }
}

