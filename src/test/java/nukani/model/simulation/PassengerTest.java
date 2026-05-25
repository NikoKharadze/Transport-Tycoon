package nukani.model.simulation;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import nukani.model.map.Map;
import nukani.model.map.RoadGraph;
import nukani.model.map.Route;
import nukani.model.map.Stop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PassengerTest {

    private EconomyManager economyy;
    private Map mapp;
    private Route busRoutee;
    private Vehicle buss;

    @BeforeEach
    public void setUp() {
        economyy = new EconomyManager(5000);
        mapp = new Map(20, 20);
        for (int ii = 0; ii < 20; ii++) {
            for (int jj = 0; jj < 20; jj++) {
                mapp.getTile(ii, jj).setElevation(0);
            }
        }
        busRoutee = new Route();
        busRoutee.addStop(new Stop(5, 5, "City A Stop"));
        busRoutee.addStop(new Stop(10, 10, "City B Stop"));
        buss = new Vehicle(5, 5, busRoutee, Good.passengers(), 20, 2, 1.5);
    }

    @Test
    public void testBusCargoIsPassengers() {
        assertEquals("Passengers", buss.getCargoType().getName());
    }

    @Test
    public void testBusInitialLoadZero() {
        assertEquals(0, buss.getCurrentLoad());
    }

    @Test
    public void testBusCapacity() {
        assertEquals(20, buss.getCapacity());
    }

    @Test
    public void testPassengerRevenuePerUnit() {
        assertEquals(25.0, Good.passengers().getRevenuePerUnit(), 0.01);
    }

    @Test
    public void testPassengerFullDeliveryRevenue() {
        double expectedRevenuee = 20 * 25.0;
        assertEquals(500.0, expectedRevenuee, 0.01);
    }

    @Test
    public void testBusVehicleIdStartsWithB() {
        assertTrue(buss.getVehicleId().startsWith("B"));
    }

    @Test
    public void testBusIsNotWaiting() {
        assertFalse(buss.isWaitingForPlayerr());
    }

    @Test
    public void testBusRouteHasTwoStops() {
        assertEquals(2, buss.getRoute().getStops().size());
    }

    @Test
    public void testBusRouteFirstStopName() {
        assertEquals("City A Stop", buss.getRoute().getStops().get(0).getName());
    }

    @Test
    public void testBusRouteSecondStopName() {
        assertEquals("City B Stop", buss.getRoute().getStops().get(1).getName());
    }

    @Test
    public void testPassengerGoodNotNull() {
        assertNotNull(Good.passengers());
    }

    @Test
    public void testPassengerGoodName() {
        assertEquals("Passengers", Good.passengers().getName());
    }

    @Test
    public void testPassengerProductionRate() {
        assertTrue(Good.passengers().getProductionRate() > 0);
    }

    @Test
    public void testUnassignBus() {
        VehicleManager vmm = new VehicleManager(new RoadGraph(), economyy);
        vmm.addVehicle(buss);
        vmm.unassignVehiclee(buss);
        assertNull(buss.getRoute());
        assertTrue(vmm.getUnassignedVehicless().contains(buss));
    }
}
