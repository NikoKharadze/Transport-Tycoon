package nukani.model.economy;

public class Good {

    private String name;
    private double productionRate;
    private double consumptionRate;
    private double revenuePerUnit;

    
    public Good(String name, double productionRate, double consumptionRate, double revenuePerUnit) {
        this.name = name;
        this.productionRate = productionRate;
        this.consumptionRate = consumptionRate;
        this.revenuePerUnit = revenuePerUnit;
    }

    public String getName() {
        return name;
    }

    public double getProductionRate() {
        return productionRate;
    }

    public double getConsumptionRate() {
        return consumptionRate;
    }

    public double getRevenuePerUnit() {
        return revenuePerUnit;
    }

    
    public static Good coal() { return new Good("Coal", 3.0, 2.0, 50.0); }

    public static Good iron() { return new Good("Iron", 3.0, 2.0, 75.0); }

    public static Good steel() { return new Good("Steel", 1.5, 3.0, 150.0); }

    public static Good timber() { return new Good("Timber", 4.0, 2.0, 40.0); }

    public static Good paper() { return new Good("Paper", 2.0, 2.0, 60.0); }

    public static Good passengers() { return new Good("Passengers", 10.0, 10.0, 25.0); }
}
