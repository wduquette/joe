package com.wjduquette.joe.console;

import com.wjduquette.joe.*;
import com.wjduquette.joe.types.ListValue;
import com.wjduquette.joe.util.FileTreeWalker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A package that provides basic file I/O and command line arguments to
 * Joe scripts.
 */
public class ConsolePackage extends NativePackage {
    //-------------------------------------------------------------------------
    // Instance Variables

    // The script forwarded to the console
    private String scriptFile = null;

    // The command line arguments forwarded to the console.
    private final ListValue argList = new ListValue();

    // The current working directory
    private Path cwd = Path.of(".").toAbsolutePath().normalize();

    private BufferedReader inputReader = null;

    //-------------------------------------------------------------------------
    // Constructor

    //**
    // @package joe.console
    // %title Console API
    // This package contains an API for use by simple command-line tools.
    //
    // Using it, clients can:
    //
    // - Acquire the command line arguments
    // - Read from System.in
    // - Read from a file
    // - Write to a file
    // - Query and set the current working directory

    /**
     * Creates an instance of the package.
     */
    public ConsolePackage() {
        super("joe.console");

        type(new ConsoleSingleton());
        type(new FileTreeWalkerType());
    }

    //-------------------------------------------------------------------------
    // Configuration


    /**
     * Gets the script path provided by the client, or null if none.
     * @return The path
     */
    public String getScript() {
        return scriptFile;
    }

    /**
     * Sets the name and path of the executing script.   The client should set
     * this when creating the package.
     * @param fileName The path
     */
    public void setScript(String fileName) {
        this.scriptFile = fileName;
    }

    /**
     * Sets the command line arguments.  The client should this to
     * initialize the argument list when creating the package. The
     * arg list should not include anything but the arguments proper
     * (i.e., not "argv0").
     * @param args The argument list
     */
    public void setArgs(List<String> args) {
        argList.clear();
        argList.addAll(args);
    }

    /**
     * Gets the command line arguments.
     * @return The argument list
     */
    public ListValue getArgs() {
        return argList;
    }

    //-------------------------------------------------------------------------
    // The Console Singleton

    private class ConsoleSingleton extends ProxyType<Void> {
        //---------------------------------------------------------------------
        // Constructor

        //**
        // @type Console
        // This static type provides a modicum of access to the console
        // environment, sufficient to writing simple scripts.
        ConsoleSingleton() {
            super("Console");
            staticType();
            staticMethod("args",         this::_args);
            staticMethod("cd",           this::_cd);
            staticMethod("exec",         this::_exec);
            staticMethod("exit",         this::_exit);
            staticMethod("findInFolder", this::_findInFolder);
            staticMethod("findInTree",   this::_findInTree);
            staticMethod("mkdir",        this::_mkdir);
            staticMethod("pwd",          this::_pwd);
            staticMethod("read",         this::_read);
            staticMethod("readFile",     this::_readFile);
            staticMethod("readLines",    this::_readLines);
            staticMethod("writeFile",    this::_writeFile);
        }

        //---------------------------------------------------------------------
        // Static Methods

        //**
        // @static args
        // %result List
        // Returns a list of the arguments passed to the command line, as
        // filtered by the application.
        private Object _args(Joe joe, Args args) {
            args.arity(0, "Console.args()");
            return joe.readonlyList(argList);
        }

        //**
        // @static cd
        // %args path
        // %result Path
        // Changes the current working directory to the given path.  If
        // the path is relative, it is treated as relative to the
        // current working directory.
        private Object _cd(Joe joe, Args args) {
            args.arity(1, "Console.cd(path)");
            cwd = toResolvedPath(joe, args.next());
            return cwd;
        }

        //**
        // @static exec
        // %args cmd, ...
        // %args list
        // %result output
        // Executes an operating system command and returns all text
        // output, throwing an `Error` on any IO or execution error
        // or on a non-zero exit code.
        //
        // The command may be passed as a command plus individual
        // arguments or as a list of the command and its arguments.
        //
        // ```joe
        // var out = Console.exec("ls", "-1");   // OR
        // var out = Console.exec(["ls", "-1"]);
        // ```
        //
        // No shell expansion is done on the arguments, i.e., the following
        // will yield an error:
        //
        // ```joe
        // var out = Console.exec("ls", "*.txt");
        // ```
        private Object _exec(Joe joe, Args args) {
            args.arityMin(1, "Console.exec(cmd, ...) or Console.exec(list)");
            var list = args.expandOrRemaining().remainderAsList().stream()
                .map(Objects::toString)
                .toList();

            // FIRST, build and start the process.
            Process process;
            try {
                process = new ProcessBuilder(list)
                    .directory(cwd.toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.PIPE)
                    .start();
            } catch (IOException ex) {
                throw new JoeError("IO Error on command: " +
                    ex.getMessage(), ex);
            }

            // NEXT, wait for it to conclude, and get its output.
            try {
                process.waitFor();
            } catch (InterruptedException ex) {
                throw new JoeError(
                    "Executing process interrupted by some thread: "
                    + ex.getMessage(), ex);
            }

            String output;

            try (var reader = process.inputReader()) {
                output = reader.lines().collect(Collectors.joining("\n"));
            } catch (IOException ex) {
                throw new JoeError("Error reading execution output: "
                    + ex.getMessage(), ex);
            }

            var code = process.exitValue();

            if (code == 0) {
                return output;
            } else {
                throw new JoeError("Execution failed with code " +
                    code + ":\n" + output);
            }
        }

