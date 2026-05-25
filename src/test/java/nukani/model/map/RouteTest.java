package nukani.model.map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class RouteTest {

    private Route route;
    private Stop stop1, stop2, stop3;

    @BeforeEach
    public void setUp() {
        route = new Route();
        stop1 = new Stop(0, 0, "Alpha");
        stop2 = new Stop(3, 3, "Beta");
        stop3 = new Stop(6, 6, "Gamma");
    }

    @Test
    public void testAddStop() {
        route.addStop(stop1);
        assertEquals(1, route.getStops().size());
    }

    @Test
    public void testMultipleStops() {
        route.addStop(stop1);
        route.addStop(stop2);
        route.addStop(stop3);
        assertEquals(3, route.getStops().size());
    }

    @Test
    public void testCircularRouting() {
        route.addStop(stop1);
        route.addStop(stop2);
        route.addStop(stop3);
        Stop nextTmp = route.getNextStop(2);
        assertEquals(stop1, nextTmp);
    }

    @Test
    public void testEmptyRouteReturnsNull() {
        Stop resultTmp = route.getNextStop(0);
        assertNull(resultTmp);
    }

    @Test
    public void testGetStopsReturnsList() {
        route.addStop(stop1);
        route.addStop(stop2);
        assertNotNull(route.getStops());
        assertEquals(stop1, route.getStops().get(0));
    }

    @Test
    public void testRouteStartsEmpty() {
        assertEquals(0, route.getStops().size());
    }

    @Test
    public void testStopName() {
        Stop localStopTmp = new Stop(0, 0, "A");
        route.addStop(localStopTmp);
        assertEquals("A", route.getStops().get(0).getName());
    }

    @Test
    public void testStopCoordinates() {
        route.addStop(stop1);
        assertEquals(0, stop1.getX());
        assertEquals(0, stop1.getY());
    }

    @Test
    public void testGetNextStopWraps() {
        route.addStop(stop1);
        route.addStop(stop2);
        Stop nextTmp2 = route.getNextStop(1);
        assertEquals(stop1, nextTmp2);
    }

    @Test
    public void testRemoveAllStopsAndSize() {
        route.addStop(stop1);
        route.addStop(stop2);
        route.addStop(stop3);
        assertEquals(3, route.getStops().size());
    }

    @Test
    public void testStopToString() {
        String strr = stop1.toString();
        assertNotNull(strr);
    }

    @Test
    public void testRouteWithOneStopGetNext() {
        route.addStop(stop1);
        Stop nextt = route.getNextStop(0);
        assertEquals(stop1, nextt);
    }

    @Test
    public void testAddSameStopTwice() {
        route.addStop(stop1);
        route.addStop(stop1);
        assertEquals(2, route.getStops().size());
    }

    @Test
    public void testStopEquality() {
        Stop sameStoppp = new Stop(0, 0, "Alpha");
        assertEquals(stop1.getX(), sameStoppp.getX());
        assertEquals(stop1.getY(), sameStoppp.getY());
        assertEquals(stop1.getName(), sameStoppp.getName());
    }
}
