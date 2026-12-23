# Change Log

## Changes in 1.0.0 (pending)

The next release will probably be Joe v1.0.0.

- Bug fixes
  - Fixed the `bin/*` launcher scripts to properly handle arguments containing
    whitespace.
  - `joe.system.System.readLines()` no longer returns a list containing 
    a second list.
  - `joe.text.TextBuilder.println()` now prints a newline if the argument
    is omitted.
- Standard Library
  - Added [[method:joe.String.find]] and [[method:joe.String.matchesGlob]] 
    to [[joe.String]].
  - Added [[method:joe.Path.matches]] to [[joe.Path]].
  - Renamed the `joe.console` package to [[joe.system]] and the 
    `joe.console.Console` singleton to [[joe.system.System]].
  - Added [[joe.system.FileTreeWalker]], a fluent API object returned by
    [[static:joe.system.System.findInTree]].
  - Added [[joe.system.Executor]].
  - Added numerous methods to [[joe.system.System]]:
      - `delete()`, `execute()`, `exists()`, `findInFolder()`, `findInTree()`,
        `isFile()`, `isFolder()`, `run()`.

## Changes in 0.9.0 (15 August 2026)

Most changes in this release involve the experimental `joe.win` package
and the Nero language, and have been driven by use in applications and
scripts.

- Fixed bug: scripted class `toString()` methods corrupted the call stack.
  - Error existed since Joe v0.5.0. 
  - When a class or record instance has a scripted `toString()` method, it
    can be called implicitly by `Joe::stringify`, e.g., by the expression
    `"Instance: " + myInstance`.
  - In the Clark engine this corrupted the call stack so that execution 
    terminated early and mysteriously.
  - The corruption has been fixed, and such methods work properly.
- Joe Language
  - Restored `@` as the property reference operator in instance
      methods, replacing `.`, which proved to be highly confusing in practice.
  - `{:}` is no longer a valid map pattern.
    - It looks like it should match the empty map only, but to be consistent
      with other map patterns it matches any map.  This is confusing, and there
      are better ways to check for empty maps.
- Nero Language
    - Facts are now simply ordered or unordered.
    - Named atoms used in axioms and rule heads can create ordered facts
      if the relation has been `define`'d to be ordered.
    - Added the `mapsTo/f,a,b` built-in predicate.
    - Nero variables can have default values, with certain restrictions.
    - The `define relation/arity;` syntax now defines an ordered relation with
      field names `a`, `b`, `c`, ...; the arity must be from 1 to 9.
    - Replaced `member/index, collection` with `has/collection, index`.  It's
      shorter and reads better.
    - Replaced `indexedMember/index,item,collection` and 
      `keyedMember/index,item,collection` with `at/collection,key,item`.
    - Added `size/collection,number`. 
- Library
    - Java API
      - Added `JoeRunner` to make it easier to write domain-specific `joe run`
        applications.
      - Added `TestRunner` to make it easier to write domain-specific `joe test`
        applications.
      - Added option-parsing tools to the `Tool` framework.
  - Nero API
    - Simplified the `Fact`, `Schema`, and `Shape` classes. 
    - Revamped the Java `Nero` and `NeroDatabase` APIs
    - Revamped the Joe `Fact` and `RuleSet` APIs, and replaced the
      `FactBase` API with a new `Database` API.
    - Added many additional aggregation functions and built-in predicates.
  - Joe API
    - `joe` Package
      - Added `Joe.engine()` and `Joe.version()`. 
    - New `joe.text` Package
      - Includes `TextTable`, `TextCanvas`, and `TextGrid` types.
    - Experimental `joe.win` Package
      - Enhancements and cleanup
- Tools
  - Extended `joe doc` to process standalone Markdown files, translating
    JoeDoc links and inserting content from the scanned JoeDoc comments.
      - JoeDoc link mnemonics are now more readable.


## Changes in 0.8.0 (30 August 2025)

- Joe Language
  - Added set literals, `{#a, #b, #c}`.
    - `{}` now denotes an empty set, not an empty map.
    - `{:}` now denotes an empty map.
  - Replaced `@` with `.` as the property reference operator in instance 
    methods.
- Nero Language
  - Fixed bug: Nero now parses negative numbers correctly.
  - Extended Nero, which now includes:
    - Collection literals, for use in rule heads and axioms
    - Destructuring pattern terms, for use in body atoms.
    - Built-in predicates for disaggregating collections into individual
      facts.
    - Aggregation functions for accumulating statistics and aggregating
      individual values into collections.
    - Schema declarations and update syntax for updating schemas in place.
    - Improved APIs for working with Nero from Joe and Java code.
- Standard Library
  - Added `Fact::get`
  - Revised the `joe.test` API for simplicity and for more legible and 
    informative failure messages.
