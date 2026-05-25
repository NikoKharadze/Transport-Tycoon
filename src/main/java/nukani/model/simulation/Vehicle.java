package nukani.model.simulation;

import nukani.model.economy.Good;
import nukani.model.map.RoadGraph;
import nukani.model.map.Route;
import nukani.model.map.Stop;
import java.util.List;

public class Vehicle {
    private int x, y;
    private int lastX, lastY;
    private Route route;
    private int currentStopIndex;
    private Good cargoType;

    private int capacity;
    private int speed;
    private double maintenanceCost;

    private int currentLoad;
    private int moveTimer;
    private List<int[]> currentPath;

    float animProgresss = 1.0f;
    float pixelXX, pixelYY;
    static final float ANIM_SPEED = 0.18f;

    private String vehicleIdd;
    private static int truckkCounter = 0;
    private static int bussCounter = 0;

    private boolean waitingForPlayerr = false;
    private String waitingActionn = "NONE";
    private Stop currentWaitingStoop = null;
    private GameStats statssRef = null;

    public Vehicle(int startX, int startY, Route route, Good cargoType, int capacity, int speed, double maintenanceCost) {
        this.x = startX;
        this.y = startY;
        this.lastX = startX;
        this.lastY = startY;
        this.route = route;
        this.cargoType = cargoType;
        this.capacity = capacity;
        this.speed = speed;
        this.maintenanceCost = maintenanceCost;
        this.currentLoad = 0;
        this.currentStopIndex = 0;
        this.moveTimer = 0;
        this.pixelXX = startX * 32f;
        this.pixelYY = startY * 32f;
        this.animProgresss = 1.0f;
        if (cargoType.getName().equals("Passengers")) {
            bussCounter++;
            this.vehicleIdd = "B" + bussCounter;
        } else {
            truckkCounter++;
            this.vehicleIdd = "T" + truckkCounter;
        }
    }

    public void updateAnimation() {
        if (animProgresss < 1.0f) {
            animProgresss += ANIM_SPEED;
            if (animProgresss > 1.0f) animProgresss = 1.0f;
            float targetPixX = x * 32f;
            float targetPixY = y * 32f;
            float prevPixX = lastX * 32f;
            float prevPixY = lastY * 32f;
            pixelXX = prevPixX + (targetPixX - prevPixX) * animProgresss;
            pixelYY = prevPixY + (targetPixY - prevPixY) * animProgresss;
        } else {
            pixelXX = x * 32f;
            pixelYY = y * 32f;
        }
    }

    public void assignRoute(Route r, int startX, int startY) {
        this.route = r;
        this.x = startX;
        this.y = startY;
        this.lastX = startX;
        this.lastY = startY;
        this.pixelXX = startX * 32f;
        this.pixelYY = startY * 32f;
        this.currentStopIndex = 0;
        this.currentPath = null;
        this.waitingForPlayerr = false;
        this.waitingActionn = "NONE";
        this.currentWaitingStoop = null;
    }

    public void tick(RoadGraph graph, nukani.model.economy.EconomyManager economy, nukani.model.map.Map map, VehicleManager vManager, float weatherMult, GameStats statss) {
        if (route == null || route.getStops().isEmpty()) return;
        if (waitingForPlayerr) return;

        this.statssRef = statss;
        economy.deductCapital(maintenanceCost * 0.1);

        moveTimer++;
        if (moveTimer < (int)(speed / weatherMult)) return;

        if (currentPath == null || currentPath.isEmpty()) {
            Stop nextStop = route.getNextStop(currentStopIndex);
            currentPath = graph.findPath(this.x, this.y, nextStop.getX(), nextStop.getY());

            if (!currentPath.isEmpty()) {
                boolean pathValidd = true;
                for (int pii = 1; pii < currentPath.size() - 1; pii++) {
                    int[] stepTmp = currentPath.get(pii);
                    nukani.model.map.Tile stepTilee = map.getTile(stepTmp[0], stepTmp[1]);
                    if (stepTilee == null) { pathValidd = false; break; }
                    if (!stepTilee.getType().equals(nukani.model.map.Tile.ROAD) && map.getStopAt(stepTmp[0], stepTmp[1]) == null) {
                        pathValidd = false;
                        break;
                    }
                }
                if (!pathValidd) { currentPath = null; return; }
            }

            if (!currentPath.isEmpty() && currentPath.get(0)[0] == this.x && currentPath.get(0)[1] == this.y) {
                currentPath.remove(0);
            }

            if (currentPath.isEmpty()) return;
        }

        int[] nextStep = currentPath.get(0);

        if (!vManager.canEnterTile(this, nextStep[0], nextStep[1], this.x, this.y)) {
            return;
        }

        currentPath.remove(0);
        this.lastX = this.x;
        this.lastY = this.y;
        this.x = nextStep[0];
        this.y = nextStep[1];
        this.moveTimer = 0;
        this.animProgresss = 0.0f;

        Stop targetStop = route.getNextStop(currentStopIndex);
        if (this.x == targetStop.getX() && this.y == targetStop.getY()) {
            nukani.model.map.Facility facHere = map.getFacilityAt(this.x, this.y);
            nukani.model.map.City cityHere = map.getCityAt(this.x, this.y);

            boolean isAdjacentToFacility = (facHere != null);
            boolean isAdjacentToCity = (cityHere != null);

            int[][] neighborDirs = {{x+1,y},{x-1,y},{x,y+1},{x,y-1}};
            for (int[] nd : neighborDirs) {
                if (map.isInBounds(nd[0], nd[1])) {
                    if (map.getFacilityAt(nd[0], nd[1]) != null) isAdjacentToFacility = true;
                    if (map.getCityAt(nd[0], nd[1]) != null) isAdjacentToCity = true;
                }
            }

            if (isAdjacentToFacility && currentLoad == 0) {
                waitingActionn = "LOAD";
            } else if (isAdjacentToCity && currentLoad > 0) {
                waitingActionn = "UNLOAD";
            } else if (currentLoad > 0) {
                waitingActionn = "UNLOAD";
            } else {
                waitingActionn = "LOAD";
            }
            waitingForPlayerr = true;
            currentWaitingStoop = targetStop;
        }
    }

