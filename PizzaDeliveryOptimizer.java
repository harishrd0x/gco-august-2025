import java.time.LocalTime;
import java.util.*;

// Pizza delivery optimizer for different problems
public class PizzaDeliveryOptimizer {
    
    private static final Location DEPOT = new Location(0, 0, 0, "Depot");
    
    // solve TSP problem
    public Route solveTSP(List<Location> locations) {
        if (locations.isEmpty()) {
            return new Route();
        }
        
        // try different approaches based on size
        if (locations.size() <= 10) {
            return solveTSPBruteForce(locations); // small problem
        } else {
            return solveTSPNearestNeighbor(locations); // big problem
        }
    }
    
    private Route solveTSPBruteForce(List<Location> locations) {
        // use nearest neighbor with improvements
        return solveTSPNearestNeighborWithImprovement(locations);
    }
    
    private Route solveTSPNearestNeighbor(List<Location> locations) {
        return solveTSPNearestNeighborWithImprovement(locations);
    }
    
    private Route solveTSPNearestNeighborWithImprovement(List<Location> locations) {
        Route bestRoute = null;
        int bestCost = Integer.MAX_VALUE;
        
        // try different starting points
        for (int startIdx = 0; startIdx < locations.size(); startIdx++) {
            Route route = nearestNeighborFromStart(locations, startIdx);
            route = improve2Opt(route);
            
            if (route.getTotalCost() < bestCost) {
                bestCost = route.getTotalCost();
                bestRoute = route;
            }
        }
        
        return bestRoute;
    }
    
    private Route nearestNeighborFromStart(List<Location> locations, int startIdx) {
        List<Location> unvisited = new ArrayList<>(locations);
        Route route = new Route();
        Location current = DEPOT;
        
        // Start with the specified location
        Location startLocation = unvisited.get(startIdx);
        route.addLocation(startLocation);
        unvisited.remove(startLocation);
        current = startLocation;
        
        // Visit nearest unvisited location
        while (!unvisited.isEmpty()) {
            Location nearest = null;
            int minDistance = Integer.MAX_VALUE;
            
            for (Location location : unvisited) {
                int distance = current.distanceTo(location);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = location;
                }
            }
            
            route.addLocation(nearest);
            unvisited.remove(nearest);
            current = nearest;
        }
        
