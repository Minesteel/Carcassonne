package fr.ubordeaux.pdp.carcassonne.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameLoggerTest {

  private Logger logger;
  private CapturingHandler capturingHandler;
  private final List<Handler> removedHandlers = new ArrayList<>();

  @BeforeEach
  void setUp() {
    // Force GameLogger static init so its ConsoleHandler is installed before we remove handlers.
    GameLogger.setVerboseEnabled(false);
    GameLogger.setDebugEnabled(false);
    logger = Logger.getLogger("fr.ubordeaux.pdp.carcassonne");
    for (Handler h : logger.getHandlers()) {
      removedHandlers.add(h);
      logger.removeHandler(h);
    }
    capturingHandler = new CapturingHandler();
    logger.addHandler(capturingHandler);
  }

  @AfterEach
  void tearDown() {
    logger.removeHandler(capturingHandler);
    for (Handler h : removedHandlers) {
      logger.addHandler(h);
    }
    removedHandlers.clear();
    GameLogger.setVerboseEnabled(false);
    GameLogger.setDebugEnabled(false);
  }

  private String output() {
    return capturingHandler.getOutput();
  }

  // ── setDebugEnabled / isDebugEnabled ──────────────────────

  @Test
  void testDebugDisabledByDefault() {
    assertFalse(GameLogger.isDebugEnabled());
  }

  @Test
  void testSetDebugEnabled() {
    GameLogger.setDebugEnabled(true);
    assertTrue(GameLogger.isDebugEnabled());
  }

  @Test
  void testSetDebugDisabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.setDebugEnabled(false);
    assertFalse(GameLogger.isDebugEnabled());
  }

  // ── debug ─────────────────────────────────────────────────

  @Test
  void testDebugWhenEnabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.debug("TestTag", "debug message");
    String out = output();
    assertTrue(out.contains("[DEBUG"));
    assertTrue(out.contains("TestTag"));
    assertTrue(out.contains("debug message"));
  }

  @Test
  void testDebugWhenDisabled() {
    GameLogger.setDebugEnabled(false);
    GameLogger.debug("TestTag", "debug message");
    assertTrue(output().isEmpty());
  }

  // ── verbose ───────────────────────────────────────────────

  @Test
  void testVerboseWhenVerboseEnabled() {
    GameLogger.setVerboseEnabled(true);
    GameLogger.verbose("TestTag", "verbose message");
    String out = output();
    assertTrue(out.contains("[VERBOSE"));
    assertTrue(out.contains("verbose message"));
  }

  @Test
  void testVerboseWhenDebugEnabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.verbose("TestTag", "verbose message");
    assertTrue(output().contains("[VERBOSE"));
  }

  @Test
  void testVerboseWhenBothDisabled() {
    GameLogger.verbose("TestTag", "verbose message");
    assertTrue(output().isEmpty());
  }

  // ── warn ──────────────────────────────────────────────────

  @Test
  void testWarnAlwaysPrints() {
    GameLogger.setDebugEnabled(false);
    GameLogger.warn("TestTag", "warn message");
    String out = output();
    assertTrue(out.contains("[WARN"));
    assertTrue(out.contains("warn message"));
  }

  @Test
  void testWarnWithDebugEnabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.warn("TestTag", "warn message");
    assertTrue(output().contains("[WARN"));
  }

  // ── error ─────────────────────────────────────────────────

  @Test
  void testErrorAlwaysPrints() {
    GameLogger.setDebugEnabled(false);
    GameLogger.error("TestTag", "error message");
    assertTrue(output().contains("[ERROR"));
    assertTrue(output().contains("error message"));
  }

  @Test
  void testErrorWithThrowableDebugEnabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.error("TestTag", "error message", new RuntimeException("test cause"));
    String out = output();
    assertTrue(out.contains("[ERROR"));
    assertTrue(out.contains("test cause"));
  }

  @Test
  void testErrorWithThrowableDebugDisabled() {
    GameLogger.setDebugEnabled(false);
    GameLogger.error("TestTag", "error message", new RuntimeException("test cause"));
    String out = output();
    assertTrue(out.contains("[ERROR"));
    // Stack trace should NOT be printed when debug is disabled
    assertFalse(out.contains("at "));
  }

  @Test
  void testErrorWithNullThrowableDebugEnabled() {
    GameLogger.setDebugEnabled(true);
    GameLogger.error("TestTag", "error message", null);
    String out = output();
    assertTrue(out.contains("[ERROR"));
    // No stack trace for null throwable
    assertFalse(out.contains("at "));
  }

  @Test
  void testErrorConvenienceOverload() {
    GameLogger.error("TestTag", "simple error");
    assertTrue(output().contains("[ERROR"));
    assertTrue(output().contains("simple error"));
  }

  /** Handler that captures log records formatted like GameLogFormatter. */
  private static class CapturingHandler extends Handler {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void publish(LogRecord record) {
      String level;
      if (record.getLevel() == Level.FINE) {
        level = "VERBOSE";
      } else if (record.getLevel() == Level.FINER || record.getLevel() == Level.FINEST) {
        level = "DEBUG  ";
      } else if (record.getLevel() == Level.WARNING) {
        level = "WARN   ";
      } else if (record.getLevel() == Level.SEVERE) {
        level = "ERROR  ";
      } else {
        level = record.getLevel().getName();
      }
      buf.append("[").append(level).append("] ").append(record.getMessage()).append("\n");
      if (record.getThrown() != null) {
        StringWriter sw = new StringWriter();
        record.getThrown().printStackTrace(new PrintWriter(sw));
        buf.append(sw);
      }
    }

    @Override
    public void flush() {
    }

    @Override
    public void close() {
    }

    String getOutput() {
      return buf.toString();
    }
  }
}
