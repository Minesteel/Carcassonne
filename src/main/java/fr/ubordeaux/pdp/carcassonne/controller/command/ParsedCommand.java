package fr.ubordeaux.pdp.carcassonne.controller.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a parsed command from user input. Contains the command name, options (flags starting.
 * with -), and arguments.
 */
public class ParsedCommand {

  private final String commandName;
  private final List<String> options;
  private final List<String> arguments;

  /**
   * Create a new parsed command.
   *
   * @param commandName The name of the command
   * @param options List of option flags (strings starting with -)
   * @param arguments List of command arguments
   */
  public ParsedCommand(String commandName, List<String> options, List<String> arguments) {
    this.commandName = commandName;
    this.options = new ArrayList<>(options);
    this.arguments = new ArrayList<>(arguments);
  }

  /**
   * Get the command name.
   *
   * @return The command name
   */
  public String getCommandName() {
    return commandName;
  }

  /**
   * Get the list of options.
   *
   * @return Unmodifiable list of option flags
   */
  public List<String> getOptions() {
    return Collections.unmodifiableList(options);
  }

  /**
   * Get the list of arguments.
   *
   * @return Unmodifiable list of arguments
   */
  public List<String> getArguments() {
    return Collections.unmodifiableList(arguments);
  }

  /**
   * Check if a specific option is present.
   *
   * @param option The option flag to check for
   * @return true if the option was provided
   */
  public boolean hasOption(String option) {
    return options.contains(option);
  }

  /**
   * Get the number of arguments.
   *
   * @return The count of arguments
   */
  public int getArgumentCount() {
    return arguments.size();
  }
}
