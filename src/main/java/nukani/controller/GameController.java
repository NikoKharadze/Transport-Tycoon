package nukani.controller;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import nukani.model.map.*;
import nukani.model.simulation.GameState;
import nukani.model.simulation.GameStats;
import nukani.model.simulation.SaveManager;
import nukani.model.simulation.SimulationEngine;
import nukani.model.simulation.Vehicle;
import nukani.model.simulation.VehicleManager;
import nukani.model.simulation.Weather;

public class GameController {
    private Map map;
    private EconomyManager economy;
    private SimulationEngine engine;
    private RoadGraph roadGraph;
    private RoadManager roadManager;
    private VehicleManager vehicleManager;
    private SaveManager saveManagerr;
    private Weather weatherr;
    private GameStats statss;
    private String currentPlayerNamee;

    private int tickCountt = 0;

    public GameController() {
        startNewGame();
        engine = new SimulationEngine(economy);
        saveManagerr = new SaveManager();

        engine.addTickListener(() -> {
            tickCountt++;
            weatherr.tick();
            vehicleManager.tickAll(map, weatherr.getSpeedMultiplierr(), statss);
            for (City c : map.getCities()) c.tick();
            for (Facility f : map.getFacilities()) f.tick();
            statss.updateHighestCapitall(economy.getCapital());
        });
    }

    public void startNewGame() {
        map = new Map(50, 50);
        economy = new EconomyManager(10000);
        roadGraph = new RoadGraph();
        roadManager = new RoadManager(map, roadGraph);
        vehicleManager = new VehicleManager(roadGraph, economy);
        weatherr = new Weather();
        statss = new GameStats();
        roadManager.setStatss(statss);
        vehicleManager.setStatsRef(statss);
        if (engine != null) engine.resetEconomy(economy);

        roadGraph.setMapReff(map);

        spawnCity("Capital", 23, 23);
        spawnCity("North Port", 5, 5);
        spawnCity("South Hub", 42, 42);
        spawnCity("West End", 5, 42);

        spawnFacility("Coal Mine", 15, 5, Good.coal(), null);
        spawnFacility("Iron Mine", 35, 5, Good.iron(), null);
        spawnFacility("Forestry", 5, 25, Good.timber(), null);
        spawnFacility("Steel Mill", 25, 10, Good.steel(), Good.iron());
        spawnFacility("Paper Mill", 15, 35, Good.paper(), Good.timber());
        spawnFacility("Power Plant", 35, 30, Good.passengers(), Good.coal());

        spawnStarterRoad(24, 22, 25, 12);
    }