- Tools
  - Split out the `joe nero` tool into a standalone `nero` application so that
    it has some room to spread out.

## Changes in 0.7.0 (19 July 2025)

- Internals
  - Replaced the Bert byte-code engine and its single-pass compiler with the
    Clark byte-code engine, which shares a parser and scanner with the Walker
    engine.  This will make Joe easier to evolve.
- Language
  - [Nero Datalog](nero/nero.md)
    - Nero is Joe's implementation of the Datalog query language.
    - Nero can be used as a standalone language via the `joe nero` tool, or
      embedded in scripts to perform queries or translations of scripted input
      data.
    - See also the `Fact`, `RuleSet`, and `FactBase` types.
  - [Pattern-Matching](patterns.md) Changes
    - Merged `let`'s capability into `var`, and removed `let`.
      - `var` can now do destructuring binds while still handling simple variable
        declarations efficiently.
    - `foreach` can now do a destructuring bind on each item in the collection.
    - Replaced `if let` with a new `~` comparison operator.  
      - `~` checks whether a Joe value matches a Joe pattern, binding any 
        pattern variables in the current scope and returning true or false.
    - Replaced the "instance" pattern syntax with the friendlier "named-field"
      pattern syntax.
    - "record" pattern syntax is now called "ordered-field" pattern syntax, as
      we now have non-record-types with ordered fields.
    - Both "named-field" and "ordered-field" patterns can match the `Fact` 
      objects produced by Nero rule sets.
    - The new "type-name" pattern will match a value's type by name.
    - Map patterns can no longer match class and record instances.
    - In patterns, keyword constants will now also match Java enum values that
      have the same name, disregarding case.
- Library
  - Added the `RuleSet` type, an embedded Nero rule set
  - Added the `Fact` type, a Nero fact
  - Added the `FactBase` type, an in-memory database of Nero facts.
  - Added new methods to a variety of types.
    - `Joe`: `isFact`, `toFact`
    - `List`: `find`
    - `Set`: `filter`, `map`, `sorted`
- Extensibility
  - Simplified implementation of proxy types for native record types.
    - Any `ProxyType` can now easily define read-only fields for its proxied
      values.
- Tools
  - Revised `joe dump` to output one or all of the following:
    - The script's byte-code (the default)
    - The script's Abstract Syntax Tree (AST)
    - The script's legacy Bert byte-code
  - Revised the AST dump format for readability and easy maintenance.
  - `joe doc` can now document a type's visible fields via the
    `@field` entity.

## Changes in 0.6.0 (28 March 2025) 

- Language
  - Lists may now be created with list literal syntax, e.g., 
    `[1, 2, 3]`.
    - List items may be any arbitrary expression.
  - Maps may now be created with map literal syntax, e.g., 
    `{#a: 1, #b: 2, #c: 3}`.
    - Map keys and values may be any arbitrary expressions.
  - Both lists and maps may now be accessed using array notation, e.g.,
    `var x = myList[i]`.
    - Array notation is sugar for the `List` `get` and `set` methods, and
      for the `Map` `get` and `put` methods.
  - Added the `let` statement, which performs destructuring binds using
    [pattern matching](patterns.md).
  - Added scripted [`record` types](records.md).
  - Added the `if let` statement, which performs conditional destructuring
    binds.
  - Added the `match` statement, which matches a target value against a 
    number of case patterns and executes the selected statement.
- Internals/Embedding/Extending
  - Refactored the names of Joe's type-related interfaces and Java classes
    for clarity.
  - Added infrastructure for creating Joe bindings for Java `record` types
    See `CatchResult` for an example.
    - The infrastructure can also be used with non-`record` types that should
      look like records at the script level, i.e., should have an immutable
      ordered list of immutable fields.
    - Added `JoeType::isRecordType` to support this infrastructure.
- Standard Library
  - Added the [[joe.Type]] type as the root of the 
    Joe type system.
  - Added the [[joe.Joe]] type as the host of Joe's
    introspection (aka reflection) API.  Also, moved several global functions
    to be static methods of `Joe`:
    - `Joe.compare()`
    - `Joe.currentTimeMillis()` (replacing the global `millis()` function)
    - `Joe.stringify()`
  - Added better support for opaque types.
    - Values of opaque types are now provided with an _ad hoc_ proxy that 
      provides a `toString()` method.
    - `Joe.typeOf(opaqueValue).name()` is the `Class::getName` value for the 
      Java type.
  - Added the `CatchResult` type as the result of the `catch()` method,
    replacing the `Tuple` type.
  - Deleted the `Tuple` type, as it now seems ill-conceived.

## Changes in 0.5.0 

- Language
  - A default `toString()`  method is defined automatically for instances of 
    Joe classes.
    - And can be overridden by the class declaration.
    - It is always the case that `stringify(instance) == instance.toString()` 
      for instances of Joe classes.
  - Greatly improved `JoeError`'s stack trace output.  It now includes, for
    each stack level,
    - Complete function signatures, where available
    - Source file and line number, where available

