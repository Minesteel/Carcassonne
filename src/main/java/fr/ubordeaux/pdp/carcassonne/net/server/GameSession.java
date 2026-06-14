package fr.ubordeaux.pdp.carcassonne.net.server;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.InputController;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.ParsedCommand;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/** Server-side representation of one running game between connected players. */
public class GameSession {

  private final String gameId;
  private final List<String> playerIds;
  private final long createdAtMs;
  private GameSessionStatus status;

  // Authoritative server-side game execution
  private final CommandContext context;
  private final InputController inputController;
  private final BufferedCommandOutput output;
  private final int gameSeed;
  private final String deckPath;
  private final String shuffleAlgo;
  private final boolean riverMode;
  private final boolean blitzMode;
  private final int blitzTimeMinutes;
  private final boolean contestMode;

  /**
   * Creates a new server-side game session for the given players using the provided config.
   *
   * @param gameId the unique game identifier
   * @param playerIds the list of participating player IDs
   * @param config the game configuration
   * @throws IOException if the game engine cannot be initialised
   */
  public GameSession(String gameId, List<String> playerIds, GameConfig config) throws IOException {
    this.gameId = gameId;
    this.playerIds = playerIds; // Changed to directly assign the passed list
    this.createdAtMs = System.currentTimeMillis();
    this.status = GameSessionStatus.WAITING;
    this.deckPath = config.getPathOfDeck();
    this.shuffleAlgo = config.getShuffleAlgorithm();
    this.riverMode = config.isRiverMode();
    this.blitzMode = config.isBlitzMode();
    this.blitzTimeMinutes = config.getBlitzTimeMinutes();
    this.contestMode = config.isContestMode();

    GameEngine engine = new GameEngine(config);
    engine.newGame(playerIds.stream().map(id -> "Player-" + id).toList());
    this.gameSeed = engine.getGameSeed();

    this.context = new CommandContext();
    this.context.setConfig(config);
    this.context.setEngine(engine);
    this.output = new BufferedCommandOutput();
    this.context.setOutput(output);
    this.context.setCurrentState(GameState.IN_GAME);
    this.context.setTurnPhase(TurnPhase.AWAIT_DRAW);

    // Controller with null NetworkCLI: only game commands are registered.
    this.inputController = new InputController(null);
  }

  public String getGameId() {
    return gameId;
  }

  public List<String> getPlayerIds() {
    return Collections.unmodifiableList(playerIds);
  }

  public long getCreatedAtMs() {
    return createdAtMs;
  }

  public GameSessionStatus getStatus() {
    return status;
  }

  public void setStatus(GameSessionStatus status) {
    this.status = status;
  }

  /**
   * Execute a Carcassonne command authoritatively on the server (draw/place/meeple/rotate/etc.).
   */
  public synchronized void executeMove(String playerId, String commandLine)
      throws CommandException {
    if (status == GameSessionStatus.FINISHED || status == GameSessionStatus.CANCELLED) {
      throw new CommandException("Game is not active");
    }
    if (playerId == null || playerId.isBlank()) {
      throw new CommandException("Unknown player");
    }
    if (commandLine == null || commandLine.trim().isEmpty()) {
      throw new CommandException("Empty move");
    }

    // Anti-cheat: only the current player may play.
    if (context.getEngine() != null && context.getEngine().whoseTurn() != null) {
      String expected = "Player-" + playerId;
      String current = context.getEngine().whoseTurn().getUserName();
      if (current != null && !current.equals(expected)) {
        throw new CommandException("NOT_YOUR_TURN (current=" + current + ")");
      }
    }
    ParsedCommand parsed = inputController.parseInput(commandLine);
    inputController.executeCommand(parsed, context);
    if (status == GameSessionStatus.WAITING) {
      status = GameSessionStatus.IN_PROGRESS;
    }
  }

  /** Returns and clears the output produced since last call. */
  public synchronized List<String> drainOutputLines() {
    return output.drainLines();
  }

  public CommandContext getContext() {
    return context;
  }

  /** Returns the random seed used for the game engine deck shuffle. */
  public int getGameSeed() {
    return gameSeed;
  }

  /** Returns the deck JSON path used for this game. */
  public String getDeckPath() {
    return deckPath;
  }

  /** Returns the shuffle algorithm used. */
  public String getShuffleAlgo() {
    return shuffleAlgo;
  }

  /** Returns whether river expansion is active. */
  public boolean isRiverMode() {
    return riverMode;
  }

  public boolean isBlitzMode() {
    return blitzMode;
  }

  public int getBlitzTimeMinutes() {
    return blitzTimeMinutes;
  }

  public boolean isContestMode() {
    return contestMode;
  }
}
