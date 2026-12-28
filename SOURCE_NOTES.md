# Implementation notes

Developed by Sadman Saquib and Arooj Manzar for CS316 Pascal Project Part 2.

The lexer and syntax checker use separate token rules. Some categories used by
the checker do not match the lexer's output, particularly for quotes and control
flow, so valid Pascal statements can still receive an invalid-statement message.

Maintenance fixes address EOF handling, string-value comparison, comment
termination, and several index bounds. The project currently produces tokens
and syntax messages; it does not generate or execute code.
