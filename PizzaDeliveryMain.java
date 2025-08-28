import java.time.LocalTime;
import java.util.*;

// Main class for GCO Aug 2025 Challenge
public class PizzaDeliveryMain {
    
    public static void main(String[] args) {
        // create optimizer
        PizzaDeliveryOptimizer optimizer = new PizzaDeliveryOptimizer();
        
        // locations from problem
        List<Location> locations = Arrays.asList(
            new Location(5, -10, 3, "L1"),
            new Location(-12, 8, 5, "L2"),
            new Location(15, 20, 2, "L3"),
            new Location(-8, -15, 7, "L4"),
            new Location(25, -5, 4, "L5"),
            new Location(-20, 18, 6, "L6"),
            new Location(10, 30, 1, "L7"),
            new Location(-30, -22, 8, "L8"),
            new Location(18, 14, 2, "L9"),
            new Location(-7, 28, 5, "L10")
        );
        
        // time windows
        Map<Location, TimeWindow> timeWindows = createTimeWindows(locations);
        
        System.out.println("=== GCO Aug 2025 Challenge ===\n");
        
        // Problem 1
        System.out.println("PROBLEM 1: Basic TSP");
        Route tspSolution = optimizer.solveTSP(locations); // find best route
        System.out.println("Solution:");
        System.out.println(tspSolution);
        System.out.println("Answer: " + tspSolution.getTotalCost());
        System.out.println();
        
        // Problem 2
        System.out.println("PROBLEM 2: Capacity Constrained");
        int capacity = 10;
        List<Route> trips = optimizer.solveCapacityConstrained(locations, capacity); // multiple trips
        System.out.println("Solution:");
        int totalCost = 0;
        for (int i = 0; i < trips.size(); i++) {
            System.out.println("Trip " + (i + 1) + ": " + trips.get(i));
            totalCost += trips.get(i).getTotalCost();
        }
        System.out.println("Number of trips: " + trips.size());
        System.out.println("Total travel cost for all trips: " + totalCost);
        System.out.println();
        
        // Problem 3
        System.out.println("PROBLEM 3: Time Windows");
        LocalTime startTime = LocalTime.of(9, 0); // Start at 9:00 AM
        Route timeWindowSolution = optimizer.solveTimeWindows(locations, timeWindows, startTime); // with time constraints
        System.out.println("Solution:");
        System.out.println("Start time: " + startTime);
        System.out.println(timeWindowSolution);
        
        // show schedule
        System.out.println("Detailed Schedule:");
        List<Location> routeLocations = timeWindowSolution.getLocations();
        Location current = new Location(0, 0, 0, "Depot");
        LocalTime currentTime = startTime;
        
        System.out.println("09:00 - Start at Depot (0,0)");
        for (int i = 0; i < routeLocations.size(); i++) {
            Location loc = routeLocations.get(i);
            int travelTime = current.distanceTo(loc);
            currentTime = currentTime.plusMinutes(travelTime);
            
            System.out.printf("%s - Arrive at %s (%d,%d) [Window: %s]%n", 
                currentTime, loc.name, loc.x, loc.y, timeWindows.get(loc));
            current = loc;
        }
        
        // Return to depot
        int returnTime = current.distanceTo(new Location(0, 0, 0));
        currentTime = currentTime.plusMinutes(returnTime);
        System.out.printf("%s - Return to Depot%n", currentTime);
        System.out.println("Total travel cost: " + timeWindowSolution.getTotalCost());
        System.out.println();
        
        // Problem 4
        System.out.println("PROBLEM 4: Time Dependent Costs");
        LocalTime timeDependentStart = LocalTime.of(16, 30); // Start at 16:30
        Route timeDependentSolution = optimizer.solveTimeDependentCosts(locations, timeDependentStart); // with rush hour
        int timeDependentCost = timeDependentSolution.calculateTimeDependentCost(timeDependentStart);
        
        System.out.println("Solution:");
        System.out.println("Start time: " + timeDependentStart);
        System.out.println(timeDependentSolution);
        
        // show time analysis
        System.out.println("Detailed Time-Dependent Cost Analysis:");
        displayTimeDependentAnalysis(timeDependentSolution, timeDependentStart);
        System.out.println("Total time-dependent travel cost: " + timeDependentCost);
        System.out.println();
        
        // final answers
        System.out.println("=== SUMMARY OF ALL SOLUTIONS ===");
        System.out.println("Problem 1 (Basic TSP): " + tspSolution.getTotalCost());
        System.out.println("Problem 2 (Capacity): " + trips.size() + " trips, Total cost: " + totalCost);
        System.out.println("Problem 3 (Time Windows): " + timeWindowSolution.getTotalCost() + 
                          " (Locations visited: " + timeWindowSolution.size() + "/" + locations.size() + ")");
        System.out.println("Problem 4 (Time-Dependent): " + timeDependentCost);
    }
    
    private static Map<Location, TimeWindow> createTimeWindows(List<Location> locations) {
        Map<Location, TimeWindow> timeWindows = new HashMap<>();
        
        // Time windows from the provided table
        String[][] timeData = {
            {"09:05", "10:05"}, // L1
            {"10:30", "11:30"}, // L2
            {"12:00", "13:00"}, // L3
            {"13:30", "14:30"}, // L4
            {"15:00", "16:00"}, // L5
            {"16:30", "17:30"}, // L6
            {"18:00", "19:00"}, // L7
            {"19:30", "20:30"}, // L8
            {"21:00", "22:00"}, // L9
            {"22:30", "23:30"}  // L10
        };
        
        for (int i = 0; i < locations.size() && i < timeData.length; i++) {
            timeWindows.put(locations.get(i), 
                new TimeWindow(timeData[i][0], timeData[i][1]));
        }
        
        return timeWindows;
    }
    
    private static void displayTimeDependentAnalysis(Route route, LocalTime startTime) {
        List<Location> routeLocations = route.getLocations();
        if (routeLocations.isEmpty()) return;
        
        Location depot = new Location(0, 0, 0, "Depot");
        Location current = depot;
        LocalTime currentTime = startTime;
        
        System.out.printf("%-10s %-15s %-15s %-8s %-12s %-8s%n", 
                "Departure", "From", "To", "Distance", "Multiplier", "Cost");
        System.out.println("-------------------------------------------------------------------------");
        
        for (Location location : routeLocations) {
            int distance = current.distanceTo(location);
            double multiplier = getTimeMultiplier(current, location, currentTime);
            int cost = (int) Math.round(distance * multiplier);
            
            String fromStr = current.name.isEmpty() ? String.format("(%d,%d)", current.x, current.y) : current.name;
            String toStr = location.name.isEmpty() ? String.format("(%d,%d)", location.x, location.y) : location.name;
            
            System.out.printf("%-10s %-15s %-15s %-8d %-12.1f %-8d%n", 
                    currentTime, fromStr, toStr, distance, multiplier, cost);
            
            currentTime = currentTime.plusMinutes(distance);
            current = location;
        }
        
        // Return to depot
        int returnDistance = current.distanceTo(depot);
        double returnMultiplier = getTimeMultiplier(current, depot, currentTime);
        int returnCost = (int) Math.round(returnDistance * returnMultiplier);
        
        String fromStr = current.name.isEmpty() ? String.format("(%d,%d)", current.x, current.y) : current.name;
        System.out.printf("%-10s %-15s %-15s %-8d %-12.1f %-8d%n", 
                currentTime, fromStr, "Depot", returnDistance, returnMultiplier, returnCost);
    }
    
    private static double getTimeMultiplier(Location from, Location to, LocalTime departureTime) {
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
