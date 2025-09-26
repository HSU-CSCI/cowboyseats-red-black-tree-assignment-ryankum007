package edu.hsutx;

/**
 * @author Todd Dole
 * @version 1.0
 * Starting Code for the CSCI-3323 Red-Black Tree assignment
 * Students must complete the TODOs and get the tests to pass
 */

/**
 * A Red-Black Tree that takes int key and String value for each node.
 * Follows the properties of a Red-Black Tree:
 * 1. Every node is either red or black.
 * 2. The root is always black.
 * 3. Every leaf (NIL node) is black.
 * 4. If a node is red, then both its children are black.
 * 5. For each node, all simple paths from the node to descendant leaves have the same number of black nodes.
 */
public class RedBlackTree<E> {
    Node root;
    int size;

    protected class Node {
        public String key;
        public E value;
        public Node left;
        public Node right;
        public Node parent;
        public boolean color; // true = red, false = black

        public Node(String key, E value, Node parent, boolean color) {
            this.key = key;
            this.value = value;
            this.parent = parent;
            this.left = null;
            this.right = null;
            this.color = color;
        }

        // TODO - add comments as appropriate including a javadoc for each method
        public int getDepth() {
            // TODO - calculate the depth of the node and return an int value.
            // Hint: follow parent pointers up to the root and count steps
            int d = 0;
            Node n = this;
            while (n != null) {
                d++;
                n = n.parent;
            }
            return d;
        }

        public int getBlackDepth() {
            // TODO - calculate the depth of the node counting only black nodes and return an int value
            int d = 0;
            Node n = this;
            while (n != null) {
                if (isBlack(n)) d++;
                n = n.parent;
            }
            return d;
        }
    }

    public RedBlackTree() {
        root = null; // Start with an empty tree.  This is the one time we can have a null ptr instead of a null key node
        size = 0;
    }

    public void insert(String key, E value) {
        // TODO - Insert a new node into the tree with key and value
        // You must handle rebalancing the tree after inserting
        // 1. Insert the node as you would in a regular BST.
        // 2. Recolor and rotate to restore Red-Black Tree properties.
        // Make sure to add 1 to size if node is successfully added
        if (key == null) return;
        if (root == null) {
            root = new Node(key, value, null, false); // root is black
            size = 1;
            return;
        }

        Node parent = null;
        Node curr = root;
        int cmp = 0;
        while (curr != null) {
            parent = curr;
            cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                // Duplicate key: do not insert or overwrite
                return;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }

        Node node = new Node(key, value, parent, true); // new nodes are red
        if (cmp < 0) parent.left = node; else parent.right = node;
        fixInsertion(node);
        root.color = false; // ensure root black
        size++;
    }

