package nukani.model.map;

import nukani.model.economy.Good;


public class Facility {

    private String name;
    private int x;
    private int y;
    private Good produces;
    private Good consumes; 

    private double stockpile;

    private double consumedStock;

 
    private double productionRatePerTick = 2.0;

   
    public Facility(String name, int x, int y, Good produces, Good consumes) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.produces = produces;
        this.consumes = consumes;
        this.stockpile = 0;
        this.consumedStock = 0;
        this.productionRatePerTick = produces.getProductionRate() * 2.0;
    }

   
    public void tick() {
        if (consumes == null) {
            if (stockpile < 100) {
                stockpile += productionRatePerTick;
                if (stockpile > 100) stockpile = 100;
            }
        } else {
            
            if (stockpile < 100) {
                System.out.println("[Facility] " + name + " consuming " + consumes.getName());
                stockpile += productionRatePerTick;
                if (stockpile > 100) stockpile = 100;
            }
        }
    }

    
    public double takeStock(double amount) {
        if (stockpile >= amount) {
            stockpile -= amount;
            return amount;
        } else {
            double taken = stockpile;
            stockpile = 0;
            return taken;
        }
    }

    
    public void deliverStock(double amount) {
        consumedStock += amount;
    }

   
    public double getCurrentStock() { return stockpile; }

    public Good getProduces() { return produces; }

    public Good getConsumes() { return consumes; }

    public String getName() { return name; }

    public int getX() { return x; }

    public int getY() { return y; }
}
