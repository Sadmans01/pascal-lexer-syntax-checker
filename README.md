# Pascal Lexer and Syntax Checker

A Java project that breaks Pascal-style source code into tokens and checks
selected syntax patterns. It demonstrates lexical analysis, token mapping,
and stack-based bracket tracking.

Built for CS316 in 2023 with **Arooj Manzar**.

## Features

- Recognizes Pascal keywords without case sensitivity.
- Identifies names, numeric text, punctuation, and operators.
- Prints each lexeme alongside its token type.
- Checks basic variable declarations, assignments, arithmetic, and comments.
- Uses stacks to track brackets and quotes.

## Build and run

Requires JDK 11 or newer. Run these commands from the project root:

```sh
javac -encoding UTF-8 -d build src/Lex/Lexer.java src/Lex/SyntaxChecker.java
java -cp build Lex.Lexer
```

The program reads `front.in`. Replace its contents to try a different input.
The included example contains a variable declaration and assignment:

```pascal
program Demo;
var amount: integer;
begin
amount := 2;
end.
```

The syntax checker covers a subset of Pascal. Some checks for quotes and control
flow are incomplete; see [implementation notes](SOURCE_NOTES.md).

## Sample token output

An excerpt from the included input:

```text
program          -> RESERVED
Demo             -> IDENTIFIER
;                -> SEMICOLON_OP
var              -> RESERVED
amount           -> IDENTIFIER
:                -> COLON_SYM
integer          -> IDENTIFIER
```

Syntax messages follow the token listing.
