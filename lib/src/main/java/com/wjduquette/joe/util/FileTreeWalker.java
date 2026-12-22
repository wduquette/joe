package com.wjduquette.joe.util;

import com.wjduquette.joe.JoeError;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A class that wraps up Files.walkTree, for use in Joe scripts.
 */
@SuppressWarnings("UnusedReturnValue")
public class FileTreeWalker {
    /**
     * The default list of glob patterns for files and folders to ignore
     * when walking the file tree. The default list ignores dot-files and
     * dot-folders.
     */
    public static final List<String> DEFAULT_EXCLUSIONS = List.of(
        // Skip dot-files and dot-folders (but not "." or "..")
        "/.[!.]*",
        "**/.[!.]*"
    );

    //-------------------------------------------------------------------------
    // Instance Variables

    // The root of the tree to walk.
    private Path root;

    // A pattern paths must match to be included in the output.
    private PathMatcher matcher = null;

    // Whether to include the root path in the output.
    private boolean includeRoot = false;

    // Whether to include normal files in the output.
    private boolean includeFiles = false;

    // Whether to include folders in the output
    private boolean includeFolders = false;

    // How deep to walk. 0 is only the root. By default, walks the entire
    // tree.
    private int maxDepth = Integer.MAX_VALUE;

    // Patterns to exclude.
    private final List<String> exclusions = new ArrayList<>();

    //-------------------------------------------------------------------------
    // Constructors

    /**
     * Creates a tree walker for the specific root folder.
     * @param root the root
     */
    public FileTreeWalker(Path root) {
        this.root = root;
        exclusions.addAll(DEFAULT_EXCLUSIONS);
    }

    /**
     * Creates a tree walker with default settings.
     */
    public FileTreeWalker() {
        this(null);
    }


    //-------------------------------------------------------------------------
    // Accessors

    /**
     * Sets the root folder of the tree to search.
     * @param root The root
     * @return this
     */
    public FileTreeWalker root(Path root) {
        this.root = root;
        return this;
    }

    /**
     * Sets a glob pattern for the tree to search.
     * @param globPattern The pattern
     * @return this
     * @throws JoeError if the pattern isn't a valid PathMatcher glob pattern.
     */
    public FileTreeWalker pattern(String globPattern) {
        try {
            this.matcher = getMatcher(globPattern);
        } catch (Exception ex) {
            throw new JoeError("Expected valid glob pattern, got '" +
                globPattern + "'", ex);
        }
        return this;
    }

    /**
     * Sets whether to include the root folder in the output. Default is false.
     * @param flag true or false
     * @return this
     */
    public FileTreeWalker includeRoot(boolean flag) {
        this.includeRoot = flag;
        return this;
    }

    /**
     * Sets whether to include normal files in the output. Default is false.
     * @param flag true or false
     * @return this
     */
    public FileTreeWalker includeFiles(boolean flag) {
        this.includeFiles = flag;
        return this;
    }

    /**
     * Sets whether to include folders in the output. Default is false.
     * @param flag true or false
     * @return this
     */
    public FileTreeWalker includeFolders(boolean flag) {
        this.includeFolders = flag;
        return this;
    }

    /**
     * Sets the maximum depth of the folder tree to search. 0 indicates just
     * the root itself. The default is the entire tree (Integer.MAX_VALUE).
     * @param depth an integer greater than or equal to 0.
     * @return this
     */
    public FileTreeWalker maxDepth(int depth) {
        this.maxDepth = Math.max(depth, 0);
        return this;
    }

    /**
     * Gets the list of excluded patterns. The client may update this as
     * desired before calling find(). By default, the walker excludes all
     * dot-files and dot-folders.
     * @return The list
     */
    public List<String> getExclusions() {
        return exclusions;
    }

    /**
     * Finds all paths in the folder tree, as modified by the search parameters.
     * Does not follow symbolic links. Folders appear before the files they
     * contain.
     * @return the list of paths in depth-first order
     */
    public List<Path> find() {
        if (root == null) {
            throw new JoeError("Cannot find paths, root is null.");
        }

        List<PathMatcher> xps;

        try {
            xps = exclusions.stream().map(this::getMatcher).toList();
        } catch (Exception ex) {
            throw new JoeError("Invalid exclusion pattern(s): " +
                ex.getMessage(), ex);
        }

        var result = new ArrayList<Path>();
        try {
            Files.walkFileTree(root, Set.of(), maxDepth, new SimpleFileVisitor<>() {
                @Override public FileVisitResult preVisitDirectory(
                    Path dir, BasicFileAttributes attrs
                ) {
                    if (isExcluded(xps, dir)) return FileVisitResult.SKIP_SUBTREE;

                    if (includeFolders && (!dir.equals(root) || includeRoot)) {
                        if (matcher == null || matcher.matches(dir)) {
                            result.add(dir);
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult visitFile(
                    Path file, BasicFileAttributes attrs
                ) {
                    if (isExcluded(xps, file)) return FileVisitResult.CONTINUE;

                    if (includeFiles) {
                        if (matcher == null || matcher.matches(file)) {
                            result.add(file);
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ex) {
            throw new JoeError("Failed to read disk: " + ex.getMessage(), ex);
        }

        return result;
    }

    // Checks whether the path matches one of the excluded patterns.
    private boolean isExcluded(List<PathMatcher> xps, Path path) {
        for (var xp : xps) {
            if (xp.matches(path)) return true;
        }
        return false;
    }

    private PathMatcher getMatcher(String pattern) {
        return FileSystems.getDefault().getPathMatcher("glob:" + pattern);
    }
}
