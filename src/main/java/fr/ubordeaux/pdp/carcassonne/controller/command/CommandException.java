package fr.ubordeaux.pdp.carcassonne.controller.command;

/** Exception thrown when command execution fails. */
public class CommandException extends Exception {

  /**
   * Create a new CommandException with a message.
   *
   * @param message The error message
   */
  public CommandException(String message) {
    super(message);
  }

  /**
   * Create a new CommandException with a message and cause.
   *
   * @param message The error message
   * @param cause The underlying cause of the exception
   */
  public CommandException(String message, Throwable cause) {
    super(message, cause);
  }
}
