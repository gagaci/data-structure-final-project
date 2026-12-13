import heapq
from collections import deque
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch

OUT = Path(__file__).parent
INK, MUTED, FAINT, BG = "#16191D", "#6B7280", "#D9DDE2", "#FFFFFF"
LINE = {"Red": "#E2312D", "Blue": "#1D6FD6", "Green": "#13924A"}
GOLD, TEAL = "#E8A317", "#0E7C86"

plt.rcParams.update({"font.family": "DejaVu Sans", "font.size": 13, "axes.edgecolor": FAINT,
                     "axes.labelcolor": INK, "xtick.color": MUTED, "ytick.color": MUTED})

STATIONS = [
    ("Airport", 80, 240, 0, 30, "center"), ("Central Park", 200, 240, 0, 30, "center"),
    ("Old Town", 320, 240, 12, 30, "left"), ("City Hall", 420, 240, 14, -24, "left"),
    ("University", 540, 240, 0, 30, "center"), ("Riverside", 680, 240, 0, 30, "center"),
    ("North Gate", 420, 50, 22, 5, "left"), ("Market", 420, 140, -22, -16, "right"),
    ("Stadium", 420, 340, 22, 5, "left"), ("South Harbor", 420, 430, 22, 5, "left"),
    ("Hilltop", 580, 140, 0, -24, "center"), ("Library", 370, 190, -22, 5, "right"),
    ("Zoo", 220, 340, -22, 5, "right"),
]
EDGES = [
    (0, 1, 6, "Red"), (1, 2, 3, "Red"), (2, 3, 2, "Red"), (3, 4, 4, "Red"), (4, 5, 5, "Red"),
    (6, 7, 4, "Blue"), (7, 3, 3, "Blue"), (3, 8, 5, "Blue"), (8, 9, 6, "Blue"),
    (10, 7, 5, "Green"), (7, 11, 2, "Green"), (11, 2, 2, "Green"), (2, 12, 7, "Green"),
]
INTERCHANGE = {2, 3, 7}
N = len(STATIONS)
ID = {s[0]: i for i, s in enumerate(STATIONS)}
ADJ = [[] for _ in range(N)]
for i, (a, b, w, l) in enumerate(EDGES):
    ADJ[a].append((b, w, i))
    ADJ[b].append((a, w, i))


def edge_between(a, b):
    return next(i for v, _, i in ADJ[a] if v == b)


def path_edges(path):
    return {edge_between(path[k - 1], path[k]) for k in range(1, len(path))}


def new_map(w=11, h=7):
    fig, ax = plt.subplots(figsize=(w, h))
    ax.set_xlim(20, 760)
    ax.set_ylim(505, 20)
    ax.axis("off")
    return fig, ax


def draw_map(ax, on=None, node_fill=None, node_text=None, closed=None, weights=True,
             edge_text=None, dim_nodes=(), node_size=560, text_size=10.5):
    on = set(range(len(EDGES))) if on is None else on
    full = len(on) == len(EDGES)
    for i, (a, b, w, l) in enumerate(EDGES):
        (_, x1, y1, *_), (_, x2, y2, *_) = STATIONS[a], STATIONS[b]
        lit = i in on
        ax.plot([x1, x2], [y1, y2], color=LINE[l], lw=14 if lit and not full else 9,
                alpha=1 if lit else 0.15, solid_capstyle="round", zorder=1)
        label = edge_text(i) if edge_text else (str(w) if weights else "")
        if label:
            ax.text((x1 + x2) / 2, (y1 + y2) / 2, label, ha="center", va="center", fontsize=10.5,
                    color=INK, alpha=1 if lit else 0.35, zorder=3,
                    bbox=dict(boxstyle="round,pad=0.25", fc=BG, ec=LINE[l], lw=1.5,
                              alpha=1 if lit else 0.35))
    for i, (name, x, y, dx, dy, ha) in enumerate(STATIONS):
        faded = i in dim_nodes
        fill = (node_fill or {}).get(i, BG)
        if i == closed:
            fill = LINE["Red"]
        size = node_size * (1.35 if i in INTERCHANGE else 1)
        ax.scatter([x], [y], s=size, color=fill, edgecolors=INK, linewidths=2.5, zorder=4,
                   alpha=0.35 if faded else 1)
        text = (node_text or {}).get(i)
        if i == closed:
            text = "✕"
        if text is not None:
            dark = is_dark(fill)
            ax.text(x, y, text, ha="center", va="center", fontsize=text_size, fontweight="bold",
                    color="white" if dark else INK, zorder=5)
        grow = (node_size / 560) ** 0.5
        ax.text(x + dx * grow, y + dy * grow, name, ha=ha, va="center", fontsize=12, fontweight="bold",
                color=MUTED if faded else INK, zorder=5)


