package fr.ubordeaux.pdp.carcassonne.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class ConsoleOutputTest {

  private ByteArrayOutputStream baos;
  private PrintStream originalOut;
  private ConsoleOutput output;

  @BeforeEach
  void setUp() {
    baos = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(baos));
    output = new ConsoleOutput();
  }

  @AfterEach
  void tearDown() {
    System.setOut(originalOut);
  }

  private String captured() {
    return baos.toString();
  }

  @Test
  void testPrintlnWritesMessageWithNewline() {
    output.println("hello");
    assertTrue(captured().contains("hello"));
  }

  @Test
  void testPrintlnOutputGoesToStdout() {
    output.println("test");
    assertEquals("test" + System.lineSeparator(), captured());
  }

  @Test
  void testPrintWritesMessageWithoutNewline() {
    output.print("world");
    assertEquals("world", captured());
  }

  @Test
  void testPrintNoTrailingNewline() {
    output.print("x");
    assertTrue(captured().endsWith("x"));
  }

  @Test
  void testPrintfFormatsMessage() {
    output.printf("%s=%d", "key", 42);
    assertEquals("key=42", captured());
  }

  @Test
  void testPrintfMultipleArgs() {
    output.printf("%d + %d = %d", 1, 2, 3);
    assertEquals("1 + 2 = 3", captured());
  }

  @Test
  void testPrintlnEmptyString() {
    output.println("");
    assertEquals(System.lineSeparator(), captured());
  }

  @Test
  void testPrintlnMultiple() {
    output.println("line1");
    output.println("line2");
    String out = captured();
    assertTrue(out.contains("line1"));
    assertTrue(out.contains("line2"));
  }

  @Test
  void testPrintThenPrint() {
    output.print("ab");
    output.print("cd");
    assertEquals("abcd", captured());
  }
}
