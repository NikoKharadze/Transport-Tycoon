package nukani.model.map;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TileTest {

    @Test
    public void testDefaultTypeIsEmpty() {
        Tile tile = new Tile(Tile.EMPTY, 0);
        assertEquals(Tile.EMPTY, tile.getType());
    }

    @Test
    public void testSetType() {
        Tile tile = new Tile(Tile.EMPTY, 0);
        tile.setType(Tile.ROAD);
        assertEquals(Tile.ROAD, tile.getType());
    }

    @Test
    public void testElevationStored() {
        Tile tile = new Tile(Tile.EMPTY, 3);
        assertEquals(3, tile.getElevation());
    }

    @Test
    public void testSpeedPenaltyHighElevation() {
        Tile tile = new Tile(Tile.ROAD, 2);
        assertEquals(0.6f, tile.getSpeedPenalty(), 0.01f);
    }

    @Test
    public void testSpeedPenaltyLowElevation() {
        Tile tile = new Tile(Tile.ROAD, 0);
        assertEquals(1.0f, tile.getSpeedPenalty(), 0.01f);
    }

    @Test
    public void testIsOccupied() {
        Tile tile = new Tile(Tile.EMPTY, 0);
        tile.setOccupied(true);
        assertTrue(tile.isOccupied());
    }

    @Test
    public void testAllTypeConstants() {
        assertNotNull(Tile.EMPTY);
        assertNotNull(Tile.ROAD);
        assertNotNull(Tile.CITY);
        assertNotNull(Tile.FACILITY);
    }

    @Test
    public void testElevation3SpeedPenalty() {
        Tile tile = new Tile(Tile.ROAD, 3);
        assertEquals(0.6f, tile.getSpeedPenalty(), 0.01f);
    }

    @Test
    public void testDefaultElevation() {
        Tile tileTmp = new Tile(Tile.EMPTY, 0);
        assertEquals(0, tileTmp.getElevation());
    }

    @Test
    public void testSetElevation() {
        Tile tileTmp = new Tile(Tile.EMPTY, 0);
        tileTmp.setElevation(2);
        assertEquals(2, tileTmp.getElevation());
    }

    @Test
    public void testOccupiedDefault() {
        Tile tileTmp = new Tile(Tile.EMPTY, 0);
        assertFalse(tileTmp.isOccupied());
    }
}