        //**
        // @static exit
        // %args [code]
        // Exits the application with the given exit *code*, which defaults
        // to 0.
        private Object _exit(Joe joe, Args args) {
            args.arityRange(0, 1, "Console.exit([code])");
            int code = 0;
            if (args.size() == 1) {
                code = joe.toInteger(args.next());
            }
            System.exit(code);
            return null; // Make the compiler happy
        }

        //**
        // @static findInFolder
        // %args folder, [pattern]
        // %result list
        // Returns a list of paths of the entries in the given disk
        // *folder*, a [[joe.Path]] value relative to the
        // [[static:Console.pwd]]. If given, the *pattern* is
        // a glob-pattern, as used with [[method:joe.Path.matches]].
        // Only entries matching the pattern will be included.
        private Object _findInFolder(Joe joe, Args args) {
            args.arityRange(1, 2, "Console.findInFolder(folder, [pattern])");
            var folder = cwd.resolve(joe.toPath(args.next()));
            var pattern = args.hasNext()
                ? joe.toString(args.next())
                : null;

            if (pattern != null) {
                try (var stream = Files.newDirectoryStream(folder, pattern)) {
                    var list = new ListValue();
                    stream.forEach(p -> list.add(p.normalize()));
                    return list;
                } catch (Exception ex) {
                    throw new JoeError("Find failed: " + ex.getMessage(), ex);
                }
            } else {
                try (var stream = Files.newDirectoryStream(folder)) {
                    var list = new ListValue();
                    stream.forEach(p -> list.add(p.normalize()));
                    return list;
                } catch (Exception ex) {
                    throw new JoeError("Find failed: " + ex.getMessage(), ex);
                }
            }
        }

        //**
        // @static findInTree
        // %args root
        // %result list
        // Returns a [[FileTreeWalker]] for finding the
        // [[joe.Path|Paths]] in the file tree with the given *root* folder.
        // The *root* is relative to the [[static:Console.pwd]] path.
        private Object _findInTree(Joe joe, Args args) {
            args.arity(1, "Console.findInTree(root)");
            var root = cwd.resolve(joe.toPath(args.next()));
            return new FileTreeWalker(root);
        }

        //**
        // @static mkdir
        // %args path
        // Creates the directory given its path, including any required
        // parent directories.  If the path is relative, it is treated as
        // relative to the current working directory.
        private Object _mkdir(Joe joe, Args args) {
            args.arity(1, "Console.mkdir(path)");
            var path = toResolvedPath(joe, args.next());
            try {
                Files.createDirectories(path);
            } catch (IOException ex) {
                throw new JoeError(
                    "Could not create directory: " + ex.getMessage());
            }
            return null;
        }

        //**
        // @static pwd
        // %result Path
        // Returns the current working directory.
        private Object _pwd(Joe joe, Args args) {
            args.arity(0, "Console.pwd()");
            return cwd;
        }

        //**
        // @static read
        // %result String
        // Returns a string from standard input, or null at EOF.
        private Object _read(Joe joe, Args args) {
            args.arity(0, "Console.read()");
            if (inputReader == null) {
                inputReader = new BufferedReader(new InputStreamReader(System.in));
            }

            try {
                return inputReader.readLine();
            } catch (IOException ex) {
                throw new JoeError(
                    "Could not read from standard input: " + ex.getMessage());
            }
        }

        //**
        // @static writeFile
        // %args filePath, text
        // Writes the *text* as a file at the given *filePath*.
        private Object _writeFile(Joe joe, Args args) {
            args.arity(2, "Console.writeFile(filePath, text)");
            var filePath = toResolvedPath(joe, args.next());
            var text = joe.toString(args.next());
            try {
                Files.writeString(filePath, text);
            } catch (IOException ex) {
                throw new JoeError("Could not write file: " + ex.getMessage());
            }
            return null;
        }

        //**
        // @static readFile
        // %args filePath
        // %result String
        // Reads the contents of the file at the given *filePath* and
        // returns it as a string.
        private Object _readFile(Joe joe, Args args) {
            args.arity(1, "Console.readFile(filePath)");
            var filePath = toResolvedPath(joe, args.next());
            try {
                return Files.readString(filePath);
            } catch (IOException ex) {
                throw new JoeError("Could not write file: " + ex.getMessage());
            }
        }

        //**
        // @static readLines
        // %args filePath
        // %result List
        // Reads the contents of the file at the given *filePath* and
        // returns it as a list of line strings
        private Object _readLines(Joe joe, Args args) {
            args.arity(1, "Console.readLines(filePath)");
            var filePath = toResolvedPath(joe, args.next());
            var result = new ListValue();
            try {
                result.add(Files.readAllLines(filePath));
                return result;
            } catch (IOException ex) {
                throw new JoeError("Could not write file: " + ex.getMessage());
            }
        }
    }

    //---------------------------------------------------------------------
    // Helpers

    /**
     * Given an argument, converts it to a Path resolved against the
     * current working directory.
     * @param joe The interpreter
     * @param arg The argument
     * @return The resolved path
     * @throws JoeError if the argument is not a path.
     */
    public Path toResolvedPath(Joe joe, Object arg) {
        var path = joe.toPath(arg);
        return cwd.resolve(path).toAbsolutePath().normalize();
    }
}