def is_dark(hex_color):
    r, g, b = (int(hex_color[k:k + 2], 16) for k in (1, 3, 5))
    return 0.299 * r + 0.587 * g + 0.114 * b < 150


def save(fig, name):
    fig.savefig(OUT / f"{name}.png", dpi=200, bbox_inches="tight", facecolor=BG)
    plt.close(fig)
    print("wrote", name)


def network():
    fig, ax = new_map()
    draw_map(ax, node_size=260)
    for k, (line, c) in enumerate(LINE.items()):
        ax.plot([600, 640], [330 + k * 32] * 2, color=c, lw=9, solid_capstyle="round")
        ax.text(652, 330 + k * 32, f"{line} line", va="center", fontsize=12)
    ax.text(600, 430, "badge = minutes", fontsize=11, color=MUTED)
    save(fig, "01_network")


def java_hash(key, capacity):
    return sum(ord(ch) for ch in key) % capacity


def hash_table():
    keys = [s[0].lower() for s in STATIONS]
    cap = 32
    buckets = {}
    for k in keys:
        buckets.setdefault(java_hash(k, cap), []).append(k)

    fig, (ax, ax2) = plt.subplots(2, 1, figsize=(13, 8.2), gridspec_kw={"height_ratios": [2.3, 1]})
    ax.set_xlim(-0.7, 16)
    ax.set_ylim(7.6, -0.8)
    ax.axis("off")
    for b in range(cap):
        row, col = divmod(b, 16)
        y0 = row * 3.9
        chain = buckets.get(b, [])
        collide = len(chain) > 1
        ax.add_patch(FancyBboxPatch((col - 0.42, y0 - 0.32), 0.84, 0.64, boxstyle="round,pad=0.02",
                                    fc=GOLD if collide else (FAINT if chain else BG), ec=INK, lw=1.2))
        ax.text(col, y0, str(b), ha="center", va="center", fontsize=10, color=INK)
        for depth, key in enumerate(chain):
            yk = y0 + 0.95 + depth * 0.9
            ax.annotate("", (col, yk - 0.28), (col, yk - 0.62 if depth == 0 else yk - 0.62),
                        arrowprops=dict(arrowstyle="-|>", color=MUTED, lw=1))
            ax.text(col, yk, key.replace(" ", "\n"), ha="center", va="center", fontsize=8.6,
                    bbox=dict(boxstyle="round,pad=0.25", fc="#EEF2FF", ec=LINE["Blue"], lw=1))
    ax.text(-0.6, -0.65, "bucket = (sum of letter codes) mod 32      gold = collision, solved by a chain",
            fontsize=12, color=MUTED)

    sizes = list(range(1, len(keys) + 1))
    caps, c = [], 8
    for s in sizes:
        if s / c > 0.75:
            c *= 2
        caps.append(c)
    ax2.step(sizes, [s / c for s, c in zip(sizes, caps)], where="post", color=LINE["Blue"], lw=2.5)
    ax2.axhline(0.75, color=LINE["Red"], ls="--", lw=1.5)
    ax2.text(13.2, 0.77, "max 0.75", color=LINE["Red"], fontsize=11, ha="right", va="bottom")
    for s, c0, c1 in [(7, 8, 16), (13, 16, 32)]:
        ax2.annotate(f"resize {c0}→{c1}", (s, (s) / c1), (s - 0.3, 0.2), fontsize=11, ha="right",
                     arrowprops=dict(arrowstyle="->", color=MUTED))
    ax2.set_xlabel("stations inserted")
    ax2.set_ylabel("load factor")
    ax2.set_ylim(0, 0.95)
    ax2.set_xticks(sizes)
    for sp in ("top", "right"):
        ax2.spines[sp].set_visible(False)
    fig.tight_layout()
    save(fig, "02_hash_table")


