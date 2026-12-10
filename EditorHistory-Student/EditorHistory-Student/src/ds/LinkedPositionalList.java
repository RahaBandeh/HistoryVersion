package ds;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Positional list on a doubly linked list with two sentinel nodes (header and trailer).
 * Every node knows the list it belongs to (owner). A removed node has owner == null.
 */
public class LinkedPositionalList<E> implements PositionalList<E> {

    /** One node of the list. The node itself is the Position given to the user. */
    private static class Node<E> implements Position<E> {
        private E element;
        private Node<E> prev;
        private Node<E> next;
        private LinkedPositionalList<E> owner;   // null after the node is removed

        Node(E element, Node<E> prev, Node<E> next, LinkedPositionalList<E> owner) {
            this.element = element;
            this.prev = prev;
            this.next = next;
            this.owner = owner;
        }

        @Override
        public E getElement() {
            if (owner == null) {
                throw new IllegalStateException("this position is no longer valid");
            }
            return element;
        }
    }

    private final Node<E> header;    // sentinel before the first element
    private final Node<E> trailer;   // sentinel after the last element
    private int size;
    private int modCount;            // part E: +1 on every add, remove, split and append

    public LinkedPositionalList() {
        header = new Node<>(null, null, null, this);
        trailer = new Node<>(null, header, null, this);
        header.next = trailer;
        size = 0;
    }

    // ------------------------------------------------------------ helpers

    /**
     * Returns the node of p if p is a valid position of this list.
     * @throws IllegalArgumentException if p was removed, is a sentinel, is null
     *         or belongs to another list
     */
    @SuppressWarnings("unchecked")
    private Node<E> validate(Position<E> p) {
        if (!(p instanceof Node)) {
            throw new IllegalArgumentException("not a position of this list");
        }
        Node<E> node = (Node<E>) p;
        if (node.owner != this || node == header || node == trailer) {
            throw new IllegalArgumentException("position is not in this list");
        }
        return node;
    }

    /** Returns the node as a Position, or null if it is a sentinel. */
    private Position<E> position(Node<E> node) {
        return (node == header || node == trailer) ? null : node;
    }

    /** Creates a node for e between pred and succ and returns it. */
    private Position<E> addBetween(E e, Node<E> pred, Node<E> succ) {
        Node<E> node = new Node<>(e, pred, succ, this);
        pred.next = node;
        succ.prev = node;
        size++;
        modCount++;
        return node;
    }

    // ------------------------------------------------------------ queries

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Position<E> first() {
        return position(header.next);
    }

    @Override
    public Position<E> last() {
        return position(trailer.prev);
    }

    @Override
    public Position<E> before(Position<E> p) {
        return position(validate(p).prev);
    }

    @Override
    public Position<E> after(Position<E> p) {
        return position(validate(p).next);
    }

    @Override
    public boolean contains(Position<E> p) {
        if (!(p instanceof Node)) {
            return false;
        }
        Node<?> node = (Node<?>) p;
        return node.owner == this && node != header && node != trailer;
    }

    // ------------------------------------------------------------ updates

    @Override
    public Position<E> addFirst(E e) {
        return addBetween(e, header, header.next);
    }

    @Override
    public Position<E> addLast(E e) {
        return addBetween(e, trailer.prev, trailer);
    }

    @Override
    public Position<E> addBefore(Position<E> p, E e) {
        Node<E> node = validate(p);
        return addBetween(e, node.prev, node);
    }

    @Override
    public Position<E> addAfter(Position<E> p, E e) {
        Node<E> node = validate(p);
        return addBetween(e, node, node.next);
    }

    @Override
    public E set(Position<E> p, E e) {
        Node<E> node = validate(p);
        E old = node.element;
        node.element = e;
        return old;
    }

    @Override
    public E remove(Position<E> p) {
        Node<E> node = validate(p);
        node.prev.next = node.next;
        node.next.prev = node.prev;
        size--;
        modCount++;
        E old = node.element;
        node.element = null;          // help the garbage collector
        node.prev = null;
        node.next = null;
        node.owner = null;            // from now on the position is invalid
        return old;
    }

    @Override
    public PositionalList<E> splitAfter(Position<E> p) {
        Node<E> cut = (p == null) ? header : validate(p);   // last node that stays here
        LinkedPositionalList<E> rest = new LinkedPositionalList<>();
        if (cut.next == trailer) {
            return rest;                                     // nothing after p
        }
        Node<E> start = cut.next;
        Node<E> end = trailer.prev;
        cut.next = trailer;                                  // close this list after p
        trailer.prev = cut;
        rest.header.next = start;                            // hang the chain into rest
        start.prev = rest.header;
        end.next = rest.trailer;
        rest.trailer.prev = end;
        int moved = 0;
        for (Node<E> n = start; n != rest.trailer; n = n.next) {
            n.owner = rest;                                  // same nodes, new owner
            moved++;
        }
        size -= moved;
        rest.size = moved;
        modCount++;
        return rest;
    }

    @Override
    public void appendAll(PositionalList<E> other) {
        if (other == this) {
            throw new IllegalArgumentException("cannot append a list to itself");
        }
        if (!(other instanceof LinkedPositionalList)) {
            throw new IllegalArgumentException("other must be a LinkedPositionalList");
        }
        LinkedPositionalList<E> o = (LinkedPositionalList<E>) other;
        if (o.isEmpty()) {
            return;
        }
        Node<E> start = o.header.next;
        Node<E> end = o.trailer.prev;
        for (Node<E> n = start; n != o.trailer; n = n.next) {
            n.owner = this;
        }
        Node<E> tail = trailer.prev;                         // link after our last node
        tail.next = start;
        start.prev = tail;
        end.next = trailer;
        trailer.prev = end;
        o.header.next = o.trailer;                           // other becomes empty
        o.trailer.prev = o.header;
        size += o.size;
        o.size = 0;
        modCount++;
        o.modCount++;
    }

    // ------------------------------------------------------------ iteration

    @Override
    public Iterator<E> iterator() {
        return new ElementIterator();
    }

    @Override
    public Iterable<Position<E>> positions() {
        return () -> new PositionIterator();
    }

    /** Walks the positions from first to last; remove() removes the last one returned. */
    private class PositionIterator implements Iterator<Position<E>> {
        private Node<E> cursor = header.next;   // node that next() will return
        private Node<E> recent = null;          // node returned by the last next()
        private int expectedModCount = modCount;

        /** Part E (optional): fail-fast check. */
        private void checkForChanges() {
            if (modCount != expectedModCount) {
                throw new ConcurrentModificationException("list changed during iteration");
            }
        }

        @Override
        public boolean hasNext() {
            return cursor != trailer;
        }

        @Override
        public Position<E> next() {
            checkForChanges();
            if (cursor == trailer) {
                throw new NoSuchElementException();
            }
            recent = cursor;
            cursor = cursor.next;
            return recent;
        }

        @Override
        public void remove() {
            checkForChanges();
            if (recent == null) {
                throw new IllegalStateException("call next() before remove()");
            }
            LinkedPositionalList.this.remove(recent);
            recent = null;
            expectedModCount = modCount;
        }
    }

    /** Same walk as PositionIterator, but returns the elements. */
    private class ElementIterator implements Iterator<E> {
        private final Iterator<Position<E>> walk = new PositionIterator();

        @Override
        public boolean hasNext() {
            return walk.hasNext();
        }

        @Override
        public E next() {
            return walk.next().getElement();
        }

        @Override
        public void remove() {
            walk.remove();
        }
    }
}
