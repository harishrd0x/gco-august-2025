import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Time window class for delivery times
public class TimeWindow {
    public final LocalTime startTime;
    public final LocalTime endTime;
    
    public TimeWindow(String startStr, String endStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        this.startTime = LocalTime.parse(startStr, formatter);
        this.endTime = LocalTime.parse(endStr, formatter);
    }
    
    public TimeWindow(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    // check if time is in window
    public boolean contains(LocalTime time) {
        return !time.isBefore(startTime) && !time.isAfter(endTime);
    }
    
    // get window duration in minutes
    public long getDurationMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("[%s - %s]", startTime.format(formatter), endTime.format(formatter));
    }
}
