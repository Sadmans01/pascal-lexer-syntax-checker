package Lex;

import java.util.List;
import java.util.Stack;

public class SyntaxChecker {

  // Stack for keeping track of brackets
  private Stack<String> bracketStack = new Stack<String>();

  // Stack for keeping track of quotes
  private Stack<String> quoteStack = new Stack<String>();

  public SyntaxChecker() {
  }

  public void checkSyntax(List<String> lexemeList, List<String> tokenList) {
    String[] tokenArray = tokenList.toArray(String[]::new);
    String[] lexemeArray = lexemeList.toArray(String[]::new);

    for (int i = 0; i < tokenList.size();) {

      String token = tokenList.get(i);
      int currentIndex = i;
      switch (token) {
        // Check for comments
        case "LCOMM_SYM":
          i = checkComment(tokenArray, i);
          break;

        // Check for all brackets
        case "LPAREN_OP":
        case "RPAREN_OP":
        case "LBRAC_OP":
        case "RBRAC_OP":
        case "LCURL_OP":
        case "RCURL_OP":
          i = checkBrackets(tokenArray, i);
          break;

        // Check for all quotes
        case "BTICK_OP":
        case "QUOTE_OP":
        case "SQUOTE_OP":
        case "LDQUOTE_OP":
        case "RDQUOTE_OP":
          i = checkQuotes(tokenArray, i);
          break;

        // Check variable assignment or variable arithmetic
        case "IDENTIFIER":
          i = checkAssignment(tokenArray, i);
          break;

        case "RESERVED":
          String lexeme = lexemeList.get(i);
          switch (lexeme.toLowerCase()) {
            // Check for variable declaration
            case "var":
              i = checkVariableDeclaration(tokenArray, i);
              break;
            case "if":
              checkIf(tokenArray, i);
              i += 2;
              break;
            case "while":
              checkWhile(tokenArray, i);
              i += 2;
              break;
            case "for":
              checkFor(tokenArray, i);
              i += 6;
              break;
            case "program":
              i = checkProgramStart(tokenArray, i);
              break;
            default:
              checkReserved(tokenArray, i);
              i += 1;
              break;
          }
          break;
        case "MUL_OP":
        case "DIV_OP":
        case "ADD_OP":
        case "SUB_OP":
          checkArithmetic(tokenArray, i);
          i += 2;
          break;
        case "EQUAL_OP":
        case "NOT_EQUAL_OP":
        case "GREATER_OP":
        case "LESS_OP":
        case "GREATER_EQUAL_OP":
        case "LESS_EQUAL_OP":
        case "AND_OP":
        case "OR_OP":
          checkBoolean(tokenArray, i);
          i += 2;
          break;
        default:
          i++;
          break;
      }
      printProcessedPart(lexemeArray, currentIndex, i - 1);
    }

  }

  private int checkComment(String[] tokens, int index) {
    // Check for comments: LCOMM_SYM RCOMM_SYM

    int startIndex = index;

    while (index < tokens.length && !tokens[index].equals("RCOMM_SYM")) {
      index++;
    }

    if (index < tokens.length) {
      System.out.println("Valid comment");
    } else {
      System.out.println("Invalid comment");
    }

    return Math.min(index + 1, tokens.length);
  }

  private int checkBrackets(String[] tokens, int index) {
    // Track opening brakcets
    if (tokens[index].equals("LPAREN_OP") || tokens[index].equals("LBRAC_OP") || tokens[index].equals("LCURL_OP")) {
      bracketStack.push(tokens[index]);
    } else {
      // Check for closing brackets
      if (tokens[index].equals("RPAREN_OP") || tokens[index].equals("RBRAC_OP") || tokens[index].equals("RCURL_OP")) {
        if (bracketStack.isEmpty()) {
          System.out.println("Invalid bracket");
        } else {
          String bracket = bracketStack.pop();
          if (bracket.equals("LPAREN_OP") && tokens[index].equals("RPAREN_OP")) {
            System.out.println("Valid parentheses");
          } else if (bracket.equals("LBRAC_OP") && tokens[index].equals("RBRAC_OP")) {
            System.out.println("Valid brackets");
          } else if (bracket.equals("LCURL_OP") && tokens[index].equals("RCURL_OP")) {
            System.out.println("Valid curly braces");
          } else {
            System.out.println("Invalid bracket");
          }
        }

      }
    }

    return index + 1;
  }