    public void delete(String key) {
        // TODO - Implement deletion for a Red-Black Tree
        // Will need to handle three cases similar to the Binary Search Tree
        // 1. Node to be deleted has no children
        // 2. Node to be deleted has one child
        // 3. Node to be deleted has two children
        // Additionally, you must handle rebalancing after deletion to restore Red-Black Tree properties
        // make sure to subtract one from size if node is successfully added
        Node z = find(key);
        if (z == null) return;

        Node y = z;
        boolean yOGcolor = y.color;
        Node x;
        Node xParent; // track parent for null x

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = treeMinimum(z.right);
            yOGcolor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                if (x != null) x.parent = y;
            } else {
                transplant(y, y.right);
                if (y.right != null) y.right.parent = y.parent; // already set by transplant
                y.right = z.right;
                if (y.right != null) y.right.parent = y;
                xParent = y.parent; // after transplant, y's parent updated
            }
            transplant(z, y);
            y.left = z.left;
            if (y.left != null) y.left.parent = y;
            y.color = z.color;
            // y becomes the node in place of z
        }

        size--;

        if (!yOGcolor) {
            // pass x; if x is null, use xParent inside fix
            fixDeletion(x, xParent);
        }
        if (root != null) root.color = false;
    }

    private void fixInsertion(Node node) {
        // TODO - Implement the fix-up procedure after insertion
        // Ensure that Red-Black Tree properties are maintained (recoloring and rotations).
        // Hint: You will need to deal with red-red parent-child conflicts
        Node z = node;
        while (z != root && isRed(z.parent)) {
            Node p = z.parent;
            Node g = p.parent;
            if (g != null && p == g.left) {
                Node u = g.right; // uncle
                if (isRed(u)) {
                    p.color = false;
                    u.color = false;
                    g.color = true;
                    z = g;
                } else {
                    if (z == p.right) {
                        z = p;
                        rotateLeft(z);
                        p = z.parent; // after rotation, update p and g
                        g = (p != null) ? p.parent : null;
                    }
                    if (g != null) {
                        p.color = false;
                        g.color = true;
                        rotateRight(g);
                    }
                }
            } else if (g != null) { // p is right child of g
                Node u = g.left;
                if (isRed(u)) {
                    p.color = false;
                    u.color = false;
                    g.color = true;
                    z = g;
                } else {
                    if (z == p.left) {
                        z = p;
                        rotateRight(z);
                        p = z.parent;
                        g = (p != null) ? p.parent : null;
                    }
                    if (g != null) {
                        p.color = false;
                        g.color = true;
                        rotateLeft(g);
                    }
                }
            } else {
                break;
            }
        }
        if (root != null) root.color = false;
    }

    private void fixDeletion(Node node) {
        // Keep for compatibility; call the two-arg version with computed parent
        Node parent = (node != null) ? node.parent : null;
        fixDeletion(node, parent);
    }

    private void fixDeletion(Node node, Node parentHint) {
        // TODO - Implement the fix-up procedure after deletion
        // Ensure that Red-Black Tree properties are maintained (recoloring and rotations).
        Node x = node;
        Node parent = (x != null) ? x.parent : parentHint;
        while (x != root && isBlack(x)) {
            if (parent == null) break;
            if (x == parent.left) {
                Node w = parent.right; // sibling
                if (isRed(w)) {
                    w.color = false;
                    parent.color = true;
                    rotateLeft(parent);
                    w = parent.right;
                }
                boolean wLeftBlack = (w == null) || isBlack(w.left);
                boolean wRightBlack = (w == null) || isBlack(w.right);
                if (wLeftBlack && wRightBlack) {
                    if (w != null) w.color = true;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (w != null && isBlack(w.right)) {
                        if (w.left != null) w.left.color = false;
                        if (w != null) {
                            w.color = true;
                            rotateRight(w);
                            w = parent.right;
                        }
                    }
                    if (w != null) w.color = parent.color;
                    parent.color = false;
                    if (w != null && w.right != null) w.right.color = false;
                    rotateLeft(parent);
                    x = root;
                    parent = null;
                }
            } else {
                Node w = parent.left;
                if (isRed(w)) {
                    w.color = false;
                    parent.color = true;
                    rotateRight(parent);
                    w = parent.left;
                }
                boolean wLeftBlack = (w == null) || isBlack(w.left);
                boolean wRightBlack = (w == null) || isBlack(w.right);
                if (wLeftBlack && wRightBlack) {
                    if (w != null) w.color = true;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (w != null && isBlack(w.left)) {
                        if (w.right != null) w.right.color = false;
                        if (w != null) {
                            w.color = true;
                            rotateLeft(w);
                            w = parent.left;
                        }
                    }
                    if (w != null) w.color = parent.color;
                    parent.color = false;
                    if (w != null && w.left != null) w.left.color = false;
                    rotateRight(parent);
                    x = root;
                    parent = null;
                }
            }
        }
        if (x != null) x.color = false;
    }

    private void rotateLeft(Node node) {
        // TODO - Implement left rotation
        // Left rotation is used to restore balance after insertion or deletion
        if (node == null) return;
        Node y = node.right;
        if (y == null) return;
        node.right = y.left;
        if (y.left != null) y.left.parent = node;
        y.parent = node.parent;
        if (node.parent == null) {
            root = y;
        } else if (node == node.parent.left) {
            node.parent.left = y;
        } else {
            node.parent.right = y;
        }
        y.left = node;
        node.parent = y;
    }

    private void rotateRight(Node node) {
        // TODO - Implement right rotation
        // Right rotation is used to restore balance after insertion or deletion
        if (node == null) return;
        Node y = node.left;
        if (y == null) return;
        node.left = y.right;
        if (y.right != null) y.right.parent = node;
        y.parent = node.parent;
        if (node.parent == null) {
            root = y;
        } else if (node == node.parent.right) {
            node.parent.right = y;
        } else {
            node.parent.left = y;
        }
        y.right = node;
        node.parent = y;
    }

    Node find(String key) {
        // TODO - Search for the node with the given key
        // If the key exists in the tree, return the Node where it is located
        // Otherwise, return null
        Node curr = root;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) return curr;
            if (cmp < 0) curr = curr.left; else curr = curr.right;
        }
        return null;
    }

    public E getValue(String key) {
        // TODO - Use find() to locate the node with the given key and return its value
        // If the key does not exist, return null
        Node n = find(key);
        return (n == null) ? null : n.value;
    }

    public boolean isEmpty() {
        return root == null;
    }

    // returns the depth of the node with key, or 0 if it doesn't exist
    public int getDepth(String key) {
        Node node = find(key);
        if (node != null) return node.getDepth();
        return 0;
    }

    // Helper methods to check the color of a node
    private boolean isRed(Node node) {
        return node != null && node.color == true; // Red is true
    }

    private boolean isBlack(Node node) {
        return node == null || node.color == false; // Black is false, and null nodes are black
    }
    public int getSize() {
        return size;
    }

    // Do not alter this method
    public boolean validateRedBlackTree() {
        // Rule 2: Root must be black
        if (root == null) {
            return true; // An empty tree is trivially a valid Red-Black Tree
        }
        if (isRed(root)) {
            return false; // Root must be black
        }

        // Start recursive check from the root
        return validateNode(root, 0, -1);
    }

    // Do not alter this method
    // Helper method to check if the current node maintains Red-Black properties
    private boolean validateNode(Node node, int blackCount, int expectedBlackCount) {
        // Rule 3: Null nodes (leaves) are black
        if (node == null) {
            if (expectedBlackCount == -1) {
                expectedBlackCount = blackCount; // Set the black count for the first path
            }
            return blackCount == expectedBlackCount; // Ensure every path has the same black count
        }

        // Rule 1: Node is either red or black (implicit since we use a boolean color field)

        // Rule 4: If a node is red, its children must be black
        if (isRed(node)) {
            if (isRed(node.left) || isRed(node.right)) {
                return false; // Red node cannot have red children
            }
        } else {
            blackCount++; // Increment black node count on this path
        }

        // Recurse on left and right subtrees, ensuring they maintain the Red-Black properties
        return validateNode(node.left, blackCount, expectedBlackCount) &&
                validateNode(node.right, blackCount, expectedBlackCount);
    }

    // Helper: replace subtree rooted at u with v
    private void transplant(Node u, Node v) {
        if (u.parent == null) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        if (v != null) v.parent = u.parent;
    }

    // Helper: minimum node of subtree
    private Node treeMinimum(Node n) {
        Node x = n;
        while (x != null && x.left != null) x = x.left;
        return x;
    }
}
