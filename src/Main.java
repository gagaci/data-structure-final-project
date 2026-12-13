import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    static final Map<String, Integer> FARE = Map.of("Red", 250, "Blue", 150, "Green", 400);

    public static SubwayGraph buildNetwork() {
        SubwayGraph g = new SubwayGraph();
        g.connect("Airport", "Central Park", 6, "Red");
        g.connect("Central Park", "Old Town", 3, "Red");
        g.connect("Old Town", "City Hall", 2, "Red");
        g.connect("City Hall", "University", 4, "Red");
        g.connect("University", "Riverside", 5, "Red");

        g.connect("North Gate", "Market", 4, "Blue");
        g.connect("Market", "City Hall", 3, "Blue");
        g.connect("City Hall", "Stadium", 5, "Blue");
        g.connect("Stadium", "South Harbor", 6, "Blue");

        g.connect("Hilltop", "Market", 5, "Green");
        g.connect("Market", "Library", 2, "Green");
        g.connect("Library", "Old Town", 2, "Green");
        g.connect("Old Town", "Zoo", 7, "Green");
        return g;
    }

    public static SubwayGraph buildFareGraph(SubwayGraph network) {
        SubwayGraph fares = new SubwayGraph();
        for (int a = 0; a < network.size(); a++) {
            fares.addStation(network.name(a));
        }
        for (int a = 0; a < network.size(); a++) {
            for (SubwayGraph.Edge e : network.edgesFrom(a)) {
                if (a < e.to()) {
                    fares.connect(network.name(a), network.name(e.to()), FARE.get(e.line()), e.line());
                }
            }
        }
        return fares;
    }

    static void main(String[] args) {
        SubwayGraph network = buildNetwork();
        SubwayGraph fares = buildFareGraph(network);
        if (args.length > 0 && args[0].equals("demo")) {
            runDemo(network, fares);
            return;
        }

        Scanner in = new Scanner(System.in);
        while (true) {
            printMenu();
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listStations(network);
                    case "2" -> searchStations(network, ask(in, "Prefix: "));
                    case "3" -> fewestStops(network, askStation(in, network, "From"), askStation(in, network, "To"));
                    case "4" -> fastestRoute(network, askStation(in, network, "From"), askStation(in, network, "To"));
                    case "5" -> cheapestRoute(fares, askStation(in, network, "From"), askStation(in, network, "To"));
                    case "6" -> closeStation(network, askStation(in, network, "Closed station"), askStation(in, network, "Start from"));
                    case "7" -> hashTableStats(network);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void printMenu() {
        System.out.println("""

                ===== Subway System =====
                1. List all stations        (AVL tree)
                2. Search stations by name  (AVL tree)
                3. Fewest stops             (BFS)
                4. Fastest route            (Dijkstra, minutes)
                5. Cheapest route           (Dijkstra, som)
                6. Close a station          (DFS)
                7. Hash table statistics
                0. Exit""");
        System.out.print("Choose: ");
    }

    static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    static int askStation(Scanner in, SubwayGraph g, String label) {
        while (true) {
            String name = ask(in, label + ": ");
            if (g.hasStation(name)) {
                return g.id(name);
            }
            String start = name.substring(0, Math.min(2, name.length()));
            List<String> hints = start.isEmpty() ? List.of() : g.sortedNames().startingWith(start);
            if (hints.isEmpty()) {
                System.out.println("Unknown station.");
            } else {
                System.out.println("Unknown station. Did you mean: " + String.join(", ", hints) + "?");
            }
        }
    }

    static void runDemo(SubwayGraph network, SubwayGraph fares) {
        int from = network.id("North Gate");
        int to = network.id("Zoo");
        listStations(network);
        searchStations(network, "S");
        fewestStops(network, from, to);
        fastestRoute(network, from, to);
        cheapestRoute(fares, from, to);
        closeStation(network, network.id("Old Town"), network.id("Market"));
        hashTableStats(network);
    }

    static void title(String text) {
        System.out.println("\n--- " + text + " ---");
    }

    static void listStations(SubwayGraph g) {
        title("All stations, A to Z (AVL tree)");
        for (String name : g.sortedNames().sortedList()) {
            System.out.println("  " + name);
        }
        System.out.println("  " + g.sortedNames().size() + " stations, tree height " + g.sortedNames().height());
    }

    static void searchStations(SubwayGraph g, String start) {
        title("Stations starting with \"" + start + "\"");
        List<String> found = g.sortedNames().startingWith(start);
        System.out.println(found.isEmpty() ? "  (none)" : "  " + String.join(", ", found));
    }

    static void fewestStops(SubwayGraph g, int from, int to) {
        title("Fewest stops (BFS)");
        List<Integer> path = g.bfs(from, to);
        System.out.println("  " + g.describe(path));
        if (!path.isEmpty()) {
            System.out.println("  Stops: " + (path.size() - 1));
        }
    }

    static void fastestRoute(SubwayGraph g, int from, int to) {
        title("Fastest route (Dijkstra on minutes)");
        printRoute(g, g.dijkstra(from, to), "min");
    }

    static void cheapestRoute(SubwayGraph fares, int from, int to) {
        title("Cheapest route (Dijkstra on fares)");
        System.out.println("  Fare per track: Red 250, Blue 150, Green 400 som");
        printRoute(fares, fares.dijkstra(from, to), "som");
    }

    static void printRoute(SubwayGraph g, SubwayGraph.Route route, String unit) {
        if (route == null) {
            System.out.println("  (no route)");
            return;
        }
        System.out.println("  " + g.describe(route.stations()));
        System.out.println("  Total: " + route.total() + " " + unit);
    }

    static void closeStation(SubwayGraph g, int closed, int start) {
        title("Station closed: " + g.name(closed) + " (DFS from " + g.name(start) + ")");
        boolean[] reached = g.dfsReachable(start, closed);
        StringBuilder cutOff = new StringBuilder();
        for (int i = 0; i < g.size(); i++) {
            if (i != closed && !reached[i]) {
                if (!cutOff.isEmpty()) {
                    cutOff.append(", ");
                }
                cutOff.append(g.name(i));
            }
        }
        System.out.println(cutOff.isEmpty() ? "  Every other station is still reachable." : "  Cut off: " + cutOff);
    }

    static void hashTableStats(SubwayGraph g) {
        title("Station index (hash table, separate chaining)");
        HashTable index = g.ids();
        for (String key : index.keys()) {
            System.out.printf("  %-13s -> bucket %2d%n", key, HashTable.hash(key, index.capacity()));
        }
        System.out.printf("  Size %d, capacity %d, load factor %.2f%n", index.size(), index.capacity(), index.loadFactor());
        System.out.println("  Longest chain: " + index.longestChain());
    }
}
