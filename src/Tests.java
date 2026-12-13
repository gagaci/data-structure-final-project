import java.util.List;

public class Tests {
    private static int passed = 0;

    static void check(boolean ok, String name) {
        if (!ok) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
    }

    public static void main(String[] args) {
        testHashTable();
        testAvlTree();
        testGraph();
        System.out.println("All " + passed + " checks passed.");
    }

    static void testHashTable() {
        HashTable table = new HashTable();
        for (int i = 0; i < 1000; i++) {
            table.put("key" + i, i);
        }
        check(table.size() == 1000, "hash size");
        check(table.capacity() > 1000, "hash grows");
        check(table.loadFactor() <= 0.75, "hash load factor");
        boolean allFound = true;
        for (int i = 0; i < 1000; i++) {
            allFound = allFound && table.get("key" + i) == i;
        }
        check(allFound, "hash get after growing");

        table.put("key5", 55);
        check(table.get("key5") == 55 && table.size() == 1000, "hash update");
        check(table.remove("key5") && !table.contains("key5") && table.size() == 999, "hash remove");

        check(HashTable.hash("ab", 16) == HashTable.hash("ba", 16), "ab and ba collide");
        HashTable small = new HashTable();
        small.put("ab", 1);
        small.put("ba", 2);
        check(small.get("ab") == 1 && small.get("ba") == 2, "chaining keeps both");
        check(small.longestChain() == 2, "chain length 2");
    }

    static void testAvlTree() {
        AVLTree tree = new AVLTree();
        List<String> keys = new java.util.ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            keys.add(String.format("s%04d", i));
        }
        for (String key : keys) {
            tree.insert(key);
        }
        check(tree.size() == 1000, "avl size");
        check(tree.height() <= 14, "avl stays balanced on sorted input, height " + tree.height());
        check(tree.sortedList().equals(keys), "avl list is sorted");

        for (int i = 0; i < 1000; i += 2) {
            tree.delete(keys.get(i));
        }
        check(tree.size() == 500, "avl delete size");
        check(!tree.contains("s0000") && tree.contains("s0001"), "avl delete contents");
        check(tree.height() <= 13, "avl balanced after delete");
        check(tree.startingWith("s001").equals(List.of("s0011", "s0013", "s0015", "s0017", "s0019")), "avl prefix");
    }

    static void testGraph() {
        SubwayGraph g = Main.buildNetwork();
        int northGate = g.id("north gate");
        int zoo = g.id("Zoo");

        check(g.id("MARKET") == g.id("market"), "lookup ignores case");
        check(g.sortedNames().startingWith("S").equals(List.of("South Harbor", "Stadium")), "station prefix S");

        List<Integer> fewest = g.bfs(northGate, zoo);
        check(fewest.size() - 1 == 4, "bfs: 4 stops");
        check(g.describe(fewest).equals(
                "North Gate -Blue-> Market -Blue-> City Hall -Red-> Old Town -Green-> Zoo"), "bfs route");

        SubwayGraph.Route fastest = g.dijkstra(northGate, zoo);
        check(fastest.total() == 15, "fastest: 15 min");
        check(g.describe(fastest.stations()).equals(
                "North Gate -Blue-> Market -Green-> Library -Green-> Old Town -Green-> Zoo"), "fastest route via Library");
        check(g.dijkstra(g.id("Hilltop"), g.id("Riverside")).total() == 17, "fastest Hilltop to Riverside");
        check(g.dijkstra(zoo, zoo).total() == 0, "same station costs 0");

        SubwayGraph fares = Main.buildFareGraph(g);
        boolean sameIds = true;
        for (int i = 0; i < g.size(); i++) {
            sameIds = sameIds && fares.name(i).equals(g.name(i));
        }
        check(sameIds, "fare graph uses the same station ids");
        SubwayGraph.Route cheapest = fares.dijkstra(northGate, zoo);
        check(cheapest.total() == 950, "cheapest: 950 som");
        check(fares.describe(cheapest.stations()).equals(
                "North Gate -Blue-> Market -Blue-> City Hall -Red-> Old Town -Green-> Zoo"), "cheapest route via City Hall");

        boolean[] reached = g.dfsReachable(g.id("Market"), g.id("Old Town"));
        int cutOff = 0;
        for (int i = 0; i < g.size(); i++) {
            if (!reached[i] && i != g.id("Old Town")) {
                cutOff++;
            }
        }
        check(cutOff == 3, "dfs: closing Old Town cuts off 3 stations");
        check(!reached[g.id("Zoo")] && reached[g.id("Riverside")], "dfs: Zoo cut off, Riverside reached");
    }
}
