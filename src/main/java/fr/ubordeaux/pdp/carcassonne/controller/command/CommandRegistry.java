package fr.ubordeaux.pdp.carcassonne.controller.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry for managing available commands. Provides command registration and lookup functionality.
 */
public class CommandRegistry {

  private final Map<String, Command> commands = new HashMap<>();

  /**
   * Register a command in the registry.
   *
   * @param command The command to register
   */
  public void register(Command command) {
    commands.put(command.getName().toLowerCase(), command);
  }

  /**
   * Get a command by name.
   *
   * @param name The command name (case-insensitive)
   * @return The command if found, null otherwise
   */
  public Command getCommand(String name) {
    return commands.get(name.toLowerCase());
  }

  /**
   * Get all registered commands.
   *
   * @return List of all commands
   */
  public List<Command> getAllCommands() {
    return new ArrayList<>(commands.values());
  }

  /**
   * Check if a command exists.
   *
   * @param name The command name (case-insensitive)
   * @return true if the command is registered
   */
  public boolean hasCommand(String name) {
    return commands.containsKey(name.toLowerCase());
  }
}
