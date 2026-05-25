package nukani.model.economy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class EconomyManagerTest {

    private EconomyManager economy;

    @BeforeEach
    public void setUp() {
        economy = new EconomyManager(1000);
    }

    @Test
    public void testInitialCapital() {
        assertEquals(1000, economy.getCapital(), 0.01);
    }

    @Test
    public void testProcessTransaction() {
        economy.processTransaction(500);
        assertEquals(1500, economy.getCapital(), 0.01);
    }

    @Test
    public void testDeductCapital() {
        economy.deductCapital(200);
        assertEquals(800, economy.getCapital(), 0.01);
    }

    @Test
    public void testBankruptcyDetection() {
        economy.deductCapital(1000);
        assertTrue(economy.checkBankruptcy());
    }

    @Test
    public void testNearBankruptcy() {
        economy.deductCapital(600);
        assertTrue(economy.isNearBankruptcy());
    }

    @Test
    public void testNotBankruptWhenCapitalPositive() {
        assertFalse(economy.checkBankruptcy());
    }

    @Test
    public void testMultipleTransactions() {
        economy.processTransaction(100);
        economy.processTransaction(200);
        economy.processTransaction(300);
        assertEquals(1600, economy.getCapital(), 0.01);
    }

    @Test
    public void testDeductBeyondZero() {
        economy.deductCapital(1500);
        assertTrue(economy.getCapital() < 0);
    }

    @Test
    public void testGoodsListSize() {
        assertEquals(4, economy.getGoodsList().size());
    }

    @Test
    public void testNearBankruptcyAt499() {
        economy.deductCapital(501);
        assertTrue(economy.isNearBankruptcy());
    }

    @Test
    public void testNotNearBankruptcyAt501() {
        economy.deductCapital(499);
        assertFalse(economy.isNearBankruptcy());
    }

    @Test
    public void testProcessPositiveTransaction() {
        economy.processTransaction(250);
        assertEquals(1250, economy.getCapital(), 0.01);
    }

    @Test
    public void testCheckBankruptcyFalse() {
        assertFalse(economy.checkBankruptcy());
    }

    @Test
    public void testCheckBankruptcyTrue() {
        economy.deductCapital(1001);
        assertTrue(economy.checkBankruptcy());
    }

    @Test
    public void testNearBankruptcyTrue() {
        economy.deductCapital(700);
        assertTrue(economy.isNearBankruptcy());
    }

    @Test
    public void testNearBankruptcyFalse() {
        assertFalse(economy.isNearBankruptcy());
    }

    @Test
    public void testGoodsListNotEmpty() {
        assertFalse(economy.getGoodsList().isEmpty());
    }
}
