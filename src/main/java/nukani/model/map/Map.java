package nukani.model.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Map {
    public int width, height;
    private Tile[][] grid;
    private List<Stop> stops;
    private List<City> cities;
    private List<Facility> facilities;

    public Map(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new Tile[width][height];
        this.stops = new ArrayList<>();
        this.cities = new ArrayList<>();
        this.facilities = new ArrayList<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Tile(Tile.EMPTY, 0);
            }
        }

       
        Random rng = new Random();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int prevElev;
                if (x == 0 && y == 0) {
                    prevElev = 1; 
                } else if (y == 0) {
                    prevElev = grid[x - 1][y].getElevation();
                } else {
                    prevElev = grid[x][y - 1].getElevation();
                }
                int delta = rng.nextInt(3) - 1; 
                int finalElev = Math.max(0, Math.min(3, prevElev + delta));
                grid[x][y].setElevation(finalElev);
            }
        }
    }

    public void addCity(City c) { cities.add(c); }
    public List<City> getCities() { return cities; }
    public void addFacility(Facility f) { facilities.add(f); }
    public List<Facility> getFacilities() { return facilities; }
    public void addStop(Stop s) { stops.add(s); }
    public List<Stop> getStops() { return stops; }

    public City getCityAt(int x, int y) {
        for (City c : cities) {
            if (x >= c.getStartXX() && x < c.getStartXX() + c.getSizee() &&
                y >= c.getStartYY() && y < c.getStartYY() + c.getSizee()) return c;
        }
        return null;
    }

    public Facility getFacilityAt(int x, int y) {
        for (Facility f : facilities) {
            if (x >= f.getX() && x < f.getX() + 2 && y >= f.getY() && y < f.getY() + 2) return f;
        }
        return null;
    }

    public Stop getStopAt(int x, int y) {
        for (Stop s : stops) if (s.getX() == x && s.getY() == y) return s;
        return null;
    }

    public void removeStopAt(int x, int y) { stops.removeIf(s -> s.getX() == x && s.getY() == y); }
    public Tile getTile(int x, int y) { return isInBounds(x,y) ? grid[x][y] : null; }
    public boolean isInBounds(int x, int y) { return x >= 0 && x < width && y >= 0 && y < height; }

   
    public boolean checkSlopeConstraints(int x1, int y1, int x2, int y2) {
        Tile t1 = getTile(x1, y1);
        Tile t2 = getTile(x2, y2);
        if (t1 == null || t2 == null) return true;
        return Math.abs(t1.getElevation() - t2.getElevation()) <= 1;
    }
}
