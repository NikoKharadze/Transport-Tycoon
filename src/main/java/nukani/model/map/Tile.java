package nukani.model.map;


public class Tile {

    public static final String EMPTY = "EMPTY";
    public static final String ROAD = "ROAD";
    public static final String CITY = "CITY";
    public static final String FACILITY = "FACILITY";


    private int elevation;
    private String type;
    private boolean isOccupied;

    
    public Tile(String type, int elevation) {
        this.type = type;
        this.elevation = elevation;
        this.isOccupied = false;
    }

    
    public int getElevation() {
        return elevation;
    }

    
    public void setElevation(int elevation) {
        this.elevation = elevation;
    }

    
    public String getType() {
        return type;
    }

    
    public void setType(String type) {
        this.type = type;
    }

    
    public boolean isOccupied() {
        return isOccupied;
    }

    
    public void setOccupied(boolean isOccupied) {
        this.isOccupied = isOccupied;
    }

    
    public float getSpeedPenalty() {
        if (elevation >= 2) {
            return 0.6f;
        }
        return 1.0f;
    }
}