- Bert Byte-code Engine
  - Added `BertEngine`, a byte-code execution engine, following
    Nystrom's `clox` design in Java.
  - `BertEngine` and `WalkerEngine` both implement the entire Joe language
    and support the entire Joe standard library, as verified by the 
    Joe test suites.
  - `BertEngine` is now enabled by default.
  - The `WalkerEngine` can enabled by the `-w` option on relevant `joe` tools.

- Extending/Embedding API
  - Added `Joe::isComplete`.
  - It is now possible to create bindings for native types that can be extended
    by scripted classes. 

- Library
  - Experimental `joe.win` Package
    - Added JavaFX widgets: `Menu`, `MenuBar`, `MenuItem`, `Separator`, 
      `Tab`, `TabPane`, `ListView`, `SplitPane`, `GridPane`
    - Added JavaFX enums: `Orientation`, `Side`

- Bugs fixed
  - Test script `print`/`println` output is now hidden unless `joe test` is
    run with the `--verbose` option.

## Changes in 0.4.0 

- Language
  - Added the `@` operator.
    - In class methods, `@name` is identical to `this.name`.

- Extending/Embedding API
  - It is now possible to define native types that more fully resemble 
    Joe classes and instances, e.g., the new `TextBuilder`.
    - Instances of `TextBuilder` have data fields, just like Joe class
      instances.
    - `TextBuilder` can be extended by Joe classes.
  - Moved the arity checking methods (e.g., `Joe.exactArity()`) from
    `Joe` to `Args`.

- Library
  - Added experimental `joe.win` package for creating JavaFX GUIs in Joe.
    - Optional package.
    - Loaded (with `joe.console`) by new `joe win` tool.
    - Widgets
      - `Node`, `Region`
      - `Pane`, `StackPane`, `VBox`, `HBox`
      - `Control`, `Label`, `Button`
  - Added `EnumProxy<E>` for implementing bindings to Java enums.
  - Added `Tuple` type, as a tuple return type for functions.
    - The standard `catch()` function now returns a `Tuple` rather than a
      `Pair`.
    - Removed `Pair`.
  - Replaced the `StringBuilder` type with the new `TextBuilder` type,
    which is a native type that can be subclassed by Joe classes.

- Tools
  - Experimental `joe win` tool
  - `joe doc`
    - Added `@enum` entity for documenting enum types.
    - Added `@mixin` entity for documentation to be included into
      multiple `@type` entities
  - `joe test`
    - Added `assertTrue`, `assertFalse`, `assertError`, and `skip` functions.
  - `joe version`
    - New tool, outputs the Joe version and build date.
     
- Miscellaneous
  - Removed `Joe::codify`.
  - Removed the various flavors of `Joe::recodify`.
  - Added Ant `build.xml` for building releases.

  
## Changes in 0.3.0 (2024-10-11)