  private int checkQuotes(String[] tokens, int index) {
    // Track opening quotes
    if (tokens[index].equals("BTICK_OP") || tokens[index].equals("QUOTE_OP") || tokens[index].equals("SQUOTE_OP")
        || tokens[index].equals("LDQUOTE_OP")) {
      quoteStack.push(tokens[index]);
    } else {
      // Check for closing quotes
      if (tokens[index].equals("BTICK_OP") || tokens[index].equals("QUOTE_OP") || tokens[index].equals("SQUOTE_OP")
          || tokens[index].equals("RDQUOTE_OP")) {
        if (quoteStack.isEmpty()) {
          System.out.println("Invalid quote");
        }
        String quote = quoteStack.pop();
        if (quote.equals("BTICK_OP") && tokens[index].equals("BTICK_OP")) {
          System.out.println("Valid backtick");
        } else if (quote.equals("QUOTE_OP") && tokens[index].equals("QUOTE_OP")) {
          System.out.println("Valid double quote");
        } else if (quote.equals("SQUOTE_OP") && tokens[index].equals("SQUOTE_OP")) {
          System.out.println("Valid single quote");
        } else if (quote.equals("LDQUOTE_OP") && tokens[index].equals("RDQUOTE_OP")) {
          System.out.println("Valid left double quote");
        } else {
          System.out.println("Invalid quote");
        }
      }
    }
    return index + 1;
  }

  private int checkVariableDeclaration(String[] tokens, int index) {
    // Check for variable declaration:
    // RESERVED IDENTIFIER COLON_SYM IDENTIFIER SEMICOLON_OP
    // RESERVED IDENTIFIER COLON_SYM IDENTIFIER ASSIGN_OP VARIABLE SEMICOLON_OP
    if (index + 4 < tokens.length && tokens[index + 1].equals("IDENTIFIER") && tokens[index + 2].equals("COLON_SYM")
        && tokens[index + 3].equals("IDENTIFIER") && tokens[index + 4].equals("SEMICOLON_OP")) {
      System.out.println("Valid variable declaration");
      return index + 5;
    } else if (index + 6 < tokens.length && tokens[index + 1].equals("IDENTIFIER")
        && tokens[index + 2].equals("COLON_SYM")
        && tokens[index + 3].equals("IDENTIFIER") && tokens[index + 4].equals("ASSIGN_OP")
        && tokens[index + 5].equals("IDENTIFIER") && tokens[index + 6].equals("SEMICOLON_OP")) {
      System.out.println("Valid variable declaration");
      return index + 7;
    } else {
      System.out.println("Invalid variable declaration");
      return index + 1;
    }
  }

  private int checkProgramStart(String[] tokens, int index) {
    // Check for program: RESERVED VARIABLE SEMICOLON_OP
    if (index + 2 < tokens.length && tokens[index + 1].equals("IDENTIFIER")
        && tokens[index + 2].equals("SEMICOLON_OP")) {
      System.out.println("Valid program start");
      return index + 3;
    } else {
      System.out.println("Invalid program start");
      return index + 1;
    }
  }

  private int checkAssignment(String[] tokens, int index) {
    // Check for assignment statements: IDENTIFIER ASSIGN_OP EXPRESSION SEMICOLON_OP
    if (index + 3 < tokens.length && tokens[index + 1].equals("ASSIGN_OP") && isExpression(tokens, index + 2)) {
      System.out.println("Valid assignment statement");
      return index + 3;
    } else {
      System.out.println("Invalid assignment statement");
      return index + 1;
    }
  }

  private int getExpressionLength(String[] tokens, int index) {
    int length = 0;
    while (index < tokens.length && !tokens[index].equals("SEMICOLON_OP")) {
      length++;
      index++;
    }
    return length;
  }

