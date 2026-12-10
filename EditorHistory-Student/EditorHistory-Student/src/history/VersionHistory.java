package history;

import ds.DynamicArray;
import ds.LinkedPositionalList;
import ds.LinkedTree;
import ds.Position;
import ds.PositionalList;
import editor.Editor;

import java.util.Iterator;

/**
 * Version history of a document (see the History interface for the exact rules).
 * The versions must be kept in your ds.LinkedTree. You may also use DynamicArray and
 * LinkedPositionalList; java.util collections are not allowed in this class.
 */
public class VersionHistory implements History {

    // TODO: your own fields, nested classes and private helper methods (no java.util collections).

    public VersionHistory() {
        // TODO: initialise your fields
    }

    // ------------------------------------------------------------ looking at the history

    @Override
    public Version first() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Version current() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Version base(Version v) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Iterable<Version> branches(Version v) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int branchCount(Version v) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Iterable<Version> byTime() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int size() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int depth(Version v) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public Version commonBase(Version a, Version b) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    // ------------------------------------------------------------ changing the history

    @Override
    public Version record(Edit e) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public boolean canUndo() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public boolean canRedo() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void undo(Editor editor) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void redo(Editor editor) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void goTo(Version target, Editor editor) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int limit() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void setLimit(int k) {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    // ------------------------------------------------------------ optional part

    @Override
    public String describe() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }
}
