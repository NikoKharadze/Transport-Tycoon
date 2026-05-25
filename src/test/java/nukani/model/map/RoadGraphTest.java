package nukani.model.map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class RoadGraphTest {

    private RoadGraph graph;

    @BeforeEach
    public void setUp() {
        graph = new RoadGraph();
    }

    @Test
    public void testAddNode() {
        graph.addNode(0, 0);
        assertTrue(graph.hasNode(0, 0));
    }

    @Test
    public void testAddEdgeCreatesConnection() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addEdge(0, 0, 1, 0);
        assertTrue(graph.isConnected(0, 0, 1, 0));
    }

    @Test
    public void testRemoveNodeBreaksConnection() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addEdge(0, 0, 1, 0);
        graph.removeNode(1, 0);
        assertFalse(graph.isConnected(0, 0, 1, 0));
    }

    @Test
    public void testFindPathReturnsSteps() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addNode(2, 0);
        graph.addEdge(0, 0, 1, 0);
        graph.addEdge(1, 0, 2, 0);

        List<int[]> path = graph.findPath(0, 0, 2, 0);
        assertFalse(path.isEmpty());
    }

    @Test
    public void testNoPathWhenDisconnected() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addNode(2, 0);

        List<int[]> path = graph.findPath(0, 0, 2, 0);
        assertTrue(path.isEmpty());
    }

    @Test
    public void testBidirectionalEdge() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addEdge(0, 0, 1, 0);
        assertTrue(graph.isConnected(0, 0, 1, 0));
        assertTrue(graph.isConnected(1, 0, 0, 0));
    }

    @Test
    public void testMultipleNodes() {
        for (int i2 = 0; i2 < 5; i2++) graph.addNode(i2, 0);
        for (int j2 = 0; j2 < 5; j2++) assertTrue(graph.hasNode(j2, 0));
    }

    @Test
    public void testPathLength() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addNode(2, 0);
        graph.addEdge(0, 0, 1, 0);
        graph.addEdge(1, 0, 2, 0);
        List<int[]> pathResult = graph.findPath(0, 0, 2, 0);
        assertEquals(3, pathResult.size());
    }

    @Test
    public void testRemoveNonExistentNode() {
        assertDoesNotThrow(() -> graph.removeNode(99, 99));
    }

    @Test
    public void testAddAndHasNode() {
        graph.addNode(7, 7);
        assertTrue(graph.hasNode(7, 7));
    }

    @Test
    public void testHasNodeFalse() {
        assertFalse(graph.hasNode(99, 99));
    }

    @Test
    public void testAddEdge() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addEdge(0, 0, 1, 0);
        assertTrue(graph.isConnected(0, 0, 1, 0));
    }

    @Test
    public void testBidirectional() {
        graph.addNode(2, 2);
        graph.addNode(3, 2);
        graph.addEdge(2, 2, 3, 2);
        assertTrue(graph.isConnected(2, 2, 3, 2));
        assertTrue(graph.isConnected(3, 2, 2, 2));
    }

    @Test
    public void testRemoveNode() {
        graph.addNode(4, 4);
        graph.removeNode(4, 4);
        assertFalse(graph.hasNode(4, 4));
    }

    @Test
    public void testFindPathNotEmpty() {
        graph.addNode(0, 0);
        graph.addNode(1, 0);
        graph.addNode(2, 0);
        graph.addEdge(0, 0, 1, 0);
        graph.addEdge(1, 0, 2, 0);
        assertFalse(graph.findPath(0, 0, 2, 0).isEmpty());
    }

    @Test
    public void testFindPathEmpty() {
        graph.addNode(0, 0);
        graph.addNode(5, 5);
        assertTrue(graph.findPath(0, 0, 5, 5).isEmpty());
    }

    @Test
    public void testFindPathLength() {
        graph.addNode(0, 1);
        graph.addNode(1, 1);
        graph.addNode(2, 1);
        graph.addEdge(0, 1, 1, 1);
        graph.addEdge(1, 1, 2, 1);
        List<int[]> pathResultTmp = graph.findPath(0, 1, 2, 1);
        assertEquals(3, pathResultTmp.size());
    }
}
