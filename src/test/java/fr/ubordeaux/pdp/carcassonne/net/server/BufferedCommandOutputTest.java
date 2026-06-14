package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class BufferedCommandOutputTest {

  private BufferedCommandOutput output;

  @BeforeEach
  void setUp() {
    output = new BufferedCommandOutput();
  }

  @Test
  void testDrainLinesInitiallyEmpty() {
    assertTrue(output.drainLines().isEmpty());
  }

  @Test
  void testPrintlnAddsLines() {
    output.println("hello");
    output.println("world");
    List<String> lines = output.drainLines();
    assertEquals(2, lines.size());
    assertEquals("hello", lines.get(0));
    assertEquals("world", lines.get(1));
  }

  @Test
  void testPrintlnWithNull() {
    output.println(null);
    List<String> lines = output.drainLines();
    assertEquals(1, lines.size());
    assertEquals("", lines.get(0));
  }

  @Test
  void testPrintAccumulatesUntilPrintln() {
    output.print("he");
    output.print("lo");
    output.println("end");
    List<String> lines = output.drainLines();
    assertEquals(2, lines.size());
    assertEquals("helo", lines.get(0));
    assertEquals("end", lines.get(1));
  }

  @Test
  void testPrintfFormats() {
    output.printf("count=%d", 42);
    output.println("done");
    List<String> lines = output.drainLines();
    assertEquals(2, lines.size());
    assertEquals("count=42", lines.get(0));
  }

  @Test
  void testDrainClearsBuffer() {
    output.println("a");
    output.drainLines();
    assertTrue(output.drainLines().isEmpty());
  }

  @Test
  void testPrintWithNull() {
    output.print(null);
    output.println("ok");
    List<String> lines = output.drainLines();
    // print(null) appends "" which has length 0, so it won't flush as separate line
    assertEquals(1, lines.size());
    assertEquals("ok", lines.get(0));
  }

  @Test
  void testPrintOnlyFlushedOnDrain() {
    output.print("pending");
    List<String> lines = output.drainLines();
    assertEquals(1, lines.size());
    assertEquals("pending", lines.get(0));
  }
}
