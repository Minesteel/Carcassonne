package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/**
 * Base interface for all shell commands. Implements the Command pattern for extensible command.
 * handling.
 */
public interface Command {

  /**
   * Execute the command with the given context.
   *
   * @param context The command execution context containing game state and configuration
   * @throws CommandException if command execution fails or arguments are invalid
   */
  void execute(CommandContext context) throws CommandException;

  /**
   * Get help text for this command.
   *
   * @return Help text describing the command usage and options
   */
  String getHelp();

  /**
   * Get the command name (what users type to invoke it).
   *
   * @return The command name
   */
  String getName();

  /**
   * Check if this command is valid in the given game state.
   *
   * @param state The current game state
   * @return true if the command can be executed in this state, false otherwise
   */
  boolean isValidInState(GameState state);

  /**
   * Check if this command is valid in the current turn phase. By default all commands are.
   * phase-agnostic (valid in any phase); override to restrict to a specific phase.
   *
   * @param phase The current turn phase (may be null outside an active game)
   * @return true if the command can be executed in this phase
   */
  default boolean isValidInPhase(TurnPhase phase) {
    return true;
  }
}
