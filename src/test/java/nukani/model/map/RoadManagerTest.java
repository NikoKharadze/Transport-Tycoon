package nukani.model.map;

import nukani.model.economy.EconomyManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class RoadManagerTest {

    private Map map;
    private RoadGraph graph;
    private RoadManager roadManager;
    private EconomyManager economy;

    @BeforeEach
    public void setUp() {
        map = new Map(10, 10);

        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                map.getTile(x, y).setElevation(0);
            }
        }

        graph = new RoadGraph();
        roadManager = new RoadManager(map, graph);
        economy = new EconomyManager(5000);

        map.getTile(5, 4).setType(Tile.CITY);
        graph.addNode(5, 4);
    }

    @Test
    public void testCanPlaceRoadOnEmptyTile() {
        assertTrue(roadManager.canPlaceRoad(5, 5));
    }

    @Test
    public void testCannotPlaceRoadOnCity() {
        map.getTile(3, 3).setType(Tile.CITY);
        assertFalse(roadManager.canPlaceRoad(3, 3));
    }

    @Test
    public void testPlaceRoadDeductsCapital() {
        roadManager.placeRoad(5, 5, economy);
        assertEquals(4950, economy.getCapital(), 0.01);
    }

    @Test
    public void testPlaceRoadChangesToType() {
        roadManager.placeRoad(5, 5, economy);
        assertEquals(Tile.ROAD, map.getTile(5, 5).getType());
    }

    @Test
    public void testRemoveRoadRestoresEmpty() {
        roadManager.placeRoad(5, 5, economy);
        roadManager.removeRoad(5, 5);
        assertEquals(Tile.EMPTY, map.getTile(5, 5).getType());
    }

    @Test
    public void testCannotPlaceRoadWithoutCapital() {
        EconomyManager poorEco = new EconomyManager(49);
        assertFalse(roadManager.placeRoad(5, 5, poorEco));
    }

    @Test
    public void testCannotPlaceRoadOnRoad() {
        roadManager.placeRoad(5, 5, economy);
        assertFalse(roadManager.canPlaceRoad(5, 5));
    }

    @Test
    public void testCannotPlaceRoadOnFacility() {
        map.getTile(3, 3).setType(Tile.FACILITY);
        assertFalse(roadManager.canPlaceRoad(3, 3));
    }

    @Test
    public void testPlaceRoadReturnsTrueOnSuccess() {
        assertTrue(roadManager.placeRoad(5, 5, economy));
    }

    @Test
    public void testCapitalDeductedOnPlace() {
        double beforeCapTmp = economy.getCapital();
        roadManager.placeRoad(5, 5, economy);
        assertTrue(economy.getCapital() < beforeCapTmp);
    }

    @Test
    public void testCannotAffordRoad() {
        EconomyManager brokeEco = new EconomyManager(49);
        assertFalse(roadManager.placeRoad(5, 5, brokeEco));
    }
}
