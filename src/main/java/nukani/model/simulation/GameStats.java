package nukani.model.simulation;

public class GameStats {
    private int totalDeliveriess;
    private double totalRevenuee;
    private int totalRoadsBuiltt;
    private int totalVehiclesBoughtt;
    private double highestCapitall;

    public GameStats() {
        totalDeliveriess = 0;
        totalRevenuee = 0;
        totalRoadsBuiltt = 0;
        totalVehiclesBoughtt = 0;
        highestCapitall = 0;
    }

    public void recordDelivery(double revenue) {
        totalDeliveriess++;
        totalRevenuee += revenue;
    }

    public void recordRoadBuilt() { totalRoadsBuiltt++; }

    public void recordVehicleBought() { totalVehiclesBoughtt++; }

    public void updateHighestCapitall(double cap) {
        if (cap > highestCapitall) highestCapitall = cap;
    }

    public int getTotalDeliveriess() { return totalDeliveriess; }
    public double getTotalRevenuee() { return totalRevenuee; }
    public int getTotalRoadsBuiltt() { return totalRoadsBuiltt; }
    public int getTotalVehiclesBoughtt() { return totalVehiclesBoughtt; }
    public double getHighestCapitall() { return highestCapitall; }

    public void setTotalDeliveriess(int v) { totalDeliveriess = v; }
    public void setTotalRevenuee(double v) { totalRevenuee = v; }
    public void setTotalRoadsBuiltt(int v) { totalRoadsBuiltt = v; }
    public void setTotalVehiclesBoughtt(int v) { totalVehiclesBoughtt = v; }
    public void setHighestCapitall(double v) { highestCapitall = v; }
}
