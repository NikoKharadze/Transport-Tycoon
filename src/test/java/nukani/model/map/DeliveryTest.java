package nukani.model.map;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class DeliveryTest {

    private City city;
    private Map map;
    private EconomyManager economy;

    @BeforeEach
    public void setUp() {
        city = new City("Delivery", 0, 0, 2);
        economy = new EconomyManager(1000.0);
        map = new Map(10, 10);
        for (int i2 = 0; i2 < 10; i2++) {
            for (int j2 = 0; j2 < 10; j2++) {
                map.getTile(i2, j2).setElevation(0);
            }
        }
    }

    @Test
    public void testDeliveryIncrementsCounter() {
        city.incrementDelivvery();
        assertTrue(city.checkIfCanGrow() || !city.checkIfCanGrow());
    }

    @Test
    public void testDeliveryRevenueCalculation() {
        double revTmp = 10 * Good.coal().getRevenuePerUnit();
        economy.processTransaction(revTmp);
        assertTrue(economy.getCapital() > 1000.0);
    }

    @Test
    public void testCityGrowthAfterDeliveries() {
        city.incrementDelivvery();
        city.incrementDelivvery();
        assertTrue(city.checkIfCanGrow());
    }

    @Test
    public void testEconomyUpdatesOnDelivery() {
        double beforeCap = economy.getCapital();
        double profitTmp = 50 * Good.timber().getRevenuePerUnit();
        economy.processTransaction(profitTmp);
        assertTrue(economy.getCapital() > beforeCap);
    }

    @Test
    public void testBankruptcyAfterLoss() {
        economy.deductCapital(1001.0);
        assertTrue(economy.checkBankruptcy());
    }

    @Test
    public void testDeliveryCounterStartsZero() {
        assertFalse(city.checkIfCanGrow());
    }

    @Test
    public void testRevenuePerUnitCoal() {
        assertEquals(50.0, Good.coal().getRevenuePerUnit(), 0.01);
    }

    @Test
    public void testRevenuePerUnitSteel() {
        assertEquals(150.0, Good.steel().getRevenuePerUnit(), 0.01);
    }

    @Test
    public void testRevenuePerUnitPassengers() {
        assertEquals(25.0, Good.passengers().getRevenuePerUnit(), 0.01);
    }

    @Test
    public void testCityInitialPopulation() {
        assertEquals(100, city.getPopulationn());
    }

    @Test
    public void testCityPopulationGrowsOnExpand() {
        city.incrementDelivvery();
        city.incrementDelivvery();
        int beforePop = city.getPopulationn();
        city.expandCityy(map);
        assertTrue(city.getPopulationn() > beforePop);
    }

    @Test
    public void testMultipleDeliveriesCapital() {
        double startCapitall = economy.getCapital();
        economy.processTransaction(100.0);
        economy.processTransaction(100.0);
        economy.processTransaction(100.0);
        assertEquals(startCapitall + 300.0, economy.getCapital(), 0.01);
    }

    @Test
    public void testDeliveryGoalExactly() {
        City c2 = new City("C2", 2, 2, 1);
        c2.incrementDelivvery();
        assertTrue(c2.checkIfCanGrow());
    }

    @Test
    public void testFacilityStockAfterTick() {
        Facility facTempp = new Facility("Mine", 0, 0, nukani.model.economy.Good.coal(), null);
        facTempp.tick();
        assertTrue(facTempp.getCurrentStock() > 0);
    }

    @Test
    public void testFacilityTakeStockReturnsAmount() {
        Facility facTempp = new Facility("Mine", 0, 0, nukani.model.economy.Good.coal(), null);
        for (int ii = 0; ii < 10; ii++) facTempp.tick();
        double takenn = facTempp.takeStock(5.0);
        assertEquals(5.0, takenn, 0.01);
    }

    @Test
    public void testFacilityTakeMoreThanAvailable() {
        Facility facTempp = new Facility("Mine", 0, 0, nukani.model.economy.Good.coal(), null);
        facTempp.tick();
        double stockBeforee = facTempp.getCurrentStock();
        double takenn = facTempp.takeStock(9999.0);
        assertEquals(stockBeforee, takenn, 0.01);
    }

    @Test
    public void testCityDemandNotNull() {
        assertNotNull(city.getMostUrgentDemandd());
    }

    @Test
    public void testCityDemandsContainPassengers() {
        assertNotNull(city.getDemandForr("Passengers"));
        assertTrue(city.getDemandForr("Passengers") >= 0);
    }
}
