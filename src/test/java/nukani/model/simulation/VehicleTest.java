package nukani.model.simulation;

import nukani.model.economy.Good;
import nukani.model.map.Route;
import nukani.model.map.Stop;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    private Vehicle vehicle;
    private Route routeTmp;

    @BeforeEach
    public void setUp() {
        routeTmp = new Route();
        routeTmp.addStop(new Stop(2, 2, "StopA"));
        routeTmp.addStop(new Stop(5, 5, "StopB"));
        vehicle = new Vehicle(2, 2, routeTmp, Good.coal(), 50, 3, 0.5);
    }

    @Test
    public void testInitialPosition() {
        assertEquals(2, vehicle.getX());
        assertEquals(2, vehicle.getY());
    }

    @Test
    public void testInitialLoadZero() {
        assertEquals(0, vehicle.getCurrentLoad());
    }

    @Test
    public void testVehicleIdNotNull() {
        assertNotNull(vehicle.getVehicleId());
    }

    @Test
    public void testCapacity() {
        assertEquals(50, vehicle.getCapacity());
    }

    @Test
    public void testCargoTypeNotNull() {
        assertNotNull(vehicle.getCargoType());
    }

    @Test
    public void testInitiallyNotWaiting() {
        assertFalse(vehicle.isWaitingForPlayerr());
    }

    @Test
    public void testWaitingActionInitial() {
        assertEquals("NONE", vehicle.getWaitingActionn());
    }

    @Test
    public void testAnimProgressInitial() {
        assertEquals(1.0f, vehicle.getAnimProgresss(), 0.01f);
    }

    @Test
    public void testInitialWaitingFalse() {
        assertFalse(vehicle.isWaitingForPlayerr());
    }

    @Test
    public void testWaitingActionNone() {
        assertEquals("NONE", vehicle.getWaitingActionn());
    }

    @Test
    public void testSetCurrentLoad() {
        vehicle.setCurrentLoad(5);
        assertEquals(5, vehicle.getCurrentLoad());
    }

    @Test
    public void testSetCurrentLoadZero() {
        vehicle.setCurrentLoad(0);
        assertEquals(0, vehicle.getCurrentLoad());
    }

    @Test
    public void testGetRoute() {
        assertNotNull(vehicle.getRoute());
    }

    @Test
    public void testCargoIsCoal() {
        assertEquals("Coal", vehicle.getCargoType().getName());
    }

    @Test
    public void testSpeedPositive() {
        assertTrue(vehicle.getSpeed() > 0);
    }

    @Test
    public void testMaintenanceCostPositive() {
        assertTrue(vehicle.getMaintenanceCost() > 0);
    }

    @Test
    public void testCapacityPositive() {
        assertTrue(vehicle.getCapacity() > 0);
    }

    @Test
    public void testPixelPositionInitial() {
        Route r2 = new Route();
        r2.addStop(new Stop(0, 0, "Origin"));
        Vehicle v2 = new Vehicle(0, 0, r2, Good.coal(), 10, 2, 0.1);
        assertEquals(0f, v2.getPixelXX(), 0.1f);
        assertEquals(0f, v2.getPixelYY(), 0.1f);
    }

    @Test
    public void testClearRoute() {
        vehicle.clearRoute();
        assertNull(vehicle.getRoute());
        assertFalse(vehicle.isWaitingForPlayerr());
        assertEquals("NONE", vehicle.getWaitingActionn());
    }

    @Test
    public void testGetRouteDisplayUnassigned() {
        vehicle.clearRoute();
        assertEquals("Unassigned", vehicle.getRouteDisplayy());
    }

    @Test
    public void testGetSellPricePositive() {
        assertTrue(vehicle.getSellPricee() > 0);
    }

    @Test
    public void testSellPriceCoalTruck() {
        Vehicle coalTruckk = new Vehicle(0, 0, new Route(), Good.coal(), 10, 2, 1.0);
        assertEquals(400, coalTruckk.getSellPricee());
    }

    @Test
    public void testClearRouteSetsNull() {
        vehicle.clearRoute();
        assertNull(vehicle.getRoute());
    }

    @Test
    public void testClearRouteResetsAction() {
        vehicle.clearRoute();
        assertEquals("NONE", vehicle.getWaitingActionn());
    }

    @Test
    public void testClearRouteResetsWaiting() {
        vehicle.clearRoute();
        assertFalse(vehicle.isWaitingForPlayerr());
    }

    @Test
    public void testRouteDisplayWithRoute() {
        String disppp = vehicle.getRouteDisplayy();
        assertNotNull(disppp);
        assertFalse(disppp.isEmpty());
    }

    @Test
    public void testSellPriceDefault() {
        assertTrue(vehicle.getSellPricee() > 0);
    }

    @Test
    public void testGetSpeedNotNegative() {
        assertTrue(vehicle.getSpeed() >= 0);
    }

    @Test
    public void testSetAndGetCurrentStopIndex() {
        vehicle.setCurrentStopIndex(1);
        assertEquals(1, vehicle.getCurrentStopIndex());
    }

    @Test
    public void testGetLastX() {
        assertEquals(2, vehicle.getLastX());
    }

    @Test
    public void testGetLastY() {
        assertEquals(2, vehicle.getLastY());
    }
}