    public void executeLoadd(nukani.model.map.Map map, nukani.model.economy.EconomyManager economy) {
        if (route == null || route.getStops().isEmpty()) return;

        nukani.model.map.Facility facToLoad = map.getFacilityAt(this.x, this.y);
        if (facToLoad == null) {
            int[][] nbDirs = {{x+1,y},{x-1,y},{x,y+1},{x,y-1}};
            for (int[] nd : nbDirs) {
                if (map.isInBounds(nd[0], nd[1])) {
                    nukani.model.map.Facility fNb = map.getFacilityAt(nd[0], nd[1]);
                    if (fNb != null) { facToLoad = fNb; break; }
                }
            }
        }

        if (facToLoad != null) {
            int amountLoadedd = (int) facToLoad.takeStock(capacity - currentLoad);
            currentLoad += amountLoadedd;
        } else if (map.getCityAt(this.x, this.y) != null && cargoType.getName().equals("Passengers")) {
            currentLoad = capacity;
        }
        waitingForPlayerr = false;
        waitingActionn = "NONE";
        currentStopIndex = (currentStopIndex + 1) % route.getStops().size();
        currentPath = null;
        moveTimer = 0;
    }

    public void executeUnloadd(nukani.model.map.Map map, nukani.model.economy.EconomyManager economy) {
        if (route == null || route.getStops().isEmpty()) return;
        if (currentLoad > 0) {
            double profitt = currentLoad * cargoType.getRevenuePerUnit();
            economy.processTransaction(profitt);
            if (statssRef != null) statssRef.recordDelivery(profitt);

            nukani.model.map.City nearestCity = map.getCityAt(this.x, this.y);
            if (nearestCity == null) {
                int[][] nbDirs2 = {{x+1,y},{x-1,y},{x,y+1},{x,y-1}};
                for (int[] nd2 : nbDirs2) {
                    if (map.isInBounds(nd2[0], nd2[1])) {
                        nukani.model.map.City cNb = map.getCityAt(nd2[0], nd2[1]);
                        if (cNb != null) { nearestCity = cNb; break; }
                    }
                }
            }
            if (nearestCity != null) {
                nearestCity.incrementDelivvery();
                nearestCity.expandCityy(map);
            }
            currentLoad = 0;
        }
        waitingForPlayerr = false;
        waitingActionn = "NONE";
        currentStopIndex = (currentStopIndex + 1) % route.getStops().size();
        currentPath = null;
        moveTimer = 0;
    }

    public void clearRoute() {
        this.route = null;
        this.currentPath = null;
        this.waitingForPlayerr = false;
        this.waitingActionn = "NONE";
    }

    public String getRouteDisplayy() {
        if (route == null || route.getStops().isEmpty()) return "Unassigned";
        java.util.List<nukani.model.map.Stop> stoppsList = route.getStops();
        if (stoppsList.size() == 2) {
            return stoppsList.get(0).getName() + " -> " + stoppsList.get(1).getName();
        }
        return stoppsList.get(0).getName() + " -> ... -> " + stoppsList.get(stoppsList.size() - 1).getName();
    }

    public int getSellPricee() {
        String cargName = cargoType.getName();
        if (cargName.equals("Coal") && capacity == 10) return 400;
        if (cargName.equals("Coal") && capacity == 30) return 1000;
        if (cargName.equals("Timber")) return 450;
        if (cargName.equals("Iron")) return 600;
        if (cargName.equals("Steel")) return 1100;
        if (cargName.equals("Passengers") && capacity == 20) return 750;
        if (cargName.equals("Passengers") && capacity == 40) return 1500;
        return 500;
    }

    public void setCurrentLoad(int load) { currentLoad = load; }
    public void setCurrentStopIndex(int idx) { currentStopIndex = idx; }

    public boolean isWaitingForPlayerr() { return waitingForPlayerr; }
    public String getWaitingActionn() { return waitingActionn; }
    public Stop getCurrentWaitingStoop() { return currentWaitingStoop; }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getLastX() { return lastX; }
    public int getLastY() { return lastY; }
    public Good getCargoType() { return cargoType; }
    public int getCurrentLoad() { return currentLoad; }
    public int getCapacity() { return capacity; }
    public int getSpeed() { return speed; }
    public double getMaintenanceCost() { return maintenanceCost; }
    public int getCurrentStopIndex() { return currentStopIndex; }
    public Route getRoute() { return route; }
    public String getVehicleId() { return vehicleIdd; }
    public float getPixelXX() { return pixelXX; }
    public float getPixelYY() { return pixelYY; }
    public float getAnimProgresss() { return animProgresss; }
    public String getVehicleIdd() { return vehicleIdd; }
}
