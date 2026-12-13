import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class SubwayGraph {
    public record Edge(int to, int weight, String line) {}

    public record Route(List<Integer> stations, int total) {}

    private record Stop(int station, int cost) {}

    private final List<String> names = new ArrayList<>();
    private final List<List<Edge>> tracks = new ArrayList<>();
    private final HashTable ids = new HashTable();
    private final AVLTree sortedNames = new AVLTree();

    public int addStation(String name) {
        name = name.trim();
        String key = name.toLowerCase();
        if (ids.contains(key)) {
            return ids.get(key);
        }
        ids.put(key, names.size());
        names.add(name);
        tracks.add(new ArrayList<>());
        sortedNames.insert(name);
        return names.size() - 1;
    }

    public void connect(String a, String b, int weight, String line) {
        int x = addStation(a);
        int y = addStation(b);
        tracks.get(x).add(new Edge(y, weight, line));
        tracks.get(y).add(new Edge(x, weight, line));
    }

    public boolean hasStation(String name) {
        return ids.contains(name.trim().toLowerCase());
    }

    public int id(String name) {
        int id = ids.get(name.trim().toLowerCase());
        if (id == -1) {
            throw new IllegalArgumentException("Unknown station: " + name);
        }
        return id;
    }

    public String name(int id) {
        return names.get(id);
    }

    public int size() {
        return names.size();
    }

    public List<Edge> edgesFrom(int station) {
        return tracks.get(station);
    }

    public AVLTree sortedNames() {
        return sortedNames;
    }

    public HashTable ids() {
        return ids;
    }

    public List<Integer> bfs(int start, int target) {
        int[] cameFrom = new int[size()];
        Arrays.fill(cameFrom, -1);
        boolean[] seen = new boolean[size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        seen[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int station = queue.poll();
            if (station == target) {
                break;
            }
            for (Edge e : tracks.get(station)) {
                if (!seen[e.to()]) {
                    seen[e.to()] = true;
                    cameFrom[e.to()] = station;
                    queue.add(e.to());
                }
            }
        }
        return seen[target] ? path(cameFrom, start, target) : List.of();
    }

    public boolean[] dfsReachable(int start, int closed) {
        boolean[] visited = new boolean[size()];
        if (start != closed) {
            dfs(start, closed, visited);
        }
        return visited;
    }

    private void dfs(int station, int closed, boolean[] visited) {
        visited[station] = true;
        for (Edge e : tracks.get(station)) {
            if (e.to() != closed && !visited[e.to()]) {
                dfs(e.to(), closed, visited);
            }
        }
    }

    public Route dijkstra(int start, int target) {
        int[] best = new int[size()];
        int[] cameFrom = new int[size()];
        Arrays.fill(best, Integer.MAX_VALUE);
        Arrays.fill(cameFrom, -1);
        PriorityQueue<Stop> queue = new PriorityQueue<>(Comparator.comparingInt(Stop::cost));
        best[start] = 0;
        queue.add(new Stop(start, 0));
        while (!queue.isEmpty()) {
            Stop stop = queue.poll();
            int station = stop.station();
            if (stop.cost() > best[station]) {
                continue;
            }
            if (station == target) {
                break;
            }
            for (Edge e : tracks.get(station)) {
                int newCost = best[station] + e.weight();
                if (newCost < best[e.to()]) {
                    best[e.to()] = newCost;
                    cameFrom[e.to()] = station;
                    queue.add(new Stop(e.to(), newCost));
                }
            }
        }
        return best[target] == Integer.MAX_VALUE ? null : new Route(path(cameFrom, start, target), best[target]);
    }

    private List<Integer> path(int[] cameFrom, int start, int target) {
        List<Integer> path = new ArrayList<>();
        for (int at = target; at != -1; at = cameFrom[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path.get(0) == start ? path : List.of();
    }

    public String lineBetween(int a, int b) {
        for (Edge e : tracks.get(a)) {
            if (e.to() == b) {
                return e.line();
            }
        }
        return "?";
    }

    public String describe(List<Integer> path) {
        if (path.isEmpty()) {
            return "(no route)";
        }
        StringBuilder text = new StringBuilder(name(path.get(0)));
        for (int i = 1; i < path.size(); i++) {
            text.append(" -").append(lineBetween(path.get(i - 1), path.get(i))).append("-> ").append(name(path.get(i)));
        }
        return text.toString();
    }
}
