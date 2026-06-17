package com.tree;

/**
 * ArgumentParser is responsible for reading the raw command-line arguments
 * (String[] args) and converting them into a populated TreeOptions object.
 *
 * Supported flags:
 *   -a          Show hidden files
 *   -d          Directories only
 *   -f          Full path prefix for each entry
 *   -L <level>  Limit recursion depth
 *   -h / --help Print usage and exit
 *
 * Any positional (non-flag) argument is treated as the root directory path.
 */
public class ArgumentParser {

    // Private constructor — this class is a utility class, not meant to be instantiated.
    private ArgumentParser() {}

    /**
     * Parses the given args array and returns a fully configured TreeOptions.
     *
     * @param args The raw command-line arguments passed to main().
     * @return A TreeOptions object with all options set.
     */
    public static TreeOptions parse(String[] args) {
        TreeOptions options = new TreeOptions();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            switch (arg) {

                case "-a":
                    // Show hidden files (files whose names start with '.')
                    options.setShowHidden(true);
                    break;

                case "-d":
                    // Show directories only — skip files
                    options.setDirectoriesOnly(true);
                    break;

                case "-f":
                    // Print the full path instead of just the file/folder name
                    options.setShowFullPath(true);
                    break;

                case "-L":
                    // The NEXT argument must be a positive integer specifying depth
                    if (i + 1 >= args.length) {
                        System.err.println("Error: -L requires a numeric level argument.");
                        System.err.println("Example: tree -L 2");
                        System.exit(1);
                    }
                    i++; // advance to consume the level argument
                    try {
                        int depth = Integer.parseInt(args[i]);
                        if (depth < 1) {
                            System.err.println("Error: -L level must be 1 or greater.");
                            System.exit(1);
                        }
                        options.setMaxDepth(depth);
                    } catch (NumberFormatException e) {
                        System.err.println("Error: -L expects a number, but got: " + args[i]);
                        System.exit(1);
                    }
                    break;

                case "-h":
                case "--help":
                    printHelp();
                    System.exit(0);
                    break;

                default:
                    if (!arg.startsWith("-")) {
                        // This is a positional argument — treat it as the directory path
                        options.setRootPath(arg);
                    } else {
                        System.err.println("Error: Unknown option '" + arg + "'");
                        System.err.println("Use --help for usage information.");
                        System.exit(1);
                    }
                    break;
            }
        }

        return options;
    }

    /**
     * Prints a help/usage message to standard output.
     */
    private static void printHelp() {
        System.out.println("Usage: tree [OPTIONS] [DIRECTORY]");
        System.out.println();
        System.out.println("Display directory contents in a tree-like format.");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -a          Include hidden files (names starting with '.')");
        System.out.println("  -d          List directories only (no files)");
        System.out.println("  -f          Print the full path prefix for each entry");
        System.out.println("  -L <level>  Limit directory traversal to <level> levels deep");
        System.out.println("  -h, --help  Show this help message and exit");
        System.out.println();
        System.out.println("Arguments:");
        System.out.println("  DIRECTORY   The directory to list (default: current directory '.')");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  tree                       List the current directory");
        System.out.println("  tree /home/user/projects   List a specific directory");
        System.out.println("  tree -a                    Include hidden files");
        System.out.println("  tree -d -L 2               Show only directories, max 2 levels deep");
        System.out.println("  tree -f /var/log           Show full paths under /var/log");
    }
}
