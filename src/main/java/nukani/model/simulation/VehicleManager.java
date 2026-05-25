package nukani.model.simulation;

import nukani.model.economy.EconomyManager;
import nukani.model.map.RoadGraph;
import nukani.model.map.Map;

import java.util.ArrayList;
import java.util.List;

public class VehicleManager {
    private List<Vehicle> vehicles;
    private List<Vehicle> unassignedVehicless = new ArrayList<>();
    private RoadGraph graphRef;
    private EconomyManager ecoRef;
    private GameStats statsRef;

    public VehicleManager(RoadGraph graph, EconomyManager eco) {
        this.vehicles = new ArrayList<>();
        this.graphRef = graph;
        this.ecoRef = eco;
    }

    public void setStatsRef(GameStats s) { statsRef = s; }
    public void setGraphRef(RoadGraph g) { graphRef = g; }

    public void addVehicle(Vehicle v) {
        vehicles.add(v);
    }

    public void addUnassignedVehiclee(Vehicle v) {
        unassignedVehicless.add(v);
        if (statsRef != null) statsRef.recordVehicleBought();
    }

    public List<Vehicle> getUnassignedVehicless() {
        return unassignedVehicless;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void updateAllAnimations() {
        for (Vehicle v : vehicles) {
            v.updateAnimation();
        }
    }

    public boolean canEnterTile(Vehicle self, int targetX, int targetY, int fromX, int fromY) {
        int vehiclesOnTile = 0;
        for (Vehicle v : vehicles) {
            if (v == self) continue;
            if (v.getX() == targetX && v.getY() == targetY) {
                vehiclesOnTile++;
                if (v.getLastX() == fromX && v.getLastY() == fromY) {
                    return false;
                }
            }
        }
        return vehiclesOnTile < 2;
    }

    public void unassignVehiclee(Vehicle v) {
        vehicles.remove(v);
        v.clearRoute();
        unassignedVehicless.add(v);
    }

    public void sellVehiclee(Vehicle v) {
        vehicles.remove(v);
    }

    public void tickAll(Map mapRef, float weatherMult, GameStats statss) {
        for (Vehicle v : vehicles) {
            v.tick(graphRef, ecoRef, mapRef, this, weatherMult, statss);
        }
    }
}
