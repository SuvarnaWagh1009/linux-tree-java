package com.tree;

/**
 * TreeOptions holds all the configuration flags that control
 * how the tree command behaves.
 *
 * These options are parsed from command-line arguments by ArgumentParser
 * and then consumed by TreePrinter to decide what to display.
 */
public class TreeOptions {

    /** The root directory path to start the tree from. Defaults to current dir. */
    private String rootPath;

    /**
     * -a flag: When true, hidden files (names starting with '.') are included.
     * Default: false (hidden files are skipped).
     */
    private boolean showHidden;

    /**
     * -d flag: When true, only directories are shown (files are skipped).
     * Default: false (both files and directories are shown).
     */
    private boolean directoriesOnly;

    /**
     * -L <level> flag: Maximum depth of directory recursion.
     * Default: Integer.MAX_VALUE (unlimited depth).
     */
    private int maxDepth;

    /**
     * -f flag: When true, print the full path for each entry instead of just the name.
     * Default: false (only the name is printed).
     */
    private boolean showFullPath;

    // -------------------------------------------------------------------------
    // Constructor — sets sensible defaults
    // -------------------------------------------------------------------------

    public TreeOptions() {
        this.rootPath       = ".";                  // current directory
        this.showHidden     = false;
        this.directoriesOnly = false;
        this.maxDepth       = Integer.MAX_VALUE;    // no depth limit
        this.showFullPath   = false;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getRootPath() {
        return rootPath;
    }

    public void setRootPath(String rootPath) {
        this.rootPath = rootPath;
    }

    public boolean isShowHidden() {
        return showHidden;
    }

    public void setShowHidden(boolean showHidden) {
        this.showHidden = showHidden;
    }

    public boolean isDirectoriesOnly() {
        return directoriesOnly;
    }

    public void setDirectoriesOnly(boolean directoriesOnly) {
        this.directoriesOnly = directoriesOnly;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    public boolean isShowFullPath() {
        return showFullPath;
    }

    public void setShowFullPath(boolean showFullPath) {
        this.showFullPath = showFullPath;
    }

    @Override
    public String toString() {
        return "TreeOptions{"
                + "rootPath='" + rootPath + '\''
                + ", showHidden=" + showHidden
                + ", directoriesOnly=" + directoriesOnly
                + ", maxDepth=" + maxDepth
                + ", showFullPath=" + showFullPath
                + '}';
    }
}
