package editor;

import ds.DynamicArray;
import ds.LinkedPositionalList;
import ds.Position;
import ds.PositionalList;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Editor core.
 *  - lines:   a DynamicArray, one entry per line (fast jump to line i);
 *  - a line:  a PositionalList of characters (fast insert/delete at the cursor);
 *  - cursor:  the line index plus the position of the character just BEFORE the cursor
 *             (null when the cursor is at the start of the line);
 *  - bookmark: the position of one character, so it follows the text when the text changes.
 */
public class TextEditor implements Editor {

    /** A named bookmark on one character. */
    private static class Bookmark {
        final String name;
        Position<Character> pos;

        Bookmark(String name, Position<Character> pos) {
            this.name = name;
            this.pos = pos;
        }
    }

    private DynamicArray<PositionalList<Character>> lines;
    private int curLine;                    // index of the cursor's line
    private Position<Character> left;       // char before the cursor; null = line start
    private DynamicArray<Bookmark> bookmarks;

    public TextEditor() {
        lines = new DynamicArray<>();
        lines.addLast(new LinkedPositionalList<>());
        curLine = 0;
        left = null;
        bookmarks = new DynamicArray<>();
    }

    /** The cursor's line. */
    private PositionalList<Character> line() {
        return lines.get(curLine);
    }

    // ------------------------------------------------------------ reading the text

    @Override
    public int lineCount() {
        return lines.size();
    }

    @Override
    public int lineCapacity() {
        return lines.capacity();
    }

    @Override
    public String lineText(int i) {
        StringBuilder sb = new StringBuilder();
        for (char c : lines.get(i)) {
            sb.append(c);
        }
        return sb.toString();
    }

    @Override
    public int lineLength(int i) {
        return lines.get(i).size();
    }

    @Override
    public int cursorLine() {
        return curLine;
    }

    @Override
    public int cursorColumn() {
        int col = 0;
        for (Position<Character> p = left; p != null; p = line().before(p)) {
            col++;
        }
        return col;
    }

    // ------------------------------------------------------------ moving the cursor

    @Override
    public void moveLeft() {
        if (left != null) {
            left = line().before(left);
        } else if (curLine > 0) {
            curLine--;
            left = line().last();
        }
    }

    @Override
    public void moveRight() {
        Position<Character> right = (left == null) ? line().first() : line().after(left);
        if (right != null) {
            left = right;
        } else if (curLine < lines.size() - 1) {
            curLine++;
            left = null;
        }
    }

    @Override
    public void moveUp() {
        if (curLine > 0) {
            int col = cursorColumn();
            curLine--;
            placeAtColumn(col);
        }
    }

    @Override
    public void moveDown() {
        if (curLine < lines.size() - 1) {
            int col = cursorColumn();
            curLine++;
            placeAtColumn(col);
        }
    }

    @Override
    public void moveHome() {
        left = null;
    }

    @Override
    public void moveEnd() {
        left = line().last();
    }

    @Override
    public void moveTo(int line, int column) {
        curLine = Math.max(0, Math.min(line, lines.size() - 1));
        placeAtColumn(Math.max(0, column));
    }

    /** Puts the cursor at column col of this line (at its end if the line is shorter). */
    private void placeAtColumn(int col) {
        PositionalList<Character> line = line();
        left = null;
        for (int k = 0; k < col; k++) {
            Position<Character> next = (left == null) ? line.first() : line.after(left);
            if (next == null) {
                break;                          // the line is shorter than col
            }
            left = next;
        }
    }

    // ------------------------------------------------------------ editing

    @Override
    public void insertChar(char c) {
        if (c == '\n') {
            newLine();
            return;
        }
        left = (left == null) ? line().addFirst(c) : line().addAfter(left, c);
    }

    @Override
    public void newLine() {
        PositionalList<Character> rest = line().splitAfter(left);   // text after the cursor
        lines.add(curLine + 1, rest);
        curLine++;
        left = null;
    }

    @Override
    public void backspace() {
        if (left != null) {
            Position<Character> gone = left;
            left = line().before(gone);
            line().remove(gone);
        } else if (curLine > 0) {
            PositionalList<Character> prev = lines.get(curLine - 1);
            Position<Character> joint = prev.last();   // the cursor goes after this char
            prev.appendAll(line());
            lines.remove(curLine);
            curLine--;
            left = joint;
        }
    }

    @Override
    public void delete() {
        Position<Character> right = (left == null) ? line().first() : line().after(left);
        if (right != null) {
            line().remove(right);
        } else if (curLine < lines.size() - 1) {
            line().appendAll(lines.get(curLine + 1));
            lines.remove(curLine + 1);
        }
    }

    // ------------------------------------------------------------ bookmarks

