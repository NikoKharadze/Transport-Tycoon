package nukani.model.map;

import nukani.model.economy.EconomyManager;
import nukani.model.simulation.GameStats;
import java.util.ArrayList;
import java.util.List;

public class RoadManager {

    private Map map;
    private RoadGraph graph;
    private GameStats statss;
    public static final int ROAD_COST = 50;

    public RoadManager(Map map, RoadGraph graph) {
        this.map = map;
        this.graph = graph;
        graph.setMapReff(map);
    }

    public RoadGraph getGraph() { return graph; }

    public void setStatss(GameStats s) { statss = s; }

    public boolean canPlaceRoad(int x, int y) {
        if (!map.isInBounds(x, y)) return false;
        if (!map.getTile(x, y).getType().equals(Tile.EMPTY)) return false;

        int[][] neighbors = {{x + 1, y}, {x - 1, y}, {x, y + 1}, {x, y - 1}};
        boolean hasAdjacentConnected = false;
        for (int[] nb : neighbors) {
            int nx = nb[0], ny = nb[1];
            if (!map.isInBounds(nx, ny)) continue;
            String nType = map.getTile(nx, ny).getType();
            if (nType.equals(Tile.ROAD) || nType.equals(Tile.CITY) || nType.equals(Tile.FACILITY)) {
                hasAdjacentConnected = true;
                if (!map.checkSlopeConstraints(x, y, nx, ny)) {
                    return false; 
                }
            }
        }
        
        if (!hasAdjacentConnected) return false;

        int[][][] quadrants = {
            {{x-1, y-1}, {x, y-1}, {x-1, y}}, 
            {{x, y-1}, {x+1, y-1}, {x+1, y}}, 
            {{x-1, y}, {x-1, y+1}, {x, y+1}}, 
            {{x+1, y}, {x, y+1}, {x+1, y+1}}  
        };

        for (int[][] quad : quadrants) {
            boolean completesSquare = true;
            for (int[] pt : quad) {
                int qx = pt[0], qy = pt[1];
                if (!map.isInBounds(qx, qy) || !map.getTile(qx, qy).getType().equals(Tile.ROAD)) {
                    completesSquare = false;
                    break;
                }
            }
            if (completesSquare) {
                return false;
            }
        }

        return true;
    }

    public boolean placeRoad(int x, int y, EconomyManager economy) {
        if (!canPlaceRoad(x, y) || economy.getCapital() < ROAD_COST) return false;

        economy.deductCapital(ROAD_COST);
        map.getTile(x, y).setType(Tile.ROAD);
        graph.addNode(x, y);

        if (statss != null) statss.recordRoadBuilt();

        int[][] neighbors = {{x + 1, y}, {x - 1, y}, {x, y + 1}, {x, y - 1}};
        for (int[] nb : neighbors) {
            int nx = nb[0], ny = nb[1];
            if (!map.isInBounds(nx, ny)) continue;
            String ntype = map.getTile(nx, ny).getType();
            if ((ntype.equals(Tile.ROAD) || ntype.equals(Tile.CITY) || ntype.equals(Tile.FACILITY))
                    && graph.hasNode(nx, ny)) {
                graph.addEdge(x, y, nx, ny);
            }
        }
        return true;
    }

    public boolean canRemoveRoad(int x, int y) {
        if (!map.isInBounds(x, y) || !map.getTile(x, y).getType().equals(Tile.ROAD)) return false;

        List<int[]> neighbors = new ArrayList<>();
        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] d : dirs) {
            int nx = x + d[0], ny = y + d[1];
            if (map.isInBounds(nx, ny)) {
                String type = map.getTile(nx, ny).getType();
                if (type.equals(Tile.ROAD) || type.equals(Tile.CITY) || type.equals(Tile.FACILITY)) {
                    neighbors.add(new int[]{nx, ny});
                }
            }
        }

        if (neighbors.size() <= 1) return true;

        map.getTile(x, y).setType(Tile.EMPTY);
        boolean safe = true;
        
        int[] startNode = neighbors.get(0);
        for (int i = 1; i < neighbors.size(); i++) {
            int[] targetNode = neighbors.get(i);
            if (!canReach(startNode[0], startNode[1], targetNode[0], targetNode[1])) {
                safe = false; 
                break;
            }
        }
        
        map.getTile(x, y).setType(Tile.ROAD);
        return safe;
    }

    private boolean canReach(int startX, int startY, int targetX, int targetY) {
        boolean[][] visited = new boolean[map.width][map.height];
        List<int[]> queue = new ArrayList<>();
        queue.add(new int[]{startX, startY});
        visited[startX][startY] = true;

        int[][] dirs = {{1,0}, {-1,0}, {0,1}, {0,-1}};

        while(!queue.isEmpty()) {
            int[] curr = queue.remove(0);
            if (curr[0] == targetX && curr[1] == targetY) return true;

            for (int[] d : dirs) {
                int nx = curr[0] + d[0], ny = curr[1] + d[1];
                if (map.isInBounds(nx, ny) && !visited[nx][ny]) {
                    String type = map.getTile(nx, ny).getType();
                    if (type.equals(Tile.ROAD) || type.equals(Tile.CITY) || type.equals(Tile.FACILITY)) {
                        visited[nx][ny] = true;
                        queue.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return false;
    }

    public void removeRoad(int x, int y) {
        if (map.isInBounds(x, y)) {
            map.getTile(x, y).setType(Tile.EMPTY);
            graph.removeNode(x, y);
        }
    }
}