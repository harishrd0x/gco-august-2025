// Location class for pizza deliveries
public class Location {
    public final int x;
    public final int y;
    public final int pizzas;
    public final String name;
    
    public Location(int x, int y, int pizzas, String name) {
        this.x = x;
        this.y = y;
        this.pizzas = pizzas;
        this.name = name;
    }
    
    public Location(int x, int y, int pizzas) {
        this(x, y, pizzas, "");
    }
    
    // calculate manhattan distance
    public int distanceTo(Location other) {
        return Math.abs(this.x - other.x) + Math.abs(this.y - other.y);
    }
    
    @Override
    public String toString() {
        return String.format("%s(%d,%d,%d)", name.isEmpty() ? "Location" : name, x, y, pizzas);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Location location = (Location) obj;
        return x == location.x && y == location.y;
    }
    
    @Override
    public int hashCode() {
        return x * 31 + y;
    }
}
