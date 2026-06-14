package fr.ubordeaux.pdp.carcassonne.controller.command;

/**
 * Abstraction for command output. Commands write messages through this interface instead of
 * printing directly to System.out, enabling MVC separation.
 */
public interface CommandOutput {

  /**
   * Prints a message followed by a newline.
   *
   * @param message the message to print
   */
  void println(String message);

  /**
   * Prints a message without a trailing newline.
   *
   * @param message the message to print
   */
  void print(String message);

  /**
   * Prints a formatted message.
   *
   * @param format the format string
   * @param args the format arguments
   */
  void printf(String format, Object... args);
}
