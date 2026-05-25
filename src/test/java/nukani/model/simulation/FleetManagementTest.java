package nukani.model.simulation;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import nukani.model.map.RoadGraph;
import nukani.model.map.Route;
import nukani.model.map.Stop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FleetManagementTest {

    private EconomyManager economyy;
    private VehicleManager vmm;
    private Vehicle v1;
    private Vehicle v2;

    @BeforeEach
    public void setUp() {
        economyy = new EconomyManager(5000);
        vmm = new VehicleManager(new RoadGraph(), economyy);
        Route r1 = new Route();
        r1.addStop(new Stop(0, 0, "A"));
        r1.addStop(new Stop(1, 0, "B"));
        v1 = new Vehicle(0, 0, r1, Good.coal(), 10, 2, 1.0);
        v2 = new Vehicle(1, 0, r1, Good.passengers(), 20, 2, 1.5);
        vmm.addVehicle(v1);
        vmm.addVehicle(v2);
    }

    @Test
    public void testFleetInitialSize() {
        assertEquals(2, vmm.getVehicles().size());
    }

    @Test
    public void testUnassignVehicle() {
        vmm.unassignVehiclee(v1);
        assertFalse(vmm.getVehicles().contains(v1));
        assertTrue(vmm.getUnassignedVehicless().contains(v1));
    }

    @Test
    public void testUnassignClearsRoute() {
        vmm.unassignVehiclee(v1);
        assertNull(v1.getRoute());
    }

    @Test
    public void testUnassignSetsWaitingFalse() {
        vmm.unassignVehiclee(v1);
        assertFalse(v1.isWaitingForPlayerr());
    }

    @Test
    public void testSellVehicleRemovesFromFleet() {
        vmm.sellVehiclee(v1);
        assertFalse(vmm.getVehicles().contains(v1));
    }

    @Test
    public void testSellVehicleNotInUnassigned() {
        vmm.sellVehiclee(v1);
        assertFalse(vmm.getUnassignedVehicless().contains(v1));
    }

    @Test
    public void testSellPriceCoalTruck() {
        assertEquals(400, v1.getSellPricee());
    }

    @Test
    public void testSellPriceBus() {
        assertEquals(750, v2.getSellPricee());
    }

    @Test
    public void testSellPricePositive() {
        assertTrue(v1.getSellPricee() > 0);
        assertTrue(v2.getSellPricee() > 0);
    }

    @Test
    public void testFleetSizeAfterSell() {
        vmm.sellVehiclee(v1);
        assertEquals(1, vmm.getVehicles().size());
    }

    @Test
    public void testFleetSizeAfterUnassign() {
        vmm.unassignVehiclee(v1);
        assertEquals(1, vmm.getVehicles().size());
        assertEquals(1, vmm.getUnassignedVehicless().size());
    }

    @Test
    public void testClearRoute() {
        v1.clearRoute();
        assertNull(v1.getRoute());
    }

    @Test
    public void testClearRouteResetsWaiting() {
        v1.clearRoute();
        assertFalse(v1.isWaitingForPlayerr());
        assertEquals("NONE", v1.getWaitingActionn());
    }

    @Test
    public void testGetRouteDisplayUnassigned() {
        v1.clearRoute();
        assertEquals("Unassigned", v1.getRouteDisplayy());
    }

    @Test
    public void testGetRouteDisplayWithStops() {
        String displayy = v1.getRouteDisplayy();
        assertTrue(displayy.contains("A"));
        assertTrue(displayy.contains("B"));
    }

    @Test
    public void testGetSellPriceHeavyCoal() {
        Vehicle heavyVV = new Vehicle(0, 0, new Route(), Good.coal(), 30, 3, 2.0);
        assertEquals(1000, heavyVV.getSellPricee());
    }

    @Test
    public void testGetSellPriceExpressCoach() {
        Vehicle coachVV = new Vehicle(0, 0, new Route(), Good.passengers(), 40, 1, 3.0);
        assertEquals(1500, coachVV.getSellPricee());
    }

    @Test
    public void testGetSellPriceSteel() {
        Vehicle steelVV = new Vehicle(0, 0, new Route(), Good.steel(), 20, 3, 2.2);
        assertEquals(1100, steelVV.getSellPricee());
    }

    @Test
    public void testGetSellPriceIron() {
        Vehicle ironVV = new Vehicle(0, 0, new Route(), Good.iron(), 15, 3, 1.2);
        assertEquals(600, ironVV.getSellPricee());
    }

    @Test
    public void testGetSellPriceTimber() {
        Vehicle timberVV = new Vehicle(0, 0, new Route(), Good.timber(), 10, 2, 0.9);
        assertEquals(450, timberVV.getSellPricee());
    }
}
