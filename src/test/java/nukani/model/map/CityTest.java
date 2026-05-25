package nukani.model.map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class CityTest {

    private City city;
    private Map map;

    @BeforeEach
    public void setUp() {
        city = new City("Test", 0, 0, 3);
        map = new Map(10, 10);
        for (int x2 = 0; x2 < 10; x2++) {
            for (int j2 = 0; j2 < 10; j2++) {
                map.getTile(x2, j2).setElevation(0);
            }
        }
    }

    @Test
    public void testInitialPopulation() {
        assertEquals(100, city.getPopulationn());
    }

    @Test
    public void testDeliveryGoalMet() {
        city.incrementDelivvery();
        city.incrementDelivvery();
        city.incrementDelivvery();
        assertTrue(city.checkIfCanGrow());
    }

    @Test
    public void testDeliveryGoalNotMet() {
        city.incrementDelivvery();
        city.incrementDelivvery();
        assertFalse(city.checkIfCanGrow());
    }

    @Test
    public void testCityName() {
        assertEquals("Test", city.getName());
    }

    @Test
    public void testCityExpands() {
        city.incrementDelivvery();
        city.incrementDelivvery();
        city.incrementDelivvery();
        city.expandCityy(map);
        assertEquals(Tile.CITY, map.getTile(2, 0).getType());
    }
}
