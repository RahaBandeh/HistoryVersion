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
    private class VersionNode implements Version {
        private Position<VersionNode> pos;
        private Position<Version> listPos; //position in the versionList
        private int id;
        private Edit edit;

        public VersionNode(int id, Edit edit){
            this.id = id;
            this.edit = edit;
        }

        public int id() {
            return id;
        }
        public Edit edit() {
            return edit;
        }
        

    }
    private LinkedTree<VersionNode> versionTree;
    private int limit;
    private VersionNode currentVersion;
    private int nextId; // To keep track of the next version ID
    private LinkedPositionalList<Version> versionList; // To keep track of versions in order of creation

    public VersionHistory() {
        this.versionTree = new LinkedTree<>();
        this.limit = 1000; // default limit
        this.currentVersion = null;
        this.versionList = new LinkedPositionalList<>();
        this.nextId = 0; // Initialize nextId to 0 for the first version
    }

    
    // ------------------------------------------------------------ looking at the history

    @Override
    public Version first() {
        if (versionTree.isEmpty()) {
            throw new UnsupportedOperationException("not implemented yet");
        }
        return versionTree.root().getElement();
    }

    @Override
    public Version current() {
        return currentVersion;
    }

    @Override
    public Version base(Version v) {
        VersionNode version = (VersionNode) v;
        Position<VersionNode> parent = versionTree.parent(version.pos);
        return parent != null ? parent.getElement() : null;
    }

    @Override
    public Iterable<Version> branches(Version v) {
        VersionNode version = (VersionNode) v;
        LinkedPositionalList<Version> branchesList = new LinkedPositionalList<>();
        for (Position<VersionNode> childPos : versionTree.children(version.pos)) {
            branchesList.addLast(childPos.getElement());
        }
        return branchesList;
    }

    @Override
    public int branchCount(Version v) {
        VersionNode version = (VersionNode) v;
        return versionTree.numChildren(version.pos);
    }

    @Override
    public Iterable<Version> byTime() {
        return versionList;
    }

    @Override
    public int size() {
        return versionList.size();
    }

    @Override
    public int depth(Version v) {
        VersionNode version = (VersionNode) v;
        return versionTree.depth(version.pos);
    }

    @Override
    public Version commonBase(Version a, Version b) {
        VersionNode versionA = (VersionNode) a;
        VersionNode versionB = (VersionNode) b;

        Position<VersionNode> posA = versionA.pos;
        Position<VersionNode> posB = versionB.pos;

        // Bring both positions to the same depth
        while (versionTree.depth(posA) > versionTree.depth(posB)) {
            posA = versionTree.parent(posA);
        }
        while (versionTree.depth(posB) > versionTree.depth(posA)) {
            posB = versionTree.parent(posB);
        }

        // Move up the tree until we find the common ancestor
        while (posA != null && posB != null && !posA.equals(posB)) {
            posA = versionTree.parent(posA);
            posB = versionTree.parent(posB);
        }

        return posA != null ? posA.getElement() : null;
    }

    // ------------------------------------------------------------ changing the history

    @Override
    public Version record(Edit e) {
        VersionNode newNode = new VersionNode(nextId++, e);
        if(versionTree.isEmpty()) {
            newNode.pos = versionTree.addRoot(newNode);
        } else {
            newNode.pos = versionTree.addChild(currentVersion.pos, newNode);
        }
        newNode.listPos = versionList.addLast(newNode);
        currentVersion = newNode;
        while (size() > limit) {
            removeOldestVersion();
        }
        return newNode;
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
        return limit;
    }

    @Override
    public void setLimit(int k) {
        if(k < 2){
            throw new IllegalArgumentException("Limit must be at least 2");
        }
        limit = k;
        while (size() > limit) {
            removeOldestVersion();
        }
    }

    // ------------------------------------------------------------ optional part

    @Override
    public String describe() {
        // TODO
        throw new UnsupportedOperationException("not implemented yet");
    }

    //------------------------------------------------------------ helper methods
    private void removeOldestVersion() {
        for (Position<Version> listPosition : versionList.positions()) {
            VersionNode version = (VersionNode) listPosition.getElement();
            if (version == currentVersion) {
                continue;
            }

            if (version.pos == versionTree.root() && versionTree.numChildren(version.pos) == 1) {
                Position<VersionNode> childPos = versionTree.children(version.pos).iterator().next();
                VersionNode child = childPos.getElement();
                versionTree.remove(version.pos);
                child.edit = null;
                versionList.remove(listPosition);
                return;
            }

            if (versionTree.isExternal(version.pos)) {
                versionTree.remove(version.pos);
                versionList.remove(listPosition);
                return;
            }
        }
    }
}
