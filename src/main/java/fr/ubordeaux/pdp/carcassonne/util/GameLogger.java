package fr.ubordeaux.pdp.carcassonne.util;

import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Lightweight, two-tier logger for the Carcassonne application.
 *
 * <p>Backed by {@link java.util.logging.Logger} so that Java's standard logging framework is used
 * under the hood. All output goes to {@code stderr} via a custom {@link ConsoleHandler} so it never
 * mixes with the CLI game output on {@code stdout}.
 *
 * <h2>Log levels</h2>
 *
 * <ul>
 *   <li><b>VERBOSE</b> – high-level "what is happening" messages (e.g. "AI is thinking…", "Game
 *       started"). Shown when either verbose or debug mode is enabled.
 *   <li><b>DEBUG</b> – fine-grained detail for development (e.g. exact positions, rotations, AI
 *       search moves). Shown only when debug mode is enabled.
 *   <li><b>WARN / ERROR</b> – always shown regardless of mode.
 * </ul>
 *
 * <h2>Usage</h2>
 *
 * <pre>{@code
 * // At startup (Main):
 * GameLogger.setVerboseEnabled(config.isVerbose());
 * GameLogger.setDebugEnabled(config.isDebug());
 *
 * // Verbose – high-level event:
 * GameLogger.verbose("TurnCtrl", "AI is thinking: " + player.getUserName());
 * GameLogger.verbose("TurnCtrl", "AI played: " + player.getUserName());
 *
 * // Debug – full detail:
 * GameLogger.debug("TurnCtrl", "AI played: tile#" + id + " at " + pos + " rot=" + rot);
 * GameLogger.warn("Board", "No valid placements for tile#" + id);
 * GameLogger.error("TurnCtrl", "Unexpected state", ex);
 * }</pre>
 */
public final class GameLogger {

  private static final Logger LOGGER = Logger.getLogger("fr.ubordeaux.pdp.carcassonne");

  static {
    // Remove default handlers and install our custom stderr handler
    LOGGER.setUseParentHandlers(false);
    ConsoleHandler handler =
        new ConsoleHandler() {
          {
            setOutputStream(System.err);
          }
        };
    handler.setLevel(Level.ALL);
    handler.setFormatter(new GameLogFormatter());
    LOGGER.addHandler(handler);
    LOGGER.setLevel(Level.WARNING); // default: only WARN and ERROR
  }

  /** Verbose output enabled (high-level events). Volatile for thread safety. */
  private static volatile boolean verboseEnabled = false;

  /** Debug output enabled (fine-grained details). Implies verbose. Volatile for thread safety. */
  private static volatile boolean debugEnabled = false;

  private GameLogger() {}

  // ── Configuration ───────────────────────────────────────────────────────────

  /**
   * Enables or disables verbose output. Should be called once at startup (from {@code Main}) and
   * again whenever the user changes the {@code verbose} setting at runtime.
   *
   * @param enabled {@code true} to show verbose messages
   */
  public static void setVerboseEnabled(boolean enabled) {
    verboseEnabled = enabled;
    updateLoggerLevel();
  }

  /** Returns {@code true} when verbose output is currently enabled. */
  public static boolean isVerboseEnabled() {
    return verboseEnabled;
  }

  /**
   * Enables or disables debug output. When debug is enabled, verbose messages are also shown.
   * Should be called once at startup (from {@code Main}) and again whenever the user changes the
   * {@code debug} setting at runtime (from {@code SetCommand}).
   *
   * @param enabled {@code true} to show debug messages
   */
  public static void setDebugEnabled(boolean enabled) {
    debugEnabled = enabled;
    updateLoggerLevel();
  }

  /** Returns {@code true} when debug output is currently enabled. */
  public static boolean isDebugEnabled() {
    return debugEnabled;
  }

  private static void updateLoggerLevel() {
    if (debugEnabled) {
      LOGGER.setLevel(Level.ALL);
    } else if (verboseEnabled) {
      LOGGER.setLevel(Level.FINE);
    } else {
      LOGGER.setLevel(Level.WARNING);
    }
  }

  // ── Log levels ──────────────────────────────────────────────────────────────

  /**
   * Emits a VERBOSE-level message. Shown when verbose <em>or</em> debug mode is active. Use for
   * high-level events that are useful without overwhelming detail.
   *
   * @param tag shortened source identifier, e.g. {@code "TurnCtrl"}
   * @param msg the message to log
   */
  public static void verbose(String tag, String msg) {
    if (verboseEnabled || debugEnabled) {
      LOGGER.log(Level.FINE, "[" + tag + "] " + msg);
    }
  }

  /**
   * Emits a DEBUG-level message. No-op when debug mode is disabled.
   *
   * @param tag shortened source identifier, e.g. {@code "GameEngine"}
   * @param msg the message to log
   */
  public static void debug(String tag, String msg) {
    if (debugEnabled) {
      LOGGER.log(Level.FINER, "[" + tag + "] " + msg);
    }
  }

  /**
   * Emits a WARN-level message. Always printed, regardless of debug/verbose mode.
   *
   * @param tag shortened source identifier
   * @param msg the message to log
   */
  public static void warn(String tag, String msg) {
    LOGGER.log(Level.WARNING, "[" + tag + "] " + msg);
  }

  /**
   * Emits an ERROR-level message with optional stack trace. The message is always printed; the
   * stack trace is only printed when debug mode is enabled.
   *
   * @param tag shortened source identifier
   * @param msg the message to log
   * @param t the exception to attach, or {@code null} for no stack trace
   */
  public static void error(String tag, String msg, Throwable t) {
    if (debugEnabled && t != null) {
      LOGGER.log(Level.SEVERE, "[" + tag + "] " + msg, t);
    } else {
      LOGGER.log(Level.SEVERE, "[" + tag + "] " + msg);
    }
  }

  /** Convenience overload without a {@link Throwable}. */
  public static void error(String tag, String msg) {
    error(tag, msg, null);
  }

  // ── Custom Formatter ────────────────────────────────────────────────────────

  private static class GameLogFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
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

      StringBuilder sb = new StringBuilder();
      sb.append("[").append(level).append("] ").append(record.getMessage()).append("\n");

      if (record.getThrown() != null) {
        java.io.StringWriter sw = new java.io.StringWriter();
        record.getThrown().printStackTrace(new java.io.PrintWriter(sw));
        sb.append(sw.toString());
      }

      return sb.toString();
    }
  }
}
