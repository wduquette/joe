package com.wjduquette.joe.system;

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
        // @package joe.system
        // @type FileTreeWalker
        // A `FileTreeWalker` is a tool for finding the paths of the folders and
        // files within a folder tree on the disk, optionally matching them
        // against a required pattern.
        //
        // ## Examples
        //
        // ```joe
        // // Find files and folders
        // var all      = FileTreeWalker(".").files().folders().find();
        // var files    = FileTreeWalker(".").files().find();
        // var folders  = FileTreeWalker(".").folders().find();
        //
        // // Find *.txt files in any folder
        // var txtFiles = FileTreeWalker(".").files().pattern("**.txt").find();
        // ```
        proxies(FileTreeWalker.class);

        initializer(this::_initializer);

        method("exclude",         this::_exclude);
        method("excludeAll",      this::_excludeAll);
        method("find",            this::_find);
        method("files",           this::_files);
        method("folders",         this::_folders);
        method("includeRoot",     this::_includeRoot);
        method("maxDepth",        this::_maxDepth);
        method("pattern",         this::_pattern);
        method("root",            this::_root);
        method("setExclusions",   this::_setExclusions);
    }

    //-------------------------------------------------------------------------
    // Initializer implementation

    //**
    // @init
    // %args [root]
    // Creates a walker, optionally with the given root folder.
    // The *root*, if given, is relative to the application's
    // current working directory, not to [[static:System.pwd]].
    //
    // It is more usual to create a `FileTreeWalker` using
    // [[static:System.findInTree]] than to use this initializer.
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
    // @method exclude
    // %args pattern, ...
    // %result this
    // Adds additional exclusion patterns to the default list.
    private Object _exclude(FileTreeWalker walker, Joe joe, Args args) {
        args.arityMin(1, "exclude(pattern, ...)");
        while (args.hasNext()) {
            walker.getExclusions().add(joe.toString(args.next()));
        }
        return walker;
    }

    //**
    // @method excludeAll
    // %args list
    // %result this
    // Adds a list of exclusion patterns to the default list.
    private Object _excludeAll(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "excludeAll(list)");
        var list = joe.toList(String.class, args.next());
        walker.getExclusions().addAll(list);
        return walker;
    }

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
    // @method files
    // %args [flag]
    // %result this
    // Indicates whether the result should contain the paths to normal files.
    // If *flag* is omitted it defaults to `true`.
    private Object _files(FileTreeWalker walker, Joe joe, Args args) {
        args.arityRange(0, 1, "files([flag])");
        walker.includeFiles(!args.hasNext() || joe.toBoolean(args.next()));
        return walker;
    }

    //**
    // @method folders
    // %args [flag]
    // %result this
    // Indicates whether the result should contain the paths to folders.
    // If *flag* is omitted it defaults to `true`.
    private Object _folders(FileTreeWalker walker, Joe joe, Args args) {
        args.arityRange(0, 1, "folders([flag])");
        walker.includeFolders(!args.hasNext() || joe.toBoolean(args.next()));
        return walker;
    }

    //**
    // @method includeRoot
    // %args [flag]
    // %result this
    // Indicates whether the result should contain the root folder itself,
    // only if folders are included in general. If *flag* is omitted it
    // defaults to `true`.
    private Object _includeRoot(FileTreeWalker walker, Joe joe, Args args) {
        args.arityRange(0, 1, "includeRoot([flag])");
        walker.includeRoot(!args.hasNext() || joe.toBoolean(args.next()));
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
    // See [[method:joe.Path.matches]], and `getPathMatcher` at
    // [[java:java.nio.file.FileSystem]] for the pattern syntax.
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
    // Java application's current working directory, not to
    // [[static:System.pwd]].
    private Object _root(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "root(path)");
        walker.root(joe.toPath(args.next()));
        return walker;
    }

    //**
    // @method setExclusions
    // %args list
    // %result this
    // Sets the excluded patterns to the given *list*, replacing any
    // previous list.
    private Object _setExclusions(FileTreeWalker walker, Joe joe, Args args) {
        args.arity(1, "setExclusions(list)");
        var list = joe.toList(String.class, args.next());
        walker.getExclusions().clear();
        walker.getExclusions().addAll(list);
        return walker;
    }
}
