// CS316 Pascal Project Part 2
// Name: Sadman Saquib
// Teammate: Arooj Manzar

package Lex;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class Lexer {

  public List<String> tokenList = new ArrayList<String>();
  public List<String> lexemeList = new ArrayList<String>();

  // For denoting character type
  enum CharacterClass {
    LETTER(0),
    DIGIT(10),
    UNKNOWN(99),
    EOF(-1);

    private int code;

    public int getCode() {
      return this.code;
    }

    private CharacterClass(int code) {
      this.code = code;
    }
  };

  // Pascal's reserved symbols and operators
  HashMap<String, String> operators = new HashMap<String, String>() {
    {
      // Operators
      put("-", "SUB_OP");
      put("+", "ADD_OP");
      put("*", "MUL_OP");
      put("/", "DIV_OP");
      put(":=", "ASSIGN_OP");
      put(",", "COMMA_OP");
      put(".", "DOT_OP");
      put(";", "SEMICOLON_OP");
      put("(", "LPAREN_OP");
      put(")", "RPAREN_OP");
      put("[", "LBRAC_OP");
      put("]", "RBRAC_OP");
      put("=", "EQUAL_OP");
      put("{", "LCURL_OP");
      put("}", "RCURL_OP");
      put("`", "BTICK_OP");

      // Symbols
      put(":", "COLON_SYM");
      put("(*", "LCOMM_SYM");
      put("*)", "RCOMM_SYM");
      put("'", "SQUOTE_SYM");
      put("“", "LDQUOTE_SYM");
      put("”", "RDQUOTE_SYM");
    }
  };

  // Pascal's reserved keywords
  static private String[] reservedKeywords = {
      "and",
      "array",
      "begin",
      "case",
      "const",
      "div",
      "do",
      "downto",
      "else",
      "end",
      "file",
      "for",
      "function",
      "goto",
      "if",
      "in",
      "label",
      "mod",
      "nil",
      "not",
      "of",
      "or",
      "packed",
      "procedure",
      "program",
      "record",
      "repeat",
      "set",
      "then",
      "to",
      "type",
      "until",
      "var",
      "while",
      "with" };

  static final int EOF = -1;

  // Current lexeme
  char[] lexeme = new char[100];

  // Current lexeme length
  int lexLength;

  // Next character from input file
  char nextChar;
  CharacterClass charClass;

  // Next token type for the lexeme
  String nextToken;

  // File input buffer reader
  BufferedReader inputReader;

  // Syntax checker
  private SyntaxChecker syntaxChecker = new SyntaxChecker();

  public static void main(String[] args) {
    Lexer lexer = new Lexer();

    try {
      File inputFile = new File("front.in");
      FileReader fileReader = new FileReader(inputFile);
      lexer.inputReader = new BufferedReader(fileReader);

      lexer.getChar();
      do {
        lexer.lex();
      } while (!"EOF".equals(lexer.nextToken));

      // Parse the lexemes and tokens
      lexer.syntaxChecker.checkSyntax(lexer.lexemeList, lexer.tokenList);

    } catch (FileNotFoundException e) {
      System.out.printf("ERROR - cannot open front.in \n");

    }
  }

  // Adds character to lexeme
  void addChar() {
    if (lexLength <= 98) {
      lexeme[lexLength++] = nextChar;
      lexeme[lexLength] = 0;
    } else
      System.out.printf("Error - lexeme is too long \n");
  }

  // Reads character from input until EOF
  void getChar() {
    int nextCharAsInt = 0;
    try {
      if ((nextCharAsInt = inputReader.read()) != EOF) {
        nextChar = (char) nextCharAsInt;
        if (Character.isAlphabetic(nextChar))
          charClass = CharacterClass.LETTER;
        else if (Character.isDigit(nextChar))
          charClass = CharacterClass.DIGIT;
        else
          charClass = CharacterClass.UNKNOWN;
      } else {
        charClass = CharacterClass.EOF;
      }
    } catch (IOException e) {

    }

  }

  // Peeks and returns the next character in the input file
  // without moving the cursor
  char peek() {
    try {
      inputReader.mark(2);
      int nextCharAsInt = 0;
      if ((nextCharAsInt = inputReader.read()) != EOF) {
        char nextCharacter = (char) nextCharAsInt;
        inputReader.reset();
        return nextCharacter;
      } else {
        return '\n';
      }

    } catch (IOException e) {
      return '\n';
    }
  }

  // For matching operators with 1 character
  void matchSingleCharacter(char currentCharacter) {
    addChar();
    getChar();
    nextToken = operators.get("" + currentCharacter);
  }

  // For matching operators with 2 characters, e.g. :=
  void matchDoubleCharacters(char currentCharacter, char nextMatchingCharacter) {
    char peekedChar = peek();
    if (nextMatchingCharacter == peekedChar) {
      addChar();
      getChar();
      addChar();
      getChar();
      nextToken = operators.get("" + currentCharacter + nextMatchingCharacter);
    } else {
      // If 2 characters cannot be matched, then match single character only
      matchSingleCharacter(currentCharacter);
    }
  }

  // For symbol/operator lookup
  String lookup(char ch) {
    switch (ch) {
      case '(':
        matchDoubleCharacters('(', '*');
        break;

      case ')':
        matchSingleCharacter(ch);
        break;

      case '[':
        matchSingleCharacter(ch);
        break;

      case ']':
        matchSingleCharacter(ch);
        break;

      case '{':
        matchSingleCharacter(ch);
        break;

      case '}':
        matchSingleCharacter(ch);
        break;

      case '`':
        matchSingleCharacter(ch);
        break;

      case '+':
        matchSingleCharacter(ch);
        break;

      case '-':
        matchSingleCharacter(ch);
        break;

      case '*':
        matchDoubleCharacters('*', ')');
        break;

      case '/':
        matchSingleCharacter(ch);
        break;

      case ';':
        matchSingleCharacter(ch);
        break;

      case ':':
        matchDoubleCharacters(':', '=');
        break;

      case '=':
        matchSingleCharacter(ch);
        break;

      case ',':
        matchSingleCharacter(ch);
        break;

      case '\'':
        matchSingleCharacter(ch);
        break;

      case '.':
        matchSingleCharacter(ch);
        break;

      default:
        matchSingleCharacter(ch);
        break;
    }

    // If not found in the hashmap, it is not a reserved symbol
    if (nextToken == null) {
      nextToken = "UNKNOWN";
    }

    return nextToken;
  }

  // For getting next non-whitespace character
  void getNonBlank() {
    while (charClass != CharacterClass.EOF && (Character.isSpaceChar(nextChar) || Character.isWhitespace(nextChar)))
      getChar();
  }

  // Identifies lexemes and their tokens
  String lex() {
    lexLength = 0;
    getNonBlank();
    switch (charClass) {
      case LETTER:
        addChar();
        getChar();
        while (charClass == CharacterClass.LETTER || charClass == CharacterClass.DIGIT) {
          addChar();
          getChar();
        }

        // Separate non-garbage part of the lexeme
        String nextLexeme = "";
        for (int i = 0; i < lexLength; i++) {
          nextLexeme += lexeme[i];
        }

        // Check if the lexeme is a case-insensitive reserved keyword
        if (Arrays.asList(reservedKeywords).contains(nextLexeme.toLowerCase())) {
          nextToken = "RESERVED";
        } else {
          nextToken = "IDENTIFIER";
        }
        break;

      case DIGIT:
        addChar();
        getChar();
        while (charClass == CharacterClass.DIGIT) {
          addChar();
          getChar();
        }
        nextToken = "IDENTIFIER";
        break;

      case UNKNOWN:
        lookup(nextChar);
        break;

      case EOF:
        nextToken = "EOF";
        lexeme[0] = 'E';
        lexeme[1] = 'O';
        lexeme[2] = 'F';
        lexeme[3] = 0;
        lexLength = 3;
        break;
    }

    // Separate non-garbage part of the lexeme
    String nextLexeme = "";
    for (int i = 0; i < lexLength; i++) {
      nextLexeme += lexeme[i];
    }

    // Print to stdout (lexeme -> token)
    System.out.printf("%-16s -> %s\n", nextLexeme, nextToken);

    // Record token and lexeme for syntax parser
    tokenList.add(nextToken);
    lexemeList.add(nextLexeme.toLowerCase());

    return nextToken;
  }
}
