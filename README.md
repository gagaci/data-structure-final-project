# Subway System — Data Structures Final Project

A small subway network with 3 lines and 13 stations. Each feature uses one topic from the course.

## Run

```bash
javac -d out src/*.java
java -cp out Main          # interactive menu
java -cp out Main demo     # runs every feature once
java -cp out Tests         # self-checks
```

## Where each topic is

| Topic | Feature | Code |
|---|---|---|
| Hash table (own hash function, chaining, load factor 0.75, resize) | Find a station by name | `HashTable.java` |
| AVL tree (rotations, insert, delete) | Station list A–Z, search, "did you mean" | `AVLTree.java` |
| BFS | Fewest stops | `SubwayGraph.bfs` |
| DFS | Which stations are cut off when one closes | `SubwayGraph.dfsReachable` |
| Dijkstra + priority queue | Fastest route (minutes) and cheapest route (som) | `SubwayGraph.dijkstra` |

## Example: North Gate → Zoo

- Fewest stops (BFS): 4, via City Hall
- Fastest (Dijkstra on minutes): 15 min, via Library
- Cheapest (Dijkstra on fares: Red 250, Blue 150, Green 400 som): 950 som, via City Hall

## Visuals

`visuals/` holds one chart per feature (PNG). The slides and the study guide use the same images.

To draw them again (Python 3 with matplotlib):

```bash
pip install matplotlib
python3 visuals/make_visuals.py
```