  private void checkReserved(String[] tokens, int index) {
    // Check for variable declarations and initializing: RESERVED VARIABLE ASSIGN_OP
    // EXPRESSION
    if (index + 2 < tokens.length && tokens[index + 1].equals("VARIABLE") && tokens[index + 2].equals("ASSIGN_OP")) {
      if (isExpression(tokens, index + 3)) {
        System.out.println("Valid variable declaration and initialization");
      } else {
        System.out.println("Invalid variable declaration and initialization");
      }
    } else {
      System.out.println("Invalid reserved token");
    }
  }

  private void checkIf(String[] tokens, int index) {
    // Check for "if" statements: IF LBRAC_OP EXPRESSION RBRAC_OP THEN STATEMENT
    // ELSE STATEMENT
    if (index + 7 < tokens.length && tokens[index + 1].equals("LBRAC_OP") && isExpression(tokens, index + 2)
        && tokens[index + 3].equals("RBRAC_OP") && tokens[index + 4].equals("THEN")
        && tokens[index + 5].equals("STATEMENT")
        && tokens[index + 6].equals("ELSE") && tokens[index + 7].equals("STATEMENT")) {
      System.out.println("Valid if statement");
    } else {
      System.out.println("Invalid if statement");
    }
  }

  private boolean checkStatement(String[] tokens, int index) {
    // Check for statements: STATEMENT
    if (index + 1 < tokens.length && tokens[index + 1].equals("SEMICOLON_OP")) {
      System.out.println("Valid statement");
      return true;
    } else {
      System.out.println("Invalid statement");
      return false;
    }
  }

  private void checkWhile(String[] tokens, int index) {
    // Check for while loops: WHILE CONDITION
    if (index + 1 < tokens.length && isCondition(tokens, index + 1)) {
      System.out.println("Valid while loop");
    } else {
      System.out.println("Invalid while loop");
    }
  }

  private void checkFor(String[] tokens, int index) {
    // Check for for loops: FOR RESERVED VARIABLE ASSIGN_OP EXPRESSION CONDITION
    if (index + 5 < tokens.length &&
        tokens[index + 1].equals("RESERVED") && tokens[index + 2].equals("VARIABLE")
        && tokens[index + 3].equals("ASSIGN_OP")) {
      if (isExpression(tokens, index + 4) && isCondition(tokens, index + 5)) {
        System.out.println("Valid for loop");
      } else {
        System.out.println("Invalid for loop");
      }
    } else {
      System.out.println("Invalid for loop");
    }
  }

  private void checkArithmetic(String[] tokens, int index) {
    // Check for arithmetic operations: EXPRESSION OPERATOR EXPRESSION
    if (index - 1 >= 0 && index + 1 < tokens.length && isExpression(tokens, index - 1)
        && isExpression(tokens, index + 1)) {
      System.out.println("Valid arithmetic operation");
    } else {
      System.out.println("Invalid arithmetic operation");
    }
  }

  private void checkBoolean(String[] tokens, int index) {
    // Check for boolean expressions: EXPRESSION BOOLEAN_OPERATOR EXPRESSION
    if (index - 1 >= 0 && index + 1 < tokens.length && isExpression(tokens, index - 1)
        && isExpression(tokens, index + 1)) {
      System.out.println("Valid boolean expression");
    } else {
      System.out.println("Invalid boolean expression");
    }
  }

  private boolean isExpression(String[] tokens, int index) {
    // Check for a valid expression: IDENTIFIER or NUMBER
    return (index < tokens.length && (tokens[index].equals("IDENTIFIER") || tokens[index].equals("NUMBER")));
  }

  private boolean isCondition(String[] tokens, int index) {
    // Check for a valid condition: EXPRESSION BOOLEAN_OPERATOR EXPRESSION
    if (index + 2 < tokens.length && isExpression(tokens, index) && tokens[index + 1].equals("BOOLEAN_OPERATOR")
        && isExpression(tokens, index + 2)) {
      return true;
    } else {
      return false;
    }
  }

  // private boolean isComparisonOperator (String[] tokens, int index) {

  // }

  // Helper function to print valid parts of the program
  private void printProcessedPart(String[] tokens, int indexStart, int indexEnd) {
    System.out.print("▸ ");
    for (int i = indexStart; i <= indexEnd && i < tokens.length; i++) {
      System.out.print(tokens[i] + " ");
    }
    System.out.println();
  }

}
