import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    private static class Node {
        String name;
        Node left, right;
        int height = 1;

        Node(String name) {
            this.name = name;
        }
    }

    private Node root;
    private int size = 0;

    public void insert(String name) {
        root = insert(root, name);
    }

    private Node insert(Node node, String name) {
        if (node == null) {
            size++;
            return new Node(name);
        }
        int cmp = name.compareToIgnoreCase(node.name);
        if (cmp < 0) {
            node.left = insert(node.left, name);
        } else if (cmp > 0) {
            node.right = insert(node.right, name);
        }
        return balance(node);
    }

    public void delete(String name) {
        root = delete(root, name);
    }

    private Node delete(Node node, String name) {
        if (node == null) {
            return null;
        }
        int cmp = name.compareToIgnoreCase(node.name);
        if (cmp < 0) {
            node.left = delete(node.left, name);
        } else if (cmp > 0) {
            node.right = delete(node.right, name);
        } else if (node.left == null || node.right == null) {
            size--;
            return node.left != null ? node.left : node.right;
        } else {
            Node smallest = node.right;
            while (smallest.left != null) {
                smallest = smallest.left;
            }
            node.name = smallest.name;
            node.right = delete(node.right, smallest.name);
        }
        return balance(node);
    }

    public boolean contains(String name) {
        Node node = root;
        while (node != null) {
            int cmp = name.compareToIgnoreCase(node.name);
            if (cmp == 0) {
                return true;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return false;
    }

    public List<String> sortedList() {
        List<String> names = new ArrayList<>();
        addInOrder(root, names);
        return names;
    }

    private void addInOrder(Node node, List<String> names) {
        if (node == null) {
            return;
        }
        addInOrder(node.left, names);
        names.add(node.name);
        addInOrder(node.right, names);
    }

    public List<String> startingWith(String prefix) {
        List<String> found = new ArrayList<>();
        for (String name : sortedList()) {
            if (name.toLowerCase().startsWith(prefix.toLowerCase())) {
                found.add(name);
            }
        }
        return found;
    }

    public int height() {
        return height(root);
    }

    public int size() {
        return size;
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private Node balance(Node node) {
        updateHeight(node);
        int diff = height(node.left) - height(node.right);
        if (diff > 1) {
            if (height(node.left.left) < height(node.left.right)) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (diff < -1) {
            if (height(node.right.right) < height(node.right.left)) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node top) {
        Node newTop = top.left;
        top.left = newTop.right;
        newTop.right = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }

    private Node rotateLeft(Node top) {
        Node newTop = top.right;
        top.right = newTop.left;
        newTop.left = top;
        updateHeight(top);
        updateHeight(newTop);
        return newTop;
    }
}
