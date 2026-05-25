package nukani.model.map;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class RoadGraph {

    private HashMap<String, List<String>> adjacency;
    private Map mapReff;

    public RoadGraph() {
        adjacency = new HashMap<>();
    }

    public void setMapReff(Map m) {
        mapReff = m;
    }

    private String key(int x, int y) {
        return x + "," + y;
    }

    public void addNode(int x, int y) {
        String k = key(x, y);
        if (!adjacency.containsKey(k)) {
            adjacency.put(k, new ArrayList<>());
        }
    }

    public void addEdge(int x1, int y1, int x2, int y2) {
        String k1 = key(x1, y1);
        String k2 = key(x2, y2);
        if (adjacency.containsKey(k1) && adjacency.containsKey(k2)) {
            if (!adjacency.get(k1).contains(k2)) {
                adjacency.get(k1).add(k2);
            }
            if (!adjacency.get(k2).contains(k1)) {
                adjacency.get(k2).add(k1);
            }
        }
    }

    public void removeNode(int x, int y) {
        String k = key(x, y);
        if (!adjacency.containsKey(k)) {
            return;
        }
        List<String> neighbors = adjacency.get(k);
        for (String neighbor : neighbors) {
            adjacency.get(neighbor).remove(k);
        }
        adjacency.remove(k);
    }

    public boolean hasNode(int x, int y) {
        return adjacency.containsKey(key(x, y));
    }

    public boolean isConnected(int x1, int y1, int x2, int y2) {
        String start = key(x1, y1);
        String target = key(x2, y2);
        if (!adjacency.containsKey(start) || !adjacency.containsKey(target)) {
            return false;
        }
        List<String> visited = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(target)) {
                return true;
            }
            for (String neighbor : adjacency.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    public List<int[]> findPath(int x1, int y1, int x2, int y2) {
        String start = key(x1, y1);
        String target = key(x2, y2);
        List<int[]> emptyResult = new ArrayList<>();
        if (!adjacency.containsKey(start) || !adjacency.containsKey(target)) {
            return emptyResult;
        }
        HashMap<String, String> cameFrom = new HashMap<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(start);
        cameFrom.put(start, null);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(target)) {
                break;
            }
            for (String neighbor : adjacency.get(current)) {
                if (!cameFrom.containsKey(neighbor)) {
                    String[] nbPartss = neighbor.split(",");
                    int nxx = Integer.parseInt(nbPartss[0]);
                    int nyy = Integer.parseInt(nbPartss[1]);
                    String neighborTypee = mapReff != null ? mapReff.getTile(nxx, nyy).getType() : Tile.ROAD;
                    boolean isStartt = (nxx == x1 && nyy == y1);
                    boolean isEndd = (nxx == x2 && nyy == y2);
                    boolean isRoadd = neighborTypee.equals(Tile.ROAD);
                    boolean isStopTilee = mapReff != null && mapReff.getStopAt(nxx, nyy) != null;
                    if (isRoadd || isStopTilee || isStartt || isEndd) {
                        cameFrom.put(neighbor, current);
                        queue.add(neighbor);
                    }
                }
            }
        }
        if (!cameFrom.containsKey(target)) {
            return emptyResult;
        }
        List<int[]> path = new ArrayList<>();
        String current = target;
        while (current != null) {
            String[] parts = current.split(",");
            path.add(0, new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])});
            current = cameFrom.get(current);
        }
        return path;
    }
}
