package com.tree;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;

/**
 * TreePrinter is the core engine of the application.
 *
 * It walks the file system starting from the root directory defined in TreeOptions,
 * applying all the user-requested filters, and prints the directory tree to stdout
 * using the classic tree-drawing characters:
 *
 *   .
 *   ├── folder1
 *   │   ├── file1.txt
 *   │   └── file2.txt
 *   └── folder2
 *       └── notes.txt
 *
 *   1 directory, 3 files
 *
 * Tree-drawing characters used:
 *   ├──   Branch connector (for items that are NOT the last in their parent)
 *   └──   Last-branch connector (for the LAST item in a parent)
 *   │     Vertical pipe (continuation line for a non-last parent)
 *   (4 spaces) — empty continuation line for the last parent
 */
public class TreePrinter {

    // ── Tree-drawing constants ──────────────────────────────────────────────
    private static final String BRANCH      = "├── "; // not-last item
    private static final String LAST_BRANCH = "└── "; // last item
    private static final String PIPE        = "│   "; // continuation under non-last
    private static final String INDENT      = "    "; // continuation under last

    // ── State counters ──────────────────────────────────────────────────────
    private int fileCount;
    private int dirCount;

    // ── Configuration ───────────────────────────────────────────────────────
    private final TreeOptions options;

    // ── Constructor ─────────────────────────────────────────────────────────

    public TreePrinter(TreeOptions options) {
        this.options   = options;
        this.fileCount = 0;
        this.dirCount  = 0;
    }

    // ── Public entry point ──────────────────────────────────────────────────

    /**
     * Starts the tree print from the root path in TreeOptions.
     * Validates the path, prints the root name, recurses, then prints the summary.
     */
    public void print() {
        File root = new File(options.getRootPath());

        // Validate the path before doing anything
        if (!root.exists()) {
            System.err.println("tree: '" + options.getRootPath() + "': No such file or directory");
            return;
        }
        if (!root.isDirectory()) {
            System.err.println("tree: '" + options.getRootPath() + "': Not a directory");
            return;
        }

        // Print the root path itself (the top of the tree)
        System.out.println(root.getAbsolutePath());

        // Recursively walk and print all children, starting at depth = 1
        printTree(root, "", 1);

        // Final summary line (matches Linux tree output format)
        System.out.println();
        System.out.printf("%d %s, %d %s%n",
                dirCount,  dirCount  == 1 ? "directory" : "directories",
                fileCount, fileCount == 1 ? "file"      : "files");
    }

    // ── Private recursive logic ─────────────────────────────────────────────

    /**
     * Recursively prints all entries inside the given directory.
     *
     * @param directory    The current directory to list.
     * @param prefix       The leading string built up so far (pipes and spaces).
     * @param currentDepth How deep we are (1 = direct children of root).
     */
    private void printTree(File directory, String prefix, int currentDepth) {

        // Stop recursing if we have exceeded the user-specified depth limit
        if (currentDepth > options.getMaxDepth()) {
            return;
        }

        // Get all entries; listFiles() returns null if path is not a directory
        // or if an I/O error occurs (e.g. permission denied).
        File[] entries = directory.listFiles();
        if (entries == null) {
            return; // Cannot read this directory — skip silently
        }

        // Apply the active filters (-a, -d)
        entries = applyFilters(entries);

        // Sort: directories first, then files — both in case-insensitive alphabetical order
        Arrays.sort(entries, buildComparator());

        for (int i = 0; i < entries.length; i++) {
            File entry  = entries[i];
            boolean isLast = (i == entries.length - 1);

            // Choose the right connector based on whether this is the last sibling
            String connector  = isLast ? LAST_BRANCH : BRANCH;

            // Decide what name to display
            String displayName = options.isShowFullPath()
                    ? entry.getAbsolutePath()
                    : entry.getName();

            System.out.println(prefix + connector + displayName);

            if (entry.isDirectory()) {
                dirCount++;

                // Build the new prefix for the children of this entry.
                // If this entry is the last sibling, children use spaces.
                // If not, children use a pipe to show the continuation line.
                String childPrefix = prefix + (isLast ? INDENT : PIPE);

                printTree(entry, childPrefix, currentDepth + 1);

            } else {
                fileCount++;
            }
        }
    }

    // ── Helper: filter entries based on active flags ────────────────────────

    /**
     * Filters the file array based on:
     *  - showHidden (-a): if false, skip files/folders starting with '.'
     *  - directoriesOnly (-d): if true, skip plain files
     *
     * @param entries The raw array from File.listFiles().
     * @return A filtered array.
     */
    private File[] applyFilters(File[] entries) {
        return Arrays.stream(entries)
                // -a filter: skip hidden files unless -a was passed
                .filter(f -> options.isShowHidden() || !f.getName().startsWith("."))
                // -d filter: skip files if directories-only mode is active
                .filter(f -> !options.isDirectoriesOnly() || f.isDirectory())
                .toArray(File[]::new);
    }

    // ── Helper: build comparator for sorting entries ────────────────────────

    /**
     * Returns a Comparator that sorts File[] so that:
     *   1. Directories come before files.
     *   2. Within the same type, entries are sorted alphabetically (case-insensitive).
     */
    private Comparator<File> buildComparator() {
        return Comparator
                // Directories first: isFile() returns false for dirs → sorts dirs before files
                .comparing(File::isFile)
                // Then alphabetically, ignoring case
                .thenComparing(f -> f.getName().toLowerCase());
    }
}