- Language
  - Numeric literals
    - Can be entered using scientific notation, e.g., `12.34e56`
    - Can be entered as hex literals, e.g., `0x12FF`.
    - See [Types and Values: Numbers](types.md#numbers).
  
  - Text blocks
    - Normal strings can no longer contain unescaped newlines.
    - Joe now has Java-like text blocks, enclosed in `"""` pairs.
    - See [Types and Values: Strings](types.md#strings).
  
  - Raw string literals
    - Raw string literals are entered using single quotes rather than 
      double quotes.  Within a raw string literal the backslash character
      has no special meaning.
    - Raw text blocks are entered using `'''` rather than `"""`.

  - Operators
    - Added the `in` and `ni` [membership operators](operators.md#membership-operators).
    - Added the `+=`, `-=`, `*=`, and `/=` assignment operators, with
      their usual semantics.
    - Added the `++` and `--` operators, with their usual semantics.
  
  - Statements
    - Added the [`switch` statement](statements.md#switch-statements).
     
- Library
  - A value type's type proxy can now inherit methods from the value type's
    supertype's type proxy.
  - Added the [`Map`](library/type.joe.Map.md) type.
  - Added the [`Set`](library/type.joe.Set.md) type.
  - Added the [`AssertError`](library/type.joe.AssertError.md) type, which
    explicitly extends the [`Error`](library/type.joe.Error.md) type.
  - Added the [`StringBuilder`](library/type.joe.StringBuilder.md) type.
  - Added the optional [`joe.console`](library/pkg.joe.console.md) package,
    for use by scripts invoked by the command line, including the 
    [`Path`](library/type.joe.console.Path.md) type.
  - Implemented the `String.format()` method for formatting strings based on
    a format string, mostly mirroring Java's method of the same name. See 
    [String Formatting](library/type.joe.String.md#topic.formatting) for
    details.
  - Added `printf()` to the [Standard Library](library/pkg.joe.md).
  - Added a `printf()` method to the 
    [`StringBuilder`](library/type.joe.StringBuilder.md) type.

- `joe run` Tool
  - Installs the [`joe.console`](library/pkg.joe.console.md) package.
   
- `joe repl` Tool
  - Installs the [`joe.console`](library/pkg.joe.console.md) package.

- `joe doc` Tool
  - A `@type`'s doc comment can now reference the type's supertype using
    the `@extends` metadata tag.
  - `@package` and `@type` documentation can include additional topic sections
    at the bottom of their documentation pages using the new `@packageTopic`
    and `@typeTopic` entries.

- Documentation
  - Added the relevant documentation for all changes list above.
  - Added the topics "Stringification" and "Iterability" to the
    [Registered Types](extending/registered_types.md) section.

- Bug fixes
  - Fixed broken `println()` function.

## Changes in 0.2.0 (2024-09-27)

Joe 0.2.0 extends Joe on every axis.

- Documentation
  - Added this User's Guide
  
- Language
  - Added `assert` statement
  - Removed `print` statement (replaced with `println()`, etc.)
  - `+` will do string concatenation provided that at least one operand is
    a string.
  - Added `Keyword` values: `#abc` is an interned constant.
  - Added the ternary operator `? :`.
  - Joe `class` declarations may now include `static method` declarations
    and `static {...}` initializer blocks.  Static methods and variables are 
    always referenced by the class name, as in Java.
  - Joe functions and methods can now accept a variable length argument list 
    by defining an `args` parameter as the last parameter in the list.  `args`
    will be a list containing any excess values.
  - Added lambda functions, e.g., `\x -> x*x` or `\x -> { return x*x; }`.
  - Added `throw` statement.
  - Added `break` and `continue` statements.
  - Added `foreach` statement.
  - `JoeError` exceptions now include a script-level stack trace, populated as
    the stack is unwound.
  
- Library
  - Added `catch()` function
  - Added `compare()` function
  - Added `println()`, `print()` functions
  - Added `Error` proxy (for `JoeError` and its subclasses)
  - Added `Keyword` Java type, with proxy
  - Added `List` Java type, with proxy
  - Added `Number` proxy (all numbers are Java `Doubles`)
  - Added `Pair` Java type, with proxy
  - Added `String` proxy
    
- Embedding API
  - Cleaned up top-level error handling
  - Added `Joe::installScriptResource`
  - Added `TypeProxy<V>`, a class that defines a binding for native Java
    type `V`.  A `TypeProxy` can provide
    - Instance methods and an initializer for type V
      - E.g., a `String`'s `length()` method.
    - Static methods and constants
      - E.g., `Double.PI`, `Double.abs()`.
  - Added notion of a `JoePackage`, which defines some number of global
    functions and type proxies.
  - All script-level output now goes through `Joe::setOutputHandler`,
    which defaults to writing to `System.out`.
    - The methods `Joe::println` and `Joe::print` can be used from 
      Java bindings.

- Tools
  - Added `joe test`, a test runner for Joe-level test scripts, with a aPackage
    of assertion checkers.
  - Added `joe doc`, a tool var producing Joe API documentation from 
    scanned "JoeDoc" comments.  (See the 
    [Library API](library.md) for examples of `joe doc` output.)

- Development
  - Added `joe/tests`, the script-level Joe test suite.

- Misc
  - Added LICENSE and CONTRIBUTING.md

## Joe 0.1.0 (2024/09/01)

Joe 0.1.0 is a complete implementation of JLox, with the following changes:

- Syntax
    - `null` replaces `nil`.
    - `&&` replaces `and`.
    - `||` replaces `or`.
    - Strings can include the standard string escapes, which are converted into the usual characters.
        - '\\\\', `\t`, `\b`, `\n`, `\r`, `\f`, `\"`
    - `function` replaces `fun` as the function definition keyword.
    - `method` is added as the method definition keyword.
    - The `extends` keyword replaces `<` in `class Sub extends Super {...}`.
- Semantics
    - The `<`, `<=`, `>`, and `>=` operators can compare strings.
    - A function with no `return` returns the value of the last statement in the
      block (which is usually null).
    - An expression statement yields the value of the expression.
    - Thus, running a script returns a value.
- Embedding API
    - The `Joe` engine is separated from the `App` application, so that a client
      can create `Joe` instances as needed.
        - The embedding API is still mostly non-existent.
- Tools
    - The `App` includes "tool" infrastructure, and supports two tools, accessed
      as `joe run` and `joe repl`.
        - The intent is that a client project can reuse the underlying tools in its
          own application if desired.
        - `joe repl` outputs the value of each statement; other than that, the
          two tools are more or less as described in *Crafting Interpreters*.