    private void spawnCity(String n, int x, int y) {
        City c = new City(n, x, y, 3);
        map.addCity(c);
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
            map.getTile(x + i, y + j).setType(Tile.CITY);
            roadGraph.addNode(x + i, y + j);
        }
    }

    private void spawnFacility(String n, int x, int y, Good p, Good c) {
        Facility f = new Facility(n, x, y, p, c);
        map.addFacility(f);
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
            map.getTile(x + i, y + j).setType(Tile.FACILITY);
            roadGraph.addNode(x + i, y + j);
        }
    }

    public GameState buildGameStatee() {
        String pName = currentPlayerNamee != null ? currentPlayerNamee : "Player";
        return new GameState(map, economy.getCapital(), tickCountt, vehicleManager.getVehicles(), pName, statss);
    }

    public void restoreGameStatee(GameState state) {
        if (state == null) return;

        for (int x = 0; x < map.width; x++) {
            for (int y = 0; y < map.height; y++) {
                int typeInt = state.tileTypes[x][y];
                String typeStr = Tile.EMPTY;
                if (typeInt == 1) typeStr = Tile.ROAD;
                else if (typeInt == 2) typeStr = Tile.CITY;
                else if (typeInt == 3) typeStr = Tile.FACILITY;
                map.getTile(x, y).setType(typeStr);
                map.getTile(x, y).setElevation(state.tileElevations[x][y]);
            }
        }

        double capitalDelta = state.capital - economy.getCapital();
        economy.processTransaction(capitalDelta);
        tickCountt = state.currentTick;

        if (statss == null) statss = new GameStats();
        statss.setTotalDeliveriess(state.savedTotalDeliveriess);
        statss.setTotalRevenuee(state.savedTotalRevenuee);
        statss.setTotalRoadsBuiltt(state.savedTotalRoadsBuiltt);
        statss.setTotalVehiclesBoughtt(state.savedTotalVehiclesBoughtt);
        statss.setHighestCapitall(state.savedHighestCapitall);

        vehicleManager.getVehicles().clear();

        roadGraph = new RoadGraph();
        roadManager = new RoadManager(map, roadGraph);
        roadManager.setStatss(statss);
        vehicleManager.setGraphRef(roadGraph);
        roadGraph.setMapReff(map);

        for (int x = 0; x < map.width; x++) {
            for (int y = 0; y < map.height; y++) {
                String tTypTmp = map.getTile(x, y).getType();
                if (tTypTmp.equals(Tile.ROAD) || tTypTmp.equals(Tile.CITY) || tTypTmp.equals(Tile.FACILITY)) {
                    roadGraph.addNode(x, y);
                }
            }
        }
        for (int x = 0; x < map.width; x++) {
            for (int y = 0; y < map.height; y++) {
                if (!roadGraph.hasNode(x, y)) continue;
                int[][] adjDirs = {{x+1,y},{x-1,y},{x,y+1},{x,y-1}};
                for (int[] adjTmp : adjDirs) {
                    int nx = adjTmp[0], ny = adjTmp[1];
                    if (map.isInBounds(nx, ny) && roadGraph.hasNode(nx, ny)) {
                        roadGraph.addEdge(x, y, nx, ny);
                    }
                }
            }
        }

        for (GameState.VehicleSnapshot snap : state.vehicleSnapshots) {
            nukani.model.economy.Good cargoGood;
            if (snap.cargoTypeName.equals("Iron")) cargoGood = nukani.model.economy.Good.iron();
            else if (snap.cargoTypeName.equals("Steel")) cargoGood = nukani.model.economy.Good.steel();
            else if (snap.cargoTypeName.equals("Timber")) cargoGood = nukani.model.economy.Good.timber();
            else if (snap.cargoTypeName.equals("Paper")) cargoGood = nukani.model.economy.Good.paper();
            else if (snap.cargoTypeName.equals("Passengers")) cargoGood = nukani.model.economy.Good.passengers();
            else cargoGood = nukani.model.economy.Good.coal();

            nukani.model.map.Route restoredRoute = new nukani.model.map.Route();
            if (snap.stopXs != null) {
                for (int i2 = 0; i2 < snap.stopXs.length; i2++) {
                    restoredRoute.addStop(new nukani.model.map.Stop(snap.stopXs[i2], snap.stopYs[i2], snap.stopNames[i2]));
                }
            }

            Vehicle restoredV = new Vehicle(snap.posX, snap.posY, restoredRoute, cargoGood, snap.capacity, snap.speed, snap.maintenanceCost);
            restoredV.setCurrentLoad(snap.currentLoad);
            restoredV.setCurrentStopIndex(snap.currentStopIndex);
            vehicleManager.addVehicle(restoredV);
        }

        System.out.println("[GameController] Game state restored. Capital: " + state.capital + " Vehicles: " + state.vehicleSnapshots.size());
    }

    public void setPlayerNamee(String name) { currentPlayerNamee = name; }
    public String getPlayerNamee() { return currentPlayerNamee; }
    public int getTickCountt() { return tickCountt; }
    public SaveManager getSaveManagerr() { return saveManagerr; }
    public Map getMap() { return map; }
    public EconomyManager getEconomy() { return economy; }
    public SimulationEngine getEngine() { return engine; }
    public RoadManager getRoadManager() { return roadManager; }
    public VehicleManager getVehicleManager() { return vehicleManager; }
    public Weather getWeatherr() { return weatherr; }
    public GameStats getStatss() { return statss; }

    private void spawnStarterRoad(int x1, int y1, int x2, int y2) {
        int cx = x1;
        int cy = y1;

        while (cx != x2) {
            map.getTile(cx, cy).setType(Tile.ROAD);
            roadGraph.addNode(cx, cy);
            cx += (x2 > cx) ? 1 : -1;
        }
        while (cy != y2) {
            map.getTile(cx, cy).setType(Tile.ROAD);
            roadGraph.addNode(cx, cy);
            cy += (y2 > cy) ? 1 : -1;
        }
        map.getTile(cx, cy).setType(Tile.ROAD);
        roadGraph.addNode(cx, cy);

        for (int x = 0; x < map.width; x++) {
            for (int y = 0; y < map.height; y++) {
                if (roadGraph.hasNode(x, y)) {
                    int[][] dirs = {{x+1, y}, {x-1, y}, {x, y+1}, {x, y-1}};
                    for (int[] d : dirs) {
                        if (map.isInBounds(d[0], d[1]) && roadGraph.hasNode(d[0], d[1])) {
                            roadGraph.addEdge(x, y, d[0], d[1]);
                        }
                    }
                }
            }
        }
    }
}
