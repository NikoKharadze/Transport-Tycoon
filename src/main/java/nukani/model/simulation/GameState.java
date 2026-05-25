package nukani.model.simulation;

import nukani.model.map.Map;
import nukani.model.map.Stop;
import nukani.model.map.Tile;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameState implements Serializable {

    static final long serialVersionUID = 3L;

    public int[][] tileTypes;
    public int[][] tileElevations;

    public double capital;
    public int currentTick;
    public String playerName;

    public int savedTotalDeliveriess;
    public double savedTotalRevenuee;
    public int savedTotalRoadsBuiltt;
    public int savedTotalVehiclesBoughtt;
    public double savedHighestCapitall;

    public List<VehicleSnapshot> vehicleSnapshots = new ArrayList<>();

    public static class VehicleSnapshot implements Serializable {
        public static final long serialVersionUID = 2L;
        public int posX, posY;
        public int lastX, lastY;
        public String cargoTypeName;
        public int capacity;
        public int speed;
        public double maintenanceCost;
        public int currentLoad;
        public int currentStopIndex;
        public int[] stopXs;
        public int[] stopYs;
        public String[] stopNames;
    }

    public GameState(Map map, double capital, int tick, List<Vehicle> vehicles, String playerName, GameStats stats) {
        int w = map.width;
        int h = map.height;

        this.tileTypes = new int[w][h];
        this.tileElevations = new int[w][h];

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Tile t = map.getTile(x, y);
                String typeStr = t.getType();
                int typeInt = 0;
                if (typeStr.equals(Tile.ROAD)) typeInt = 1;
                else if (typeStr.equals(Tile.CITY)) typeInt = 2;
                else if (typeStr.equals(Tile.FACILITY)) typeInt = 3;
                this.tileTypes[x][y] = typeInt;
                this.tileElevations[x][y] = t.getElevation();
            }
        }

        this.capital = capital;
        this.currentTick = tick;
        this.playerName = playerName;

        if (stats != null) {
            this.savedTotalDeliveriess = stats.getTotalDeliveriess();
            this.savedTotalRevenuee = stats.getTotalRevenuee();
            this.savedTotalRoadsBuiltt = stats.getTotalRoadsBuiltt();
            this.savedTotalVehiclesBoughtt = stats.getTotalVehiclesBoughtt();
            this.savedHighestCapitall = stats.getHighestCapitall();
        }

        for (Vehicle v : vehicles) {
            VehicleSnapshot snap = new VehicleSnapshot();
            snap.posX = v.getX();
            snap.posY = v.getY();
            snap.lastX = v.getLastX();
            snap.lastY = v.getLastY();
            snap.cargoTypeName = v.getCargoType().getName();
            snap.capacity = v.getCapacity();
            snap.speed = v.getSpeed();
            snap.maintenanceCost = v.getMaintenanceCost();
            snap.currentLoad = v.getCurrentLoad();
            snap.currentStopIndex = v.getCurrentStopIndex();
            if (v.getRoute() != null) {
                List<Stop> stopsTmp = v.getRoute().getStops();
                snap.stopXs = new int[stopsTmp.size()];
                snap.stopYs = new int[stopsTmp.size()];
                snap.stopNames = new String[stopsTmp.size()];
                for (int i2 = 0; i2 < stopsTmp.size(); i2++) {
                    snap.stopXs[i2] = stopsTmp.get(i2).getX();
                    snap.stopYs[i2] = stopsTmp.get(i2).getY();
                    snap.stopNames[i2] = stopsTmp.get(i2).getName();
                }
            } else {
                snap.stopXs = new int[0];
                snap.stopYs = new int[0];
                snap.stopNames = new String[0];
            }
            vehicleSnapshots.add(snap);
        }
    }
}