    /** Index of the bookmark with this name in the bookmarks array, or -1. */
    private int findBookmark(String name) {
        for (int k = 0; k < bookmarks.size(); k++) {
            if (bookmarks.get(k).name.equals(name)) {
                return k;
            }
        }
        return -1;
    }

    /** Index of the line that holds position p, or -1 if p is in no line (deleted). */
    private int lineOf(Position<Character> p) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).contains(p)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean addBookmark(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        name = name.trim();
        Position<Character> target = (left == null) ? line().first() : line().after(left);
        if (target == null) {
            target = left;                      // end of line: the char before the cursor
        }
        if (target == null) {
            return false;                       // empty line
        }
        int k = findBookmark(name);
        if (k >= 0) {
            bookmarks.get(k).pos = target;
        } else {
            bookmarks.addLast(new Bookmark(name, target));
        }
        return true;
    }

    @Override
    public boolean removeBookmark(String name) {
        int k = findBookmark(name == null ? null : name.trim());
        if (k < 0) {
            return false;
        }
        bookmarks.remove(k);
        return true;
    }

    @Override
    public boolean goToBookmark(String name) {
        int k = findBookmark(name == null ? null : name.trim());
        if (k < 0) {
            return false;
        }
        Position<Character> target = bookmarks.get(k).pos;
        int i = lineOf(target);
        if (i < 0) {
            return false;                       // the character was deleted
        }
        curLine = i;
        left = line().before(target);
        return true;
    }

    @Override
    public String[] bookmarkNames() {
        String[] names = new String[bookmarks.size()];
        for (int k = 0; k < names.length; k++) {
            names[k] = bookmarks.get(k).name;
        }
        return names;
    }

    @Override
    public int bookmarkLine(String name) {
        int k = findBookmark(name == null ? null : name.trim());
        return (k < 0) ? -1 : lineOf(bookmarks.get(k).pos);
    }

    // ------------------------------------------------------------ search and statistics

    @Override
    public boolean find(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return false;
        }
        int n = lines.size();
        // k == n: the cursor's line once more, this time from its start
        for (int k = 0; k <= n; k++) {
            int i = (curLine + k) % n;
            PositionalList<Character> line = lines.get(i);
            Position<Character> start;
            if (k == 0) {                       // skip the character right after the cursor
                Position<Character> right =
                    (left == null) ? line.first() : line.after(left);
                start = (right == null) ? null : line.after(right);
            } else {
                start = line.first();
            }
            for (Position<Character> p = start; p != null; p = line.after(p)) {
                if (matchesAt(line, p, pattern)) {
                    curLine = i;
                    left = line.before(p);
                    return true;
                }
            }
        }
        return false;
    }

    /** True if pattern appears in line starting at position start. */
    private boolean matchesAt(PositionalList<Character> line, Position<Character> start,
                              String pattern) {
        Position<Character> p = start;
        for (int k = 0; k < pattern.length(); k++) {
            if (p == null || p.getElement() != pattern.charAt(k)) {
                return false;
            }
            p = line.after(p);
        }
        return true;
    }

    @Override
    public int charCount() {
        int total = 0;
        for (PositionalList<Character> line : lines) {
            total += line.size();
        }
        return total;
    }

    @Override
    public int wordCount() {
        int words = 0;
        boolean inWord = false;
        for (char c : this) {
            if (Character.isWhitespace(c)) {
                inWord = false;
            } else if (!inWord) {
                inWord = true;
                words++;
            }
        }
        return words;
    }

    // ------------------------------------------------------------ whole text

    @Override
    public String getText() {
        StringBuilder sb = new StringBuilder();
        for (char c : this) {
            sb.append(c);
        }
        return sb.toString();
    }

    @Override
    public void setText(String text) {
        lines = new DynamicArray<>();
        lines.addLast(new LinkedPositionalList<>());
        bookmarks = new DynamicArray<>();
        curLine = 0;
        left = null;
        for (int k = 0; k < text.length(); k++) {
            char c = text.charAt(k);
            if (c != '\r') {
                insertChar(c);
            }
        }
        curLine = 0;
        left = null;
    }

    @Override
    public Iterator<Character> iterator() {
        return new TextIterator();
    }

    /** Walks line by line; returns '\n' when it passes from one line to the next. */
    private class TextIterator implements Iterator<Character> {
        private int lineIndex = 0;                                  // line being read
        private Iterator<Character> inLine = lines.get(0).iterator(); // walk in that line

        @Override
        public boolean hasNext() {
            return inLine.hasNext() || lineIndex < lines.size() - 1;
        }

        @Override
        public Character next() {
            if (inLine.hasNext()) {
                return inLine.next();
            }
            if (lineIndex < lines.size() - 1) {
                lineIndex++;
                inLine = lines.get(lineIndex).iterator();
                return '\n';
            }
            throw new NoSuchElementException();
        }
    }
}
