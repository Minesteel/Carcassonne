package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.ArrayList;
import java.util.List;

/**
 * Context for command execution. Contains game state, configuration, and references to game.
 * components.
 */
public class CommandContext {

  private IGameEngine engine;
  private GameConfig config;
  private GameState currentState;
  private TurnPhase turnPhase;
  private ITile currentTile;
  private IPlayer currentPlayer;
  private final List<String> moveHistory;
  private ParsedCommand parsedCommand;
  private CommandOutput output;
  private String rawInput;

  public CommandContext() {
    this.currentState = GameState.INIT;
    this.moveHistory = new ArrayList<>();
  }

  /** The original user input line (before parsing), if available. */
  public String getRawInput() {
    return rawInput;
  }

  public void setRawInput(String rawInput) {
    this.rawInput = rawInput;
  }

  /**
   * Get the game engine.
   *
   * @return The game engine instance
   */
  public IGameEngine getEngine() {
    return engine;
  }

  /**
   * Set the game engine.
   *
   * @param engine The game engine instance
   */
  public void setEngine(IGameEngine engine) {
    this.engine = engine;
  }

  /**
   * Get the game configuration.
   *
   * @return The game configuration
   */
  public GameConfig getConfig() {
    return config;
  }

  /**
   * Set the game configuration.
   *
   * @param config The game configuration
   */
  public void setConfig(GameConfig config) {
    this.config = config;
  }

  /**
   * Get the current game state.
   *
   * @return The current game state
   */
  public GameState getCurrentState() {
    return currentState;
  }

  /**
   * Set the current game state.
   *
   * @param currentState The new game state
   */
  public void setCurrentState(GameState currentState) {
    this.currentState = currentState;
  }

  /**
   * Get the current turn phase.
   *
   * @return The current sub-turn phase, or null outside of an active game
   */
  public TurnPhase getTurnPhase() {
    return turnPhase;
  }

  /**
   * Set the current turn phase.
   *
   * @param turnPhase The new turn phase
   */
  public void setTurnPhase(TurnPhase turnPhase) {
    this.turnPhase = turnPhase;
  }

  /**
   * Get the current tile.
   *
   * @return The current tile in play
   */
  public ITile getCurrentTile() {
    return currentTile;
  }

  /**
   * Set the current tile.
   *
   * @param currentTile The current tile in play
   */
  public void setCurrentTile(ITile currentTile) {
    this.currentTile = currentTile;
  }

  /**
   * Get the current player.
   *
   * @return The current player
   */
  public IPlayer getCurrentPlayer() {
    return currentPlayer;
  }

  /**
   * Set the current player.
   *
   * @param currentPlayer The current player
   */
  public void setCurrentPlayer(IPlayer currentPlayer) {
    this.currentPlayer = currentPlayer;
  }

  /**
   * Get the move history.
   *
   * @return List of move history strings
   */
  public List<String> getMoveHistory() {
    return moveHistory;
  }

  /**
   * Add a move to the history.
   *
   * @param move The move description to add
   */
  public void addToHistory(String move) {
    moveHistory.add(move);
  }

  /**
   * Get the parsed command.
   *
   * @return The parsed command being executed
   */
  public ParsedCommand getParsedCommand() {
    return parsedCommand;
  }

  /**
   * Set the parsed command.
   *
   * @param parsedCommand The parsed command being executed
   */
  public void setParsedCommand(ParsedCommand parsedCommand) {
    this.parsedCommand = parsedCommand;
  }

  /**
   * Get the command output.
   *
   * @return The command output, defaulting to ConsoleOutput if not set
   */
  public CommandOutput getOutput() {
    if (output == null) {
      output = new fr.ubordeaux.pdp.carcassonne.view.cli.ConsoleOutput();
    }
    return output;
  }

  /**
   * Set the command output.
   *
   * @param output The command output
   */
  public void setOutput(CommandOutput output) {
    this.output = output;
  }
}
