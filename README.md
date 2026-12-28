# Pascal Lexer and Syntax Checker

Collaborative 2023 CS316 coursework by **Sadman Saquib and Arooj Manzar**.
The Java lexer reads a Pascal-like input file, prints lexeme/token pairs, and
passes them to an experimental syntax checker.

## Features

- Case-insensitive recognition of Pascal reserved words.
- Identifiers, numeric text, punctuation, and single-/double-character operators.
- Basic declaration, assignment, arithmetic, bracket, and comment checks.
- Stack-based tracking for brackets and quotes.

## Build and run

Requires JDK 11 or newer. Run from the repository root; input is hardcoded to
`front.in` in the coursework implementation.

```sh
javac -encoding UTF-8 -d build src/Lex/Lexer.java src/Lex/SyntaxChecker.java
java -cp build Lex.Lexer
```

The included synthetic input demonstrates tokenization, a variable declaration,
and an assignment. Edit `front.in` to try another input.

## Scope and export restorations

This is an experimental checker for selected patterns, not a complete Pascal
parser or compiler. Some token categories used by the checker do not match
those emitted by the lexer, so even valid Pascal may receive invalid-statement
messages. Quotes, conditions, and control flow need further work; there is no
AST, code generation, or execution.

Small export fixes prevent a trailing-whitespace EOF loop, compare the EOF
token by value, advance past a closing comment token, and guard a few index
bounds. The original grammar design and coauthor attribution are preserved.
The student identifier was omitted. See [source notes](SOURCE_NOTES.md).
