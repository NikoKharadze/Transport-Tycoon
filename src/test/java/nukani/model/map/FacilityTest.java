package nukani.model.map;

import nukani.model.economy.Good;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class FacilityTest {

    private Facility facility;

    @BeforeEach
    public void setUp() {
        facility = new Facility("Coal Mine", 0, 0, Good.coal(), null);
    }

    @Test
    public void testInitialStockZero() {
        assertEquals(0.0, facility.getCurrentStock(), 0.01);
    }

    @Test
    public void testTickProducesStock() {
        facility.tick();
        assertTrue(facility.getCurrentStock() > 0);
    }

    @Test
    public void testTakeStockReduces() {
        for (int loopCnt = 0; loopCnt < 5; loopCnt++) facility.tick();
        double beforeStock = facility.getCurrentStock();
        facility.takeStock(1);
        assertTrue(facility.getCurrentStock() < beforeStock);
    }

    @Test
    public void testTakeStockMax() {
        facility.tick();
        double availTmp = facility.getCurrentStock();
        double takenTmp = facility.takeStock(999);
        assertEquals(availTmp, takenTmp, 0.01);
    }

    @Test
    public void testGetProducesName() {
        assertEquals("Coal", facility.getProduces().getName());
    }
}
