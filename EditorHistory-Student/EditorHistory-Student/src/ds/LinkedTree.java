package ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * General tree on a linked structure (Goodrich 8.3.3).
 *
 * Rules (checked by SelfCheck):
 *  - addChild adds the new position as the LAST child of p;
 *  - remove(p) is allowed only if p has at most one child: that child takes p's place
 *    (same place among p's siblings; if p was the root, the child becomes the root);
 *    otherwise IllegalArgumentException. A removed position is no longer valid.
 *  - Time: root, parent, numChildren, isRoot, size, set, addRoot, addChild, remove: O(1);
 *    children(p): O(number of children); depth(p): O(depth);
 *    height(p): O(size of the subtree); every traversal: O(n) in total.
 *  - NO RECURSION in depth, height and the traversals: a tree may be 100 000 levels deep.
 *
 * You may use DynamicArray and LinkedPositionalList; java.util collections are not allowed.
 */
public class LinkedTree<E> implements Tree<E> {

    // TODO: your own fields, nested classes and private helper methods (no java.util collections).
    private class Node<E> implements Position<E> {
        private E element;
        private Node<E> parent;
        private LinkedPositionalList<Node<E>> children;
        private LinkedTree<E> owner;

        public Node(E element, Node<E> parent, LinkedTree<E> owner) {
            this.element = element;
            this.parent = parent;
            this.children = new LinkedPositionalList<>();
            this.owner = owner;
        }

        @Override
        public E getElement() throws IllegalStateException {
            if (parent == null && children.isEmpty()) {
                throw new IllegalStateException("Position is no longer valid");
            }
            return element;
        }
    }

    private Node<E> root;
    private int size;

    public LinkedTree() {
        this.root = null;
        this.size = 0;
    }
    //------------------------------------------------------------ validation
    private boolean isValid(Position<E> p) {
        if (!(p instanceof Node)) {
            return false;
        }
        Node<E> node = (Node<E>) p;
        return node.owner == this;
    }

    private Node<E> validate(Position<E> p) {
        if (!isValid(p)) {
            throw new IllegalArgumentException("Invalid position");
        }
        return (Node<E>) p;
    }

    // ------------------------------------------------------------ queries

    @Override
    public Position<E> root() {
        return root;
    }

    @Override
    public Position<E> parent(Position<E> p) {
        Node<E> node = validate(p);
        return node.parent;
    }

    @Override
    public Iterable<Position<E>> children(Position<E> p) {
        Node<E> node = validate(p);
        LinkedPositionalList<Position<E>> childrenList = new LinkedPositionalList<>();
        for (Node<E> child : node.children) {
            childrenList.addLast(child);
        }
        return childrenList;
    }

    @Override
    public int numChildren(Position<E> p) {
        Node<E> node = validate(p);
        return node.children.size();
    }

    @Override
    public boolean isInternal(Position<E> p) {
        Node<E> node = validate(p);
        return !node.children.isEmpty();
    }

    @Override
    public boolean isExternal(Position<E> p) {
        Node<E> node = validate(p);
        return node.children.isEmpty();
    }

    @Override
    public boolean isRoot(Position<E> p) {
        Node<E> node = validate(p);
        return node == root;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** True if p is a valid position of this tree (never throws). */
    public boolean contains(Position<E> p) {
        Node<E> node = (Node<E>) p;
        return node.owner == this;
    }

    @Override
    public int depth(Position<E> p) {
       Node<E> node = validate(p);
        int depth = 0;
        while (node != root) {
            node = node.parent;
            depth++;
        }
        return depth;
    }

    @Override
    public int height(Position<E> p) {
        int height = 0;
        for (Position<E> child : children(p)) {
            height = Math.max(height, 1 + height(child));       
        }
        return height;
    }

    // ------------------------------------------------------------ updates

    /** Adds the root of an empty tree. @throws IllegalStateException if it has a root */
    public Position<E> addRoot(E e) {
        if (root != null) {
            throw new IllegalStateException("Tree already has a root");
        }
        root = new Node<>(e, null, this);
        size = 1;
        return root;
    }

    /** Adds e as the last child of p and returns its position. */
    public Position<E> addChild(Position<E> p, E e) {
        Node<E> parentNode = validate(p);
        Node<E> newNode = new Node<>(e, parentNode, this);
        parentNode.children.addLast(newNode);
        size++;
        return newNode;
    }

    /** Replaces the element at p and returns the old element. */
    public E set(Position<E> p, E e) {
        Node<E> node = validate(p);
        E oldElement = node.element;
        node.element = e;
        return oldElement;
    }

    /**
     * Removes p, which must have at most one child; that child takes p's place.
     * @throws IllegalArgumentException if p has two or more children
     */
    public E remove(Position<E> p){
        Node<E> node = validate(p);
        if (node.children.size() > 1) {
            throw new IllegalArgumentException("Cannot remove a node with more than one child");
        }
        Node<E> child = null;
        if (!node.children.isEmpty()) {
            child = node.children.first().getElement();
        }
        if (node == root) {
            root = child;
            if (child != null) {
                child.parent = null;
            }
        } else {
            Node<E> parentNode = node.parent;
            if (child != null) {
                child.parent = parentNode;
                parentNode.children.addLast(child);
            }
            parentNode.children.remove((Position) node);
        }
        size--;
        return node.element;
    }


    // -------------------------------------------------------- traversals (no recursion)

    @Override
    public Iterator<E> iterator(){



    }
    

    @Override
    public Iterable<Position<E>> positions() {
     

    }

    @Override
    public Iterable<Position<E>> postorder() {}

    @Override
    public Iterable<Position<E>> breadthFirst() {
        
    }
}
