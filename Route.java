import java.time.LocalTime;
import java.util.*;

// Route class to store delivery path
public class Route {
    private List<Location> locations;
    private List<LocalTime> arrivalTimes;
    private int totalCost;
    private int totalPizzas;
    
    public Route() {
        this.locations = new ArrayList<>();
        this.arrivalTimes = new ArrayList<>();
        this.totalCost = 0;
        this.totalPizzas = 0;
    }
    
    public Route(List<Location> locations) {
        this();
        this.locations = new ArrayList<>(locations);
        calculateCost();
    }
    
    public void addLocation(Location location) {
        locations.add(location);
        totalPizzas += location.pizzas;
    }
    
    public void addLocation(Location location, LocalTime arrivalTime) {
        addLocation(location);
        arrivalTimes.add(arrivalTime);
    }
    
    public List<Location> getLocations() {
        return new ArrayList<>(locations);
    }
    
    public List<LocalTime> getArrivalTimes() {
        return new ArrayList<>(arrivalTimes);
    }
    
    public int getTotalCost() {
        return totalCost;
    }
    
    public int getTotalPizzas() {
        return totalPizzas;
    }
    
    public boolean isEmpty() {
        return locations.isEmpty();
    }
    
    public int size() {
        return locations.size();
    }
    
    // calculate route cost and pizza count
    public void calculateCost() {
        totalCost = 0;
        int pizzaCount = 0;
        
        if (locations.isEmpty()) {
            totalPizzas = 0;
            return;
        }
        
        Location depot = new Location(0, 0, 0, "Depot");
        Location current = depot;
        
        for (Location location : locations) {
            totalCost += current.distanceTo(location);
            pizzaCount += location.pizzas;
            current = location;
        }
        
        // Return to depot
        totalCost += current.distanceTo(depot);
        totalPizzas = pizzaCount;
    }
    
    // calculate cost with time multipliers
    public int calculateTimeDependentCost(LocalTime startTime) {
        if (locations.isEmpty()) {
            return 0;
        }
        
        int cost = 0;
        Location depot = new Location(0, 0, 0, "Depot");
        Location current = depot;
        LocalTime currentTime = startTime;
        
        for (Location location : locations) {
            int legDistance = current.distanceTo(location);
            double multiplier = getTimeMultiplier(current, location, currentTime);
            cost += (int) Math.round(legDistance * multiplier);
            
            // Update current time (travel time = distance in minutes)
            currentTime = currentTime.plusMinutes(legDistance);
            current = location;
        }
        
        // Return to depot
        int returnDistance = current.distanceTo(depot);
        double returnMultiplier = getTimeMultiplier(current, depot, currentTime);
        cost += (int) Math.round(returnDistance * returnMultiplier);
        
        return cost;
    }
    
    // get multiplier based on time and location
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
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Route: ");
        
        if (locations.isEmpty()) {
            sb.append("Empty");
            return sb.toString();
        }
        
        sb.append("Depot");
        for (int i = 0; i < locations.size(); i++) {
            sb.append(" -> ").append(locations.get(i).name.isEmpty() ? 
                String.format("(%d,%d)", locations.get(i).x, locations.get(i).y) : locations.get(i).name);
            if (i < arrivalTimes.size()) {
                sb.append(" @").append(arrivalTimes.get(i));
            }
        }
        sb.append(" -> Depot");
        sb.append(String.format(" [Cost: %d, Pizzas: %d]", totalCost, totalPizzas));
        
        return sb.toString();
    }
}
