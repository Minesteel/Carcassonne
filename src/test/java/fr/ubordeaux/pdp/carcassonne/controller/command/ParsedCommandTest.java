package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class ParsedCommandTest {

  @Test
  void testGetCommandName() {
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of());
    assertEquals("test", pc.getCommandName());
  }

  @Test
  void testGetOptions() {
    ParsedCommand pc = new ParsedCommand("test", List.of("-v", "-d"), List.of());
    assertEquals(2, pc.getOptions().size());
    assertEquals("-v", pc.getOptions().get(0));
    assertEquals("-d", pc.getOptions().get(1));
  }

  @Test
  void testGetArguments() {
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of("arg1", "arg2"));
    assertEquals(2, pc.getArguments().size());
    assertEquals("arg1", pc.getArguments().get(0));
  }

  @Test
  void testHasOptionPresent() {
    ParsedCommand pc = new ParsedCommand("test", List.of("-v"), List.of());
    assertTrue(pc.hasOption("-v"));
  }

  @Test
  void testHasOptionAbsent() {
    ParsedCommand pc = new ParsedCommand("test", List.of("-v"), List.of());
    assertFalse(pc.hasOption("-d"));
  }

  @Test
  void testGetArgumentCount() {
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of("a", "b", "c"));
    assertEquals(3, pc.getArgumentCount());
  }

  @Test
  void testGetArgumentCountEmpty() {
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of());
    assertEquals(0, pc.getArgumentCount());
  }

  @Test
  void testOptionsListUnmodifiable() {
    ParsedCommand pc = new ParsedCommand("test", List.of("-v"), List.of());
    assertThrows(UnsupportedOperationException.class, () -> pc.getOptions().add("-x"));
  }

  @Test
  void testArgumentsListUnmodifiable() {
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of("a"));
    assertThrows(UnsupportedOperationException.class, () -> pc.getArguments().add("b"));
  }

  @Test
  void testDefensiveCopy() {
    java.util.ArrayList<String> opts = new java.util.ArrayList<>();
    opts.add("-v");
    ParsedCommand pc = new ParsedCommand("test", opts, List.of());
    opts.add("-d");
    assertEquals(1, pc.getOptions().size());
  }
}
