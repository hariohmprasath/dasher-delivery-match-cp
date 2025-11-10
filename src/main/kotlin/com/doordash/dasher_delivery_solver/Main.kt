package com.doordash.dasher_delivery_solver

import com.doordash.dasher_delivery_solver.models.Dasher
import com.doordash.dasher_delivery_solver.models.Delivery
import com.doordash.dasher_delivery_solver.solver.DasherDeliverySolver

/**
 * Main entry point for the Dasher-Delivery Matching Solver.
 * Run with: ./gradlew runDasherSolver
 */
object Main {
    
    @JvmStatic
    fun main(args: Array<String>) {
        println("\n${"=".repeat(80)}")
        println("DASHER-DELIVERY MATCHING SOLVER (Google OR-Tools CP-SAT)")
        println("${"=".repeat(80)}\n")
        
        // Create sample data (San Francisco area)
        val deliveries = createSampleDeliveries()
        val dashers = createSampleDashers()
        
        // Run solver
        val solver = DasherDeliverySolver()
        val result = solver.solve(deliveries, dashers)
        
        // Print results
        printReport(result)
    }
    
    /**
     * Create sample deliveries with various requirements.
     * Location: San Francisco area
     */
    private fun createSampleDeliveries(): List<Delivery> {
        println("Creating 5 sample deliveries...\n")
        return listOf(
            Delivery(
                deliveryId = "DEL001",
                pickUpLat = 37.7749,
                pickUpLng = -122.4194,
                subTotal = 45.50,
                hotBagRequired = true,
                pizzaBagRequired = false
            ),
            Delivery(
                deliveryId = "DEL002",
                pickUpLat = 37.7849,
                pickUpLng = -122.4094,
                subTotal = 125.00,
                hotBagRequired = false,
                pizzaBagRequired = false
            ),
            Delivery(
                deliveryId = "DEL003",
                pickUpLat = 37.7649,
                pickUpLng = -122.4294,
                subTotal = 32.75,
                hotBagRequired = false,
                pizzaBagRequired = true
            ),
            Delivery(
                deliveryId = "DEL004",
                pickUpLat = 37.7949,
                pickUpLng = -122.3994,
                subTotal = 89.99,
                hotBagRequired = true,
                pizzaBagRequired = true
            ),
            Delivery(
                deliveryId = "DEL005",
                pickUpLat = 37.7549,
                pickUpLng = -122.4394,
                subTotal = 150.00,
                hotBagRequired = true,
                pizzaBagRequired = false
            )
        )
    }
    
    /**
     * Create sample dashers with various capabilities.
     * Location: San Francisco area
     */
    private fun createSampleDashers(): List<Dasher> {
        println("Creating 5 sample dashers...\n")
        return listOf(
            Dasher(
                dasherId = "DASH001",
                currentLat = 37.7759,
                currentLng = -122.4184,
                hasHotBag = true,
                hasPizzaBag = false,
                hasCar = false,
                rating = 4.8
            ),
            Dasher(
                dasherId = "DASH002",
                currentLat = 37.7839,
                currentLng = -122.4104,
                hasHotBag = false,
                hasPizzaBag = false,
                hasCar = true,
                rating = 4.5
            ),
            Dasher(
                dasherId = "DASH003",
                currentLat = 37.7659,
                currentLng = -122.4284,
                hasHotBag = true,
                hasPizzaBag = true,
                hasCar = false,
                rating = 5.0
            ),
            Dasher(
                dasherId = "DASH004",
                currentLat = 37.7959,
                currentLng = -122.3984,
                hasHotBag = true,
                hasPizzaBag = true,
                hasCar = true,
                rating = 4.9
            ),
            Dasher(
                dasherId = "DASH005",
                currentLat = 37.7559,
                currentLng = -122.4384,
                hasHotBag = false,
                hasPizzaBag = false,
                hasCar = false,
                rating = 4.2
            )
        )
    }
    
    /**
     * Print detailed matching report.
     */
    private fun printReport(result: com.doordash.dasher_delivery_solver.models.SolverResult) {
        println("SUMMARY:")
        println("-".repeat(80))
        println("Total Matches: ${result.matches.size}")
        println("Unmatched Deliveries: ${result.unmatchedDeliveries.size}")
        println("Unmatched Dashers: ${result.unmatchedDashers.size}")
        
        if (result.matches.isNotEmpty()) {
            val avgScore = result.matches.map { it.score }.average()
            val avgDistance = result.matches.map { it.distanceKm }.average()
            val avgRating = result.matches.map { it.dasher.rating }.average()
            println("Average Match Score: %.2f".format(avgScore))
            println("Average Distance: %.2f km".format(avgDistance))
            println("Average Dasher Rating: %.2f/5.0".format(avgRating))
        }
        println()
        
        // Detailed matches
        if (result.matches.isNotEmpty()) {
            println("MATCHES:")
            println("-".repeat(80))
            result.matches.sortedByDescending { it.score }.forEach { match ->
                println("Delivery ${match.delivery.deliveryId} → Dasher ${match.dasher.dasherId}")
                println("  Score: %.2f | Distance: %.2f km | Rating: %.1f/5.0".format(
                    match.score,
                    match.distanceKm,
                    match.dasher.rating
                ))
                println("  Delivery - SubTotal: $%.2f, Hot Bag: ${match.delivery.hotBagRequired}, Pizza Bag: ${match.delivery.pizzaBagRequired}".format(
                    match.delivery.subTotal
                ))
                println("  Dasher - Hot Bag: ${match.dasher.hasHotBag}, Pizza Bag: ${match.dasher.hasPizzaBag}, Car: ${match.dasher.hasCar}")
                println()
            }
        }
        
        // Unmatched deliveries
        if (result.unmatchedDeliveries.isNotEmpty()) {
            println("UNMATCHED DELIVERIES:")
            println("-".repeat(80))
            result.unmatchedDeliveries.forEach { delivery ->
                println("Delivery ${delivery.deliveryId}")
                println("  SubTotal: $%.2f".format(delivery.subTotal))
                println("  Requirements: Hot Bag=${delivery.hotBagRequired}, Pizza Bag=${delivery.pizzaBagRequired}")
                println()
            }
        }
        
        println("${"=".repeat(80)}")
    }
}

