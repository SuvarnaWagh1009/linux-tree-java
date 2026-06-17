# Linux Tree Command — Java Implementation

A clean, readable Java implementation of the Linux `tree` command.  
Displays directory contents in a tree-like format from the command line.

---

## Sample Output

```
/home/user/projects
├── src
│   ├── main
│   │   └── java
│   │       └── App.java
│   └── test
│       └── java
│           └── AppTest.java
├── pom.xml
└── README.md

2 directories, 4 files
```

---

## Project Structure

```
linux-tree-java/
├── pom.xml                                         ← Maven build file
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── tree/
                    ├── TreeApp.java                ← Entry point (main method)
                    ├── TreeOptions.java            ← Holds all CLI flags/config
                    ├── ArgumentParser.java         ← Parses command-line arguments
                    └── TreePrinter.java            ← Core tree-walking and printing logic
```

| File                  | Responsibility                                             |
|-----------------------|------------------------------------------------------------|
| `TreeApp.java`        | `main()` — wires ArgumentParser → TreeOptions → TreePrinter |
| `TreeOptions.java`    | Simple data holder for all options (showHidden, maxDepth, etc.) |
| `ArgumentParser.java` | Reads `String[] args`, validates, and fills a `TreeOptions` |
| `TreePrinter.java`    | Walks the file system recursively and prints the tree       |

---

## Prerequisites

| Tool  | Minimum Version |
|-------|-----------------|
| Java  | 11+             |
| Maven | 3.6+            |

Verify your setup:
```bash
java -version
mvn -version
```

---

## How to Build and Run Locally

### Step 1 — Clone / Navigate to the project folder

```bash
cd linux-tree-java
```

### Step 2 — Build the JAR

```bash
mvn clean package -DskipTests
```

This compiles the source code and creates `target/tree.jar`.

### Step 3 — Run

```bash
# List the current directory
java -jar target/tree.jar

# List a specific directory
java -jar target/tree.jar /path/to/some/folder

# Include hidden files (names starting with '.')
java -jar target/tree.jar -a

# Show only directories
java -jar target/tree.jar -d

# Limit depth to 2 levels
java -jar target/tree.jar -L 2

# Print full paths
java -jar target/tree.jar -f

# Combine flags: directories only, depth 3, include hidden
java -jar target/tree.jar -d -a -L 3

# Help
java -jar target/tree.jar --help
```

---

## Supported Options

| Flag        | Description                                        |
|-------------|----------------------------------------------------|
| _(none)_    | List current directory (`.`)                       |
| `[path]`    | List the given directory instead                   |
| `-a`        | Show hidden files (names starting with `.`)        |
| `-d`        | Show directories only — skip files                 |
| `-f`        | Print the full absolute path for each entry        |
| `-L <n>`    | Limit recursion depth to `n` levels                |
| `-h` / `--help` | Print help and exit                            |

---

## How to Push to GitHub

```bash
# Inside the project folder

# 1. Initialize git (skip if already done)
git init

# 2. Stage all files
git add .

# 3. Commit
git commit -m "Initial commit: Java implementation of Linux tree command"

# 4. Create a repo on GitHub (github.com → New repository)
#    Then link it:
git remote add origin https://github.com/<your-username>/linux-tree-java.git

# 5. Push
git push -u origin main
```

---

## How It Works (Design)

```
main(String[] args)
      │
      ▼
ArgumentParser.parse(args)
      │  reads -a, -d, -f, -L <n>, positional path
      │
      ▼
TreeOptions          ← plain data object, no logic
      │
      ▼
TreePrinter.print()
      │  validates root dir exists
      │  prints root path
      │  calls printTree() recursively
      │
      ▼
printTree(dir, prefix, depth)
      │  lists files → applies filters → sorts (dirs first, then alphabetical)
      │  for each entry: prints prefix + connector + name
      │  recurses into sub-directories
      │
      ▼
Summary: "X directories, Y files"
```

Tree connectors:
```
├──   non-last sibling
└──   last sibling
│     continuation line (parent is non-last)
      4 spaces (parent is last — no pipe needed)
```