class AVL:
    def __init__(self, key):
        self.key, self.left, self.right, self.h = key, None, None, 1


def h(n):
    return n.h if n else 0


def upd(n):
    n.h = 1 + max(h(n.left), h(n.right))


def rot_r(y):
    x = y.left
    y.left, x.right = x.right, y
    upd(y)
    upd(x)
    return x


def rot_l(x):
    y = x.right
    x.right, y.left = y.left, x
    upd(x)
    upd(y)
    return y


def avl_insert(n, key):
    if not n:
        return AVL(key)
    if key.lower() < n.key.lower():
        n.left = avl_insert(n.left, key)
    elif key.lower() > n.key.lower():
        n.right = avl_insert(n.right, key)
    else:
        return n
    upd(n)
    b = h(n.left) - h(n.right)
    if b > 1:
        if h(n.left.left) < h(n.left.right):
            n.left = rot_l(n.left)
        return rot_r(n)
    if b < -1:
        if h(n.right.right) < h(n.right.left):
            n.right = rot_r(n.right)
        return rot_l(n)
    return n


def draw_tree(ax, root, label=lambda n: n.key, x_gap=1.0, highlight=()):
    pos, order = {}, []

    def walk(n, d):
        if not n:
            return
        walk(n.left, d + 1)
        pos[id(n)] = (len(order) * x_gap, -d)
        order.append(n)
        walk(n.right, d + 1)

    walk(root, 0)

    def edges(n):
        for c in (n.left, n.right):
            if c:
                ax.plot(*zip(pos[id(n)], pos[id(c)]), color=MUTED, lw=1.6, zorder=1)
                edges(c)

    edges(root)
    for n in order:
        x, y = pos[id(n)]
        ax.text(x, y, label(n), ha="center", va="center", fontsize=10.5, zorder=3,
                bbox=dict(boxstyle="round,pad=0.4", fc=GOLD if n.key in highlight else "#E6F4F1",
                          ec=TEAL, lw=1.5))
    ax.axis("off")
    ax.margins(0.08)


def avl_tree():
    fig = plt.figure(figsize=(14, 7.2))
    grid = fig.add_gridspec(2, 3, height_ratios=[1, 1.6], hspace=0.35)
    steps = [["Airport", "Central Park"], ["Airport", "Central Park", "Old Town"]]
    titles = ["insert A, C: fine", "insert O: right side too tall (balance −2)", "rotate left: balanced"]
    for k in range(3):
        ax = fig.add_subplot(grid[0, k])
        if k < 2:
            root = AVL(steps[k][0])
            node = root
            for name in steps[k][1:]:
                node.right = AVL(name)
                node = node.right
        else:
            root = None
            for name in steps[1]:
                root = avl_insert(root, name)
        draw_tree(ax, root, highlight={"Old Town"} if k == 1 else ())
        ax.set_title(titles[k], fontsize=12, color=INK)
    ax = fig.add_subplot(grid[1, :])
    root = None
    for s in STATIONS:
        root = avl_insert(root, s[0])
    draw_tree(ax, root, x_gap=1.0)
    ax.set_title(f"All 13 stations: height {root.h} (a plain BST from this order would be taller)",
                 fontsize=12, color=INK)
    save(fig, "03_avl_tree")