        route.calculateCost();
        return route;
    }
    
    private Route improve2Opt(Route route) {
        List<Location> locations = new ArrayList<>(route.getLocations());
        boolean improved = true;
        
        while (improved) {
            improved = false;
            
            for (int i = 0; i < locations.size() - 2; i++) {
                for (int j = i + 2; j < locations.size(); j++) {
                    // Try reversing the segment between i and j
                    Collections.reverse(locations.subList(i, j + 1));
                    Route newRoute = new Route(locations);
                    newRoute.calculateCost();
                    
                    if (newRoute.getTotalCost() < route.getTotalCost()) {
                        route = newRoute;
                        improved = true;
                        break; // Start over with the new improved route
                    } else {
                        // Revert the change
                        Collections.reverse(locations.subList(i, j + 1));
                    }
                }
                if (improved) break; // Start over from the beginning
            }
        }
        
        return route;
    }
    
    // solve capacity constrained problem
    public List<Route> solveCapacityConstrained(List<Location> locations, int capacity) {
        List<Route> trips = new ArrayList<>();
        List<Location> remaining = new ArrayList<>(locations);
        
        while (!remaining.isEmpty()) {
            Route trip = createCapacityConstrainedTrip(remaining, capacity);
            trips.add(trip);
            
            // remove delivered locations
            for (Location loc : trip.getLocations()) {
                remaining.remove(loc);
            }
        }
        
        return trips;
    }
    
    private Route createCapacityConstrainedTrip(List<Location> available, int capacity) {
        Route trip = new Route();
        Location current = DEPOT;
        int remainingCapacity = capacity;
        List<Location> candidates = new ArrayList<>(available);
        
        while (!candidates.isEmpty() && remainingCapacity > 0) {
            Location best = null;
            double bestScore = Double.MAX_VALUE;
            
            for (Location candidate : candidates) {
                if (candidate.pizzas <= remainingCapacity) {
                    // Score based on distance and pizza efficiency
                    double distance = current.distanceTo(candidate);
                    double efficiency = (double) candidate.pizzas / distance;
                    double score = distance / efficiency; // Lower is better
                    
                    if (score < bestScore) {
                        bestScore = score;
                        best = candidate;
                    }
                }
            }
            
            if (best == null) break; // No feasible location found
            
            trip.addLocation(best);
            remainingCapacity -= best.pizzas;
            current = best;
            candidates.remove(best);
        }
        
        trip.calculateCost();
        return trip;
    }
    
    // solve time window problem
    public Route solveTimeWindows(List<Location> locations, Map<Location, TimeWindow> timeWindows, LocalTime startTime) {
        // sort by time windows
        List<Location> sortedLocations = new ArrayList<>(locations);
        sortedLocations.sort((a, b) -> {
            TimeWindow windowA = timeWindows.get(a);
            TimeWindow windowB = timeWindows.get(b);
            if (windowA == null && windowB == null) return 0;
            if (windowA == null) return 1;
            if (windowB == null) return -1;
            return windowA.startTime.compareTo(windowB.startTime);
        });
        
        Route route = new Route();
        List<Location> unvisited = new ArrayList<>(sortedLocations);
        Location current = DEPOT;
        LocalTime currentTime = startTime;
        
        while (!unvisited.isEmpty()) {
            Location next = null;
            LocalTime bestArrival = null;
            double bestScore = Double.MAX_VALUE;
            
            for (Location candidate : unvisited) {
                int travelTime = current.distanceTo(candidate);
                LocalTime arrivalTime = currentTime.plusMinutes(travelTime);
                TimeWindow window = timeWindows.get(candidate);
                
                if (window != null) {
                    // Check if we can arrive within the time window
                    if (arrivalTime.isAfter(window.endTime)) {
                        continue; // Too late
                    }
                    
                    // If we arrive too early, wait until window opens
                    if (arrivalTime.isBefore(window.startTime)) {
                        arrivalTime = window.startTime;
                        travelTime = (int) java.time.Duration.between(currentTime, arrivalTime).toMinutes();
                    }
                    
                    // Score based on urgency (how close to end of window) and distance
                    long windowRemaining = java.time.Duration.between(arrivalTime, window.endTime).toMinutes();
                    double urgencyScore = 1.0 / (windowRemaining + 1); // Higher urgency = higher score
                    double distanceScore = travelTime;
                    double score = distanceScore + (urgencyScore * 100); // Prioritize urgent deliveries
                    
                    if (score < bestScore) {
                        bestScore = score;
                        next = candidate;
                        bestArrival = arrivalTime;
                    }
                } else {
                    // No time window constraint, just use distance
                    if (travelTime < bestScore) {
                        bestScore = travelTime;
                        next = candidate;
                        bestArrival = arrivalTime;
                    }
                }
            }
            
            if (next == null) {
                // No feasible location found - time windows might be impossible
                break;
            }
            
            route.addLocation(next, bestArrival);
            unvisited.remove(next);
            current = next;
            currentTime = bestArrival;
        }
        
        route.calculateCost();
        return route;
    }
    
    // solve time dependent costs problem
    public Route solveTimeDependentCosts(List<Location> locations, LocalTime startTime) {
        // Use nearest neighbor with time-dependent cost evaluation
        Route bestRoute = null;
        int bestCost = Integer.MAX_VALUE;
        
        // try different orders
        for (int startIdx = 0; startIdx < locations.size(); startIdx++) {
            Route route = buildTimeDependentRoute(locations, startIdx, startTime);
            int cost = route.calculateTimeDependentCost(startTime);
            
            if (cost < bestCost) {
                bestCost = cost;
                bestRoute = route;
            }
        }
        
        return bestRoute;
    }
    
    private Route buildTimeDependentRoute(List<Location> locations, int startIdx, LocalTime startTime) {
        List<Location> unvisited = new ArrayList<>(locations);
        Route route = new Route();
        Location current = DEPOT;
        LocalTime currentTime = startTime;
        
        // Start with specified location
        Location start = unvisited.get(startIdx);
        route.addLocation(start);
        unvisited.remove(start);
        
        int travelTime = current.distanceTo(start);
        currentTime = currentTime.plusMinutes(travelTime);
        current = start;
        
        // Build rest of route considering time-dependent costs
        while (!unvisited.isEmpty()) {
            Location next = null;
            double minCost = Double.MAX_VALUE;
            
            for (Location candidate : unvisited) {
                int distance = current.distanceTo(candidate);
                double multiplier = getTimeMultiplier(current, candidate, currentTime);
                double cost = distance * multiplier;
                
                if (cost < minCost) {
                    minCost = cost;
                    next = candidate;
                }
            }
            
            route.addLocation(next);
            unvisited.remove(next);
            
            int travelTimeToNext = current.distanceTo(next);
            currentTime = currentTime.plusMinutes(travelTimeToNext);
            current = next;
        }
        
        return route;
    }
    
    private double getTimeMultiplier(Location from, Location to, LocalTime departureTime) {
        double multiplier = 1.0;
        
        // rush_east: if x > 0 and departure is between 17:00–19:00 → multiply by 2.0
        if (to.x > 0 && departureTime.compareTo(LocalTime.of(17, 0)) >= 0 
                && departureTime.compareTo(LocalTime.of(19, 0)) <= 0) {
            multiplier *= 2.0;
        }
        
        // evening_north: if y > 10 and departure is between 16:00–18:00 → multiply by 1.5
        if (to.y > 10 && departureTime.compareTo(LocalTime.of(16, 0)) >= 0 
                && departureTime.compareTo(LocalTime.of(18, 0)) <= 0) {
            multiplier *= 1.5;
        }
        
        return multiplier;
    }
    

}
