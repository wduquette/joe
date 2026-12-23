package com.wjduquette.joe.system;

import com.wjduquette.joe.Args;
import com.wjduquette.joe.Joe;
import com.wjduquette.joe.ProxyType;

import java.util.Objects;

/**
 * The type proxy for {@link Executor} values.
 */
public class ExecutorType extends ProxyType<Executor> {
    //-------------------------------------------------------------------------
    // Constructor

    /**
     * Creates an instance of the proxy.
     */
    public ExecutorType() {
        super("Executor");

        //**
        // @package joe.system
        // @type Executor
        // An `Executor` is an API tool for executing an external process with
        // a variety of configuration options and process outputs.
        //
        // ## Example
        //
        // ```joe
        // var exec = Executor("myCommand", "arg")
        //     .input(myStandardInputText)
        //     .run();
        //
        // println(exec.getExitCode());
        // println(exec.getStandardOutput());
        // println(exec.getStandardError());
        // ```
        proxies(Executor.class);

        initializer(this::_initializer);

        method("command",             this::_command);
        method("folder",              this::_folder);
        method("getExitCode",         this::_getExitCode);
        method("getStandardError",    this::_getStandardError);
        method("getStandardOutput",   this::_getStandardOutput);
        method("input",               this::_input);
        method("isOK",                this::_isOK);
        method("mergeStandardError",  this::_mergeStandardError);
        method("run",                 this::_run);
        method("throwOnNonZero",      this::_throwOnNonZero);
    }

    //-------------------------------------------------------------------------
    // Initializer implementation

    //**
    // @init
    // Creates an `Executor`.
    private Object _initializer(Joe joe, Args args) {
        return new Executor();
    }

    //-------------------------------------------------------------------------
    // Method Implementations

    //**
    // @method command
    // %args cmd, ...
    // %args list
    // Sets the executor's command.
    //
    // The command may be passed as a command plus individual
    // arguments or as a list of the command and its arguments.
    private Object _command(Executor exec, Joe joe, Args args) {
        args.arityMin(1, "command(cmd, ...) or command(list)");
        var list = args.expandOrRemaining().remainderAsList().stream()
            .map(Objects::toString)
            .toList();
        return exec.command(list);
    }

    //**
    // @method folder
    // %args folder
    // %result this
    // Provides the [[joe.Path]] of the *folder* in which to execute the
    // command. If not provided, the folder defaults to the Java application's
    // current working directory.
    private Object _folder(Executor exec, Joe joe, Args args) {
        args.arity(1, "folder(folder)");
        return exec.folder(joe.toPath(args.next()));
    }

    //**
    // @method getExitCode
    // %result joe.Number
    // Returns the process's exit code. If the process halted with some
    // Java error, and hence without completion, this will return -1; otherwise
    // it will return the process's own exit code.
    private Object _getExitCode(Executor exec, Joe joe, Args args) {
        args.arity(0, "getExitCode()");
        return exec.getExitCode();
    }

    //**
    // @method input
    // %args text
    // %result this
    // Provides *text* to be written to the executed process's standard input.
    private Object _input(Executor exec, Joe joe, Args args) {
        args.arity(1, "input(text)");
        return exec.input(joe.toString(args.next()));
    }

    //**
    // @method isOK
    // %result joe.Boolean
    // Returns true if the process executed to completion with a 0 exit code
    // and false otherwise.
    private Object _isOK(Executor exec, Joe joe, Args args) {
        args.arity(0, "isOK()");
        return exec.getExitCode() == 0;
    }

    //**
    // @method mergeStandardError
    // %args [flag]
    // %result this
    // If *flag* is true or omitted, causes the `Executor` to merge the
    // process's standard error output in with its normal output.
    private Object _mergeStandardError(Executor exec, Joe joe, Args args) {
        args.arityRange(0, 1, "mergeStandardError([flag])");
        return exec.mergeStandardError(
            !args.hasNext() || joe.toBoolean(args.next()));
    }

    //**
    // @method run
    // %result this
    // Executes the process, throwing an error on any unexpected I/O error
    // that arises during the execution, and on non-zero exit code if
    // [[method:Executor.throwOnNonZero]]. The process runs to completion,
    // after which the `Executor` can be queried for the process's various
    // outputs.
    private Object _run(Executor exec, Joe joe, Args args) {
        args.arity(0, "run()");
        return exec.run();
    }

    //**
    // @method getStandardError
    // %result joe.String
    // Returns the process's standard error output, or null if the
    // process terminated with a Java error or
    // [[method:Executor.mergeStandardError]].
    private Object _getStandardError(Executor exec, Joe joe, Args args) {
        args.arity(0, "getStandardError()");
        return exec.getStandardError();
    }


    //**
    // @method getStandardOutput
    // %result joe.String
    // Returns the process's standard output, or null if the
    // process terminated with a Java error.
    private Object _getStandardOutput(Executor exec, Joe joe, Args args) {
        args.arity(0, "getStandardOutput()");
        return exec.getStandardOutput();
    }

    //**
    // @method throwOnNonZero
    // %args [flag]
    // %result this
    // If *flag* is true or omitted, causes the `Executor` to throw an on
    // error if the process's exit code is non-zero.
    private Object _throwOnNonZero(Executor exec, Joe joe, Args args) {
        args.arityRange(0, 1, "throwOnNonZero([flag])");
        return exec.throwOnNonZero(
            !args.hasNext() || joe.toBoolean(args.next()));
    }
}
