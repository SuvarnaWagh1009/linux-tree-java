package com.tree;

/**
 * TreeApp — the main entry point of the Linux Tree Command (Java implementation).
 *
 * Execution flow:
 *  1. ArgumentParser  reads String[] args  → produces a TreeOptions object
 *  2. TreePrinter     reads TreeOptions   → walks the file system and prints the tree
 *
 * Run:
 *   java -jar target/tree.jar [OPTIONS] [DIRECTORY]
 */
public class TreeApp {

    public static void main(String[] args) {

        // Step 1: Parse command-line arguments into a structured options object
        TreeOptions options = ArgumentParser.parse(args);

        // Step 2: Create the printer with those options and print the tree
        TreePrinter printer = new TreePrinter(options);
        printer.print();
    }
}
