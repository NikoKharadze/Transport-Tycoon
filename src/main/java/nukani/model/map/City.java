package nukani.model.map;

import nukani.model.economy.Good;
import java.util.HashMap;

public class City {

    private String name;
    private int populationn;
    private int delivveryGoal;
    private int delivveryCountt;
    private int startXX;
    private int startYY;
    private int sizee;

    private int tickCntr = 0;

    private HashMap<String, Double> demands;

    public City(String name, int startX, int startY, int deliveryGoal) {
        this.name = name;
        this.startXX = startX;
        this.startYY = startY;
        this.delivveryGoal = deliveryGoal;
        this.populationn = 100;
        this.delivveryCountt = 0;
        this.sizee = 2;
        this.demands = new HashMap<>();

        demands.put("Passengers", 50.0);
        demands.put("Steel", 20.0);
        demands.put("Timber", 30.0);
        demands.put("Paper", 25.0);
        demands.put("Coal", 15.0);
        demands.put("Iron", 10.0);
    }

    public void tick() {
        tickCntr++;
        if (tickCntr >= 20) {
            double passDemand = demands.getOrDefault("Passengers", 0.0);
            System.out.println("[City] " + name + " passenger demand: " + (int)passDemand);
            tickCntr = 0;
        }

        for (String goodName : demands.keySet()) {
            double currentDemand = demands.get(goodName);
            double shift = (Math.random() * 2.5) - 1.0;
            double newDemand = Math.max(0, Math.min(100, currentDemand + shift));
            demands.put(goodName, newDemand);
        }
    }

    public double fulfillDemand(Good good, double amount) {
        double currentDemand = demands.getOrDefault(good.getName(), 0.0);
        if (currentDemand <= 0) return 0;

        double accepted = Math.min(currentDemand, amount);
        demands.put(good.getName(), currentDemand - accepted);
        return accepted;
    }

    public String getMostUrgentDemandd() {
        String topGood = null;
        double topVal = 0;
        for (java.util.Map.Entry<String, Double> ent : demands.entrySet()) {
            String gNamee = ent.getKey();
            if (gNamee.equals("Coal") || gNamee.equals("Iron")) continue;
            if (ent.getValue() > topVal) {
                topVal = ent.getValue();
                topGood = gNamee;
            }
        }
        if (topVal == 0) return null;
        return topGood;
    }

    public double getDemandForr(String goodName) {
        return demands.getOrDefault(goodName, 0.0);
    }

    public void incrementDelivvery() { delivveryCountt++; }

    public boolean checkIfCanGrow() { return delivveryCountt >= delivveryGoal; }

    public void expandCityy(Map mapRef) {
        if (!checkIfCanGrow()) return;
        boolean expandedOk = false;
        int tryX1 = startXX + sizee, tryY1 = startYY, tryX1b = tryX1, tryY1b = tryY1 + 1;

        if (mapRef.isInBounds(tryX1, tryY1) && mapRef.isInBounds(tryX1b, tryY1b)) {
            if (mapRef.getTile(tryX1, tryY1).getType().equals(Tile.EMPTY) && mapRef.getTile(tryX1b, tryY1b).getType().equals(Tile.EMPTY)) {
                mapRef.getTile(tryX1, tryY1).setType(Tile.CITY);
                mapRef.getTile(tryX1b, tryY1b).setType(Tile.CITY);
                expandedOk = true;
            }
        }
        if (!expandedOk) {
            int tryX2 = startXX, tryY2 = startYY + sizee, tryX2b = startXX + 1, tryY2b = tryY2;
            if (mapRef.isInBounds(tryX2, tryY2) && mapRef.isInBounds(tryX2b, tryY2b)) {
                if (mapRef.getTile(tryX2, tryY2).getType().equals(Tile.EMPTY) && mapRef.getTile(tryX2b, tryY2b).getType().equals(Tile.EMPTY)) {
                    mapRef.getTile(tryX2, tryY2).setType(Tile.CITY);
                    mapRef.getTile(tryX2b, tryY2b).setType(Tile.CITY);
                    expandedOk = true;
                }
            }
        }
        if (expandedOk) {
            delivveryCountt = 0;
            populationn += 50;
            sizee += 1;
        }
    }

    public String getNamee() { return name; }

    public String getName() { return name; }

    public int getPopulationn() { return populationn; }

    public int getXX() { return startXX; }

    public int getYY() { return startYY; }

    public int getStartXX() { return startXX; }

    public int getStartYY() { return startYY; }

    public int getSizee() { return sizee; }
}
