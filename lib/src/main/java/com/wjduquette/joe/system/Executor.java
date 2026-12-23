package com.wjduquette.joe.system;

import com.wjduquette.joe.JoeError;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Executor is a wrapper for {@link ProcessBuilder} that provides the
 * native API type for the Joe {@code System.execute()} method. The intent
 * is that this type will start simple and grow to handle whatever use cases
 * we need.
 */
public class Executor {
    //-------------------------------------------------------------------------
    // Instance Variables

    // The process builder
    private final ProcessBuilder builder = new ProcessBuilder();

    // The command to execute
    private List<String> command = null;

    // The standard input text for the process.
    private String input = null;

    // Whether to keep standard error separate or not.
    private boolean mergeStandardError = false;

    // Whether to throw an error on a non-zero exit code.
    private boolean throwOnNonZero = true;

    // The output data
    private String standardOutput = null;
    private String standardError = null;
    private int exitCode = -1;

    //-------------------------------------------------------------------------
    // Constructor

    /**
     * Creates an executor
     */
    public Executor() {
        // nothing to do
    }

    //-------------------------------------------------------------------------
    // Configuration API

    /**
     * Sets the process's command given a list of command tokens.
     * @param command The list
     * @return this
     */
    public Executor command(List<String> command) {
        this.command = new ArrayList<>(command);
        return this;
    }

    /**
     * Sets the process's current working directory to the given folder.
     * @param path The path
     * @return this
     */
    public Executor folder(Path path) {
        builder.directory(path.toFile());
        return this;
    }

    /**
     * Provides input to write to the executing process's standard input.
     * @param text The input text
     * @return this
     */
    public Executor input(String text) {
        this.input = text;
        return this;
    }

    /**
     * By default, messages written to the standard error stream are
     * kept separate. Use this method to merge standard error
     * in with the standard output.
     * @param flag true or false
     * @return this
     */
    public Executor mergeStandardError(boolean flag) {
        this.mergeStandardError = flag;
        return this;
    }

    /**
     * By default, the Executor expects the client to check the process's
     * exit code to determine success. If this is set to true, the Executor
     * will automatically throw an error if the exit code is not 0.
     * @param flag true or false
     * @return this
     */
    public Executor throwOnNonZero(boolean flag) {
        this.throwOnNonZero = flag;
        return this;
    }

    //-------------------------------------------------------------------------
    // Execution

    /**
     * Executes the process given the parameters.
     * Clients can query the exit code and outputs afterward.
     * @return this
     * @throws JoeError on I/O error while starting the process.
     * @throws JoeError on non-zero exit code if {@code throwOnNonZero}
     */
    public Executor run() {
        // FIRST, clear results.
        standardError = null;
        standardOutput = null;
        exitCode = -1;

        if (command == null) {
            throw new JoeError("Executor has no command to execute.");
        }

        Process process;
        try {
            // Start the process.
            process = builder.command(command)
                .redirectErrorStream(mergeStandardError)
                .start();

            // Provide input, if given.
            if (input != null) {
                try (var writer = process.outputWriter()) {
                    writer.append(input);
                }
            }

            // Wait for execution to finish.
            process.waitFor();

            // Get standard output.
            try (var reader = process.inputReader()) {
                standardOutput = reader.lines()
                    .collect(Collectors.joining("\n"));
            } catch (IOException ex) {
                throw new JoeError("I/O error reading standard output: " +
                    ex.getMessage(), ex);
            }

            // Get standard error, if need be.
            if (!mergeStandardError) {
                try (var reader = process.errorReader()) {
                    standardError = reader.lines()
                        .collect(Collectors.joining("\n"));
                } catch (IOException ex) {
                    throw new JoeError("I/O error reading standard error: " +
                        ex.getMessage(), ex);
                }
            }

            exitCode = process.exitValue();

            if (exitCode != 0 && throwOnNonZero) {
                throw new JoeError("Execution failed with exit code = " +
                    exitCode + ".");
            }

            return this;
        } catch (InterruptedException ex) {
            throw new JoeError(
                "Executing process interrupted by some thread: "
                + ex.getMessage(), ex);
        } catch (IOException ex) {
            throw new JoeError("I/O error during execution: " +
                ex.getMessage(), ex);
        }
    }

    /**
     * Gets the standard output, or null if no standard output was successfully
     * read.
     * @return the output or null
     */
    public String getStandardOutput() {
        return standardOutput;
    }

    /**
     * Gets the standard error text, or null if no error output was successfully
     * read.
     * @return the error text or null
     */
    public String getStandardError() {
        return standardError;
    }

    /**
     * Gets the exit code.
     * @return the exit code.
     */
    public int getExitCode() {
        return exitCode;
    }
}
