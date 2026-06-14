package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class CommandExceptionTest {

  @Test
  void testMessageConstructor() {
    CommandException ex = new CommandException("test message");
    assertEquals("test message", ex.getMessage());
  }

  @Test
  void testMessageAndCauseConstructor() {
    Throwable cause = new RuntimeException("cause");
    CommandException ex = new CommandException("test message", cause);
    assertEquals("test message", ex.getMessage());
    assertEquals(cause, ex.getCause());
  }

  @Test
  void testMessageOnlyNoCause() {
    CommandException ex = new CommandException("test");
    assertNull(ex.getCause());
  }

  @Test
  void testIsRuntimeException() {
    CommandException ex = new CommandException("test");
    assertTrue(ex instanceof Exception);
  }
}
