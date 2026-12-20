package com.wjduquette.joe.console;

import com.wjduquette.joe.Args;
import com.wjduquette.joe.Joe;
import com.wjduquette.joe.ProxyType;
import com.wjduquette.joe.types.ErrorType;
import com.wjduquette.joe.util.FileTreeWalker;

/**
 * The type proxy for {@link FileTreeWalker} values.
 */
public class FileTreeWalkerType extends ProxyType<FileTreeWalker> {
    /** The proxy's TYPE constant. */
    public static final ErrorType TYPE = new ErrorType();

    //-------------------------------------------------------------------------
    // Constructor

    /**
     * Creates an instance of the proxy.
     */
    public FileTreeWalkerType() {
        super("FileTreeWalker");

        //**
        // @package joe.console
        // @type FileTreeWalker
        // A `FileTreeWalker` is a tool for finding the paths of the folders and
        // files within a folder tree on the disk, optionally matching them
        // against a required pattern.
        //
        // ## Examples
        //
        // ```joe
        // var allPaths = FileTreeWalker(".").find();
        // var files    = FileTreeWalker(".").includeFolders(false).find();
        // var folders  = FileTreeWalker(".").includeFiles(false).find();
        // var txtFiles = FileTreeWalker(".").pattern("*.txt").find();
        // ```
        proxies(FileTreeWalker.class);

        initializer(this::_initializer);

        method("find",            this::_find);
        method("includeFiles",    this::_includeFiles);
        method("includeFolders",  this::_includeFolders);
        method("includeRoot",     this::_includeRoot);
        method("maxDepth",        this::_maxDepth);
        method("pattern",         this::_pattern);
        method("root",            this::_root);
    }

    //-------------------------------------------------------------------------
    // Initializer implementation

    //**
    // @init
    // %args [root]
    // Creates a walker, optionally with the given root folder.
    // The *root*, if given, is relative to the application's
    // current working directory.
    private Object _initializer(Joe joe, Args args) {
        args.arityRange(0, 1, "FileTreeWalker([root])");
        if (args.hasNext()) {
            return new FileTreeWalker(joe.toPath(args.next()));
        } else {
            return new FileTreeWalker();
        }
    }

    //-------------------------------------------------------------------------
    // Method Implementations

    //**
    // @method find
    // %result joe.List
    // Returns a list of the [[joe.Path|Paths]] that were found, according to
    // the provided search parameters. The search does not follow symlinks.
    // It is an error if the *root* has not been set.
    private Object _find(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(0, "find()");
        return walker.find();
    }

    //**
    // @method includeFiles
    // %args flag
    // %result this
    // Indicates whether the result should contain the paths to normal files.
    // The default is `true`.
    private Object _includeFiles(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "includeFiles(flag)");
        walker.includeFiles(joe.toBoolean(args.next()));
        return walker;
    }

    //**
    // @method includeFolders
    // %args flag
    // %result this
    // Indicates whether the result should contain the paths to folders.
    // The default is `true`.
    private Object _includeFolders(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "includeFolders(flag)");
        walker.includeFolders(joe.toBoolean(args.next()));
        return walker;
    }

    //**
    // @method includeRoot
    // %args flag
    // %result this
    // Indicates whether the result should contain the root folder itself,
    // only if folders are included in general. The default is `false`.
    private Object _includeRoot(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "includeRoot(flag)");
        walker.includeRoot(joe.toBoolean(args.next()));
        return walker;
    }

    //**
    // @method maxDepth
    // %args depth
    // %result this
    // Gives the maximum depth of the file tree to search. Defaults to the
    // entire tree. A depth of 0 includes only the root folder, a depth of 1
    // includes the root folder and its contents, and so on.
    private Object _maxDepth(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "maxDepth(depth)");
        walker.maxDepth(joe.toInteger(args.next()));
        return walker;
    }

    //**
    // @method pattern
    // %args globPattern
    // %result this
    // Specifies a path glob pattern. Only paths that match the pattern will
    // be included in the output. It's an error if the pattern is invalid.
    // See [[method:joe.Path.matches]].
    private Object _pattern(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "pattern(globPattern)");
        walker.pattern(joe.toString(args.next()));
        return walker;
    }

    //**
    // @method root
    // %args path
    // %result this
    // Sets the root of the file tree to search. The *path* is relative to the
    // Java application's current working directory.
    private Object _root(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "root(path)");
        walker.root(joe.toPath(args.next()));
        return walker;
    }
}
