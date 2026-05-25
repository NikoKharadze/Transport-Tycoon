package nukani.model.map;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private List<Stop> stops;

    public Route() {
        this.stops = new ArrayList<>();
    }

    public void addStop(Stop stop) {
        stops.add(stop);
    }

    public List<Stop> getStops() { return stops; }
    
    public Stop getNextStop(int currentIndex) {
        if (stops.isEmpty()) return null;
        return stops.get((currentIndex + 1) % stops.size());
    }
}