def bfs_figure():
    s, t = ID["North Gate"], ID["Zoo"]
    dist, prev = [-1] * N, [-1] * N
    dist[s] = 0
    q = deque([s])
    while q:
        u = q.popleft()
        for v, _, _ in ADJ[u]:
            if dist[v] < 0:
                dist[v], prev[v] = dist[u] + 1, u
                q.append(v)
    path, a = [], t
    while a != -1:
        path.insert(0, a)
        a = prev[a]
    shades = ["#0B3C5D", "#1D6FD6", "#5B9BEA", "#A9CCF5", "#DCEBFC", "#F3F8FE"]
    fig, ax = new_map()
    draw_map(ax, on=path_edges(path), node_fill={i: shades[min(d, 5)] for i, d in enumerate(dist)},
             node_text={i: str(d) for i, d in enumerate(dist)}, weights=False)
    ax.text(30, 490, "number in circle = stops from North Gate (BFS ring)", fontsize=12, color=MUTED)
    save(fig, "04_bfs")


def dfs_figure():
    start, closed = ID["Market"], ID["Old Town"]
    seen, order = [False] * N, []

    def go(u):
        seen[u] = True
        order.append(u)
        for v, _, _ in ADJ[u]:
            if v != closed and not seen[v]:
                go(v)

    go(start)
    on = {i for i, (a, b, *_) in enumerate(EDGES) if seen[a] and seen[b]}
    fig, ax = new_map()
    draw_map(ax, on=on, node_fill={u: TEAL for u in order},
             node_text={u: str(k + 1) for k, u in enumerate(order)}, closed=closed, weights=False,
             dim_nodes={i for i in range(N) if not seen[i] and i != closed})
    ax.text(30, 490, "teal = reached (number = DFS visit order)   faded = cut off   red = closed",
            fontsize=12, color=MUTED)
    save(fig, "05_dfs")


def dijkstra(s, adj_fn=None):
    dist, prev = [float("inf")] * N, [-1] * N
    dist[s] = 0
    pq = [(0, s)]
    while pq:
        d, u = heapq.heappop(pq)
        if d > dist[u]:
            continue
        for v, w, _ in ADJ[u]:
            if d + w < dist[v]:
                dist[v], prev[v] = d + w, u
                heapq.heappush(pq, (dist[v], v))
    return dist, prev


def walk(prev, t):
    path = []
    while t != -1:
        path.insert(0, t)
        t = prev[t]
    return path


def dijkstra_figure():
    s, t = ID["North Gate"], ID["Zoo"]
    dist, prev = dijkstra(s)
    path = walk(prev, t)
    fig, ax = new_map()
    draw_map(ax, on=path_edges(path), node_fill={i: GOLD for i in path},
             node_text={i: str(int(d)) for i, d in enumerate(dist)})
    ax.text(30, 490, "number in circle = shortest minutes from North Gate   gold = route (15 min)",
            fontsize=12, color=MUTED)
    save(fig, "06_dijkstra")


FARE = {"Red": 250, "Blue": 150, "Green": 400}


def cheapest_figure():
    s, t = ID["North Gate"], ID["Zoo"]
    cost, prev = [float("inf")] * N, [-1] * N
    cost[s] = 0
    pq = [(0, s)]
    while pq:
        c, u = heapq.heappop(pq)
        if c > cost[u]:
            continue
        for v, _, i in ADJ[u]:
            nc = c + FARE[EDGES[i][3]]
            if nc < cost[v]:
                cost[v], prev[v] = nc, u
                heapq.heappush(pq, (nc, v))
    path = walk(prev, t)
    fig, ax = new_map()
    draw_map(ax, on=path_edges(path), node_fill={i: GOLD for i in path},
             node_text={i: str(int(c)) for i, c in enumerate(cost)},
             edge_text=lambda i: str(FARE[EDGES[i][3]]), node_size=900, text_size=8.8)
    ax.text(30, 470, "badge = fare in som (Red 250, Blue 150, Green 400)", fontsize=12, color=MUTED)
    ax.text(30, 495, "circle = cheapest fare from North Gate   gold = route (950 som)", fontsize=12, color=MUTED)
    save(fig, "07_cheapest")


if __name__ == "__main__":
    for make in (network, hash_table, avl_tree, bfs_figure, dfs_figure, dijkstra_figure, cheapest_figure):
        make()
