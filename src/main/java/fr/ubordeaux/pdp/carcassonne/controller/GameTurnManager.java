package fr.ubordeaux.pdp.carcassonne.controller;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.controller.command.NullCommandOutput;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IObserver;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the turn flow state machine. Delegates game logic to {@link GameActionService}, AI logic
 * to {@link AIMoveHandler} and network logic to {@link NetworkTurnHandler}. Independent of any UI
 * framework; communicates UI requirements through {@link ViewCallback}.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class GameTurnManager {

  /** Callback interface for UI updates. Implemented by the view layer. */
  public interface ViewCallback {
    void setStatus(String message);

    void showError(String message);

    void setBoardPhase(TurnPhase phase, ITile tile, Position pos);

    void setEngineOnBoard(IGameEngine engine);

    void renderBoard();

    void scrollToCenter();

    void setHintPosition(Position pos);

    void updateTilePreview(ITile tile);

    void refreshAll();

    void showGameOverDialog(String scoresContent, String statusMessage);

    void showTimeoutAlert(IPlayer player);

    void runOnUiThread(Runnable action);

    void startBlitzRefresh();

    void stopBlitzRefresh();

    void setupPingAction(Runnable action);

    void startPingTimer();

    void stopPingTimer();

    void fireGameOverCallback();
  }

  private final GameConfig config;
  private final ViewCallback view;
  private final IObserver observer;

  private final NetworkTurnHandler networkHandler;
  private final AIMoveHandler aiHandler;
  private final GameActionService actionService;
  private final CommandContext context;

  private Position lastPlacedPos = null;

  /** Adapter exposing turn-state mutation to the sub-handlers. */
  private final NetworkTurnHandler.TurnCallback networkTurnCallback =
      new NetworkTurnHandler.TurnCallback() {
        @Override
        public IGameEngine getEngine() {
          return context.getEngine();
        }

        @Override
        public ITile getCurrentTile() {
          return context.getCurrentTile();
        }

        @Override
        public void setCurrentTile(ITile tile) {
          context.setCurrentTile(tile);
        }

        @Override
        public void setLastPlacedPos(Position pos) {
          lastPlacedPos = pos;
        }

        @Override
        public void setTurnPhase(TurnPhase phase) {
          context.setTurnPhase(phase);
        }

        @Override
        public void advanceTurn() {
          GameTurnManager.this.advanceTurn();
        }

        @Override
        public void endGame() {
          GameTurnManager.this.endGame();
        }

        @Override
        public boolean isInGame() {
          return context.getEngine() != null && context.getCurrentState() == GameState.IN_GAME;
        }
      };

  private final AIMoveHandler.TurnCallback aiTurnCallback =
      new AIMoveHandler.TurnCallback() {
        @Override
        public IGameEngine getEngine() {
          return context.getEngine();
        }

        @Override
        public void setCurrentTile(ITile tile) {
          context.setCurrentTile(tile);
        }

        @Override
        public void setLastPlacedPos(Position pos) {
          lastPlacedPos = pos;
        }

        @Override
        public void advanceTurn() {
          GameTurnManager.this.advanceTurn();
        }

        @Override
        public void endGame() {
          GameTurnManager.this.endGame();
        }
      };

  /**
   * Creates a new GameTurnManager with the given configuration, view callback, and observer.
   *
   * @param config the game configuration
   * @param view callback interface to drive UI updates
   * @param observer game event observer to attach to the engine
   */
  public GameTurnManager(GameConfig config, ViewCallback view, IObserver observer) {
    this.config = config;
    this.view = view;
    this.observer = observer;
    this.networkHandler = new NetworkTurnHandler(view);
    this.aiHandler = new AIMoveHandler(view);
    this.actionService = new GameActionService();
    this.context = new CommandContext();
    this.context.setConfig(config);
    this.context.setOutput(new NullCommandOutput());
  }

  // ── Getters for the view to query state ───────────────────

  public IGameEngine getEngine() {
    return context.getEngine();
  }

  public GameState getGameState() {
    return context.getCurrentState();
  }

  public TurnPhase getTurnPhase() {
    return context.getTurnPhase();
  }

  public ITile getCurrentTile() {
    return context.getCurrentTile();
  }

  public boolean isNetworkMode() {
    return networkHandler.isNetworkMode();
  }

  public NetworkService getNetworkService() {
    return networkHandler.getNetworkService();
  }

  public String getLastPingResult() {
    return networkHandler.getLastPingResult();
  }

  private boolean isNetworkOpponentTurn() {
    return networkHandler.isNetworkOpponentTurn(context.getEngine());
  }

  // ── Game lifecycle ────────────────────────────────────────

  /** Leave the current network game gracefully (notify server, disconnect, stop server). */
  public void leaveNetworkGame() {
    networkHandler.leaveNetworkGame();
  }

  /**
   * Saves the current game state to a file.
   *
   * @param filename the file path to save to
   * @param isRestart whether to reset the game state after saving
   * @param comment an optional comment to include in the save metadata
   */
  public void saveGame(String filename, boolean isRestart, String comment) {
    try {
      context.getEngine().saveGame(isRestart, filename, comment);
    } catch (Exception e) {
      GameLogger.error("GameTurnManager", "Cannot save current game", e);
    }
  }

  /**
   * Loads a previously saved game from the given file and restores the board state.
   *
   * @param filename the save file path to load
   */
  public void loadGame(String filename) {
    try {
      IGameEngine engine = context.getEngine();
      engine.loadGame(filename);

      context.setCurrentState(GameState.IN_GAME);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);
      context.setCurrentTile(null);
      context.setCurrentPlayer(engine.whoseTurn());
      lastPlacedPos = null;

      view.setEngineOnBoard(engine);
      view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
      view.scrollToCenter();
      view.refreshAll();
      view.setStatus(I18n.t("gui.status.start_turn", engine.whoseTurn().getUserName()));
    } catch (Exception e) {
      GameLogger.error("GameTurnManager", "Cannot load game at: " + filename, e);
    }
  }

  public void startNewGame(int numPlayers) {
    startNewGame(this.config, numPlayers);
  }

  /**
   * Starts a new game with the given configuration and number of players.
   *
   * @param newConfig the game configuration to use
   * @param numPlayers the number of players in the game
   */
  public void startNewGame(GameConfig newConfig, int numPlayers) {
    view.stopPingTimer();
    view.stopBlitzRefresh();
    networkHandler.clearNetworkMode();
    IGameEngine engine;
    try {
      engine = new GameEngine(newConfig);
    } catch (IOException ex) {
      view.showError(I18n.t("gui.status.failed_start", ex.getMessage()));
      return;
    }
    engine.attach(observer);
    List<String> names = new ArrayList<>();
    List<String> configNames = newConfig.getPlayerNames();
    for (int i = 0; i < numPlayers; i++) {
      String name =
          i < configNames.size() && !configNames.get(i).isBlank()
              ? configNames.get(i).trim()
              : "Player " + (i + 1);
      names.add(name);
    }
    engine.newGame(names);

    context.setEngine(engine);
    context.setConfig(newConfig);
    context.setCurrentState(GameState.IN_GAME);
    context.setTurnPhase(TurnPhase.AWAIT_DRAW);
    context.setCurrentTile(null);
    context.setCurrentPlayer(engine.whoseTurn());
    lastPlacedPos = null;

    view.setEngineOnBoard(engine);
    view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
    view.scrollToCenter();
    aiHandler.initialize(newConfig, engine, numPlayers);
    if (newConfig.isBlitzMode()) {
      view.startBlitzRefresh();
    }
    view.refreshAll();
    view.setStatus(I18n.t("gui.status.start_turn", engine.whoseTurn().getUserName()));
    if (aiHandler.isAI(engine.whoseTurn())) {
      view.runOnUiThread(() -> aiHandler.executeAITurn(aiTurnCallback));
    }
  }

  /**
   * Starts a multiplayer network game with the given configuration and player list.
   *
   * @param netConfig the game configuration received from the server
   * @param playerNames the ordered list of player display names
   * @param myIndex the index of the local player in the player list
   * @param service the active network service connection
   */
  public void startNetworkGame(
      GameConfig netConfig, List<String> playerNames, int myIndex, NetworkService service) {
    networkHandler.setNetworkMode(service, myIndex);
    networkHandler.setupGameListener(service, networkTurnCallback);

    IGameEngine engine;
    try {
      engine = new GameEngine(netConfig);
    } catch (IOException ex) {
      view.showError(I18n.t("gui.status.failed_network", ex.getMessage()));
      return;
    }
    engine.attach(observer);
    engine.newGame(playerNames);

    context.setEngine(engine);
    context.setConfig(netConfig);
    context.setCurrentState(GameState.IN_GAME);
    context.setTurnPhase(TurnPhase.AWAIT_DRAW);
    context.setCurrentTile(null);
    lastPlacedPos = null;
    aiHandler.clearAI();

    view.setEngineOnBoard(engine);
    view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
    view.scrollToCenter();
    view.refreshAll();

    view.setupPingAction(networkHandler::triggerPing);
    view.startPingTimer();

    if (isNetworkOpponentTurn()) {
      view.setStatus(I18n.t("gui.status.waiting_opponent", engine.whoseTurn().getUserName()));
    } else {
      view.setStatus(I18n.t("gui.status.your_turn"));
    }
  }

  // ── Turn actions ──────────────────────────────────────────

  /** Handles the draw action: draws the next tile for the current player's turn. */
  public void handleDraw() {
    if (context.getTurnPhase() != TurnPhase.AWAIT_DRAW || context.getEngine() == null) {
      return;
    }
    if (networkHandler.isNetworkMode() && isNetworkOpponentTurn()) {
      view.setStatus(I18n.t("gui.status.not_your_turn"));
      return;
    }
    if (context.getEngine().isEndGame()) {
      endGame();
      return;
    }

    try {
      actionService.drawTile(context);
    } catch (CommandException e) {
      endGame();
      return;
    }

    if (networkHandler.isNetworkMode()) {
      networkHandler.sendMoveToServer("draw");
    }

    ITile tile = context.getCurrentTile();
    List<Move> moves = context.getEngine().getBoard().getPossibleMoves(tile);
    if (moves.isEmpty()) {
      autoRedraw();
      return;
    }

    view.setBoardPhase(TurnPhase.AWAIT_PLACE, tile, null);
    view.refreshAll();
    view.setStatus(
        I18n.t(
            "gui.status.drew_tile", context.getEngine().whoseTurn().getUserName(), tile.getId()));
  }

  private void autoRedraw() {
    IGameEngine engine = context.getEngine();
    while (!engine.isEndGame()) {
      try {
        actionService.drawTile(context);
      } catch (CommandException e) {
        endGame();
        return;
      }
      ITile tile = context.getCurrentTile();
      if (!engine.getBoard().getPossibleMoves(tile).isEmpty()) {
        view.setBoardPhase(TurnPhase.AWAIT_PLACE, tile, null);
        view.refreshAll();
        view.setStatus(
            I18n.t(
                "gui.status.drew_tile_autoskip", engine.whoseTurn().getUserName(), tile.getId()));
        return;
      }
    }
    endGame();
  }

  /** Rotates the current tile 90 degrees clockwise. */
  public void handleRotateClockwise() {
    if (context.getCurrentTile() == null || context.getTurnPhase() != TurnPhase.AWAIT_PLACE) {
      return;
    }
    if (isNetworkOpponentTurn()) {
      return;
    }
    try {
      actionService.rotateTile(context, 1);
    } catch (CommandException e) {
      return;
    }
    ITile tile = context.getCurrentTile();
    view.setBoardPhase(TurnPhase.AWAIT_PLACE, tile, null);
    view.renderBoard();
    view.updateTilePreview(tile);
    view.setStatus(I18n.t("gui.status.tile_rotate", tile.getRotation() * 90));
  }

  /** Rotates the current tile 90 degrees counter-clockwise. */
  public void handleRotateCounterClockwise() {
    if (context.getCurrentTile() == null || context.getTurnPhase() != TurnPhase.AWAIT_PLACE) {
      return;
    }
    if (isNetworkOpponentTurn()) {
      return;
    }
    try {
      actionService.rotateTile(context, 3);
    } catch (CommandException e) {
      return;
    }
    ITile tile = context.getCurrentTile();
    view.setBoardPhase(TurnPhase.AWAIT_PLACE, tile, null);
    view.renderBoard();
    view.updateTilePreview(tile);
    view.setStatus(I18n.t("gui.status.tile_rotate", tile.getRotation() * 90));
  }

  /**
   * Handles tile placement at the given board position.
   *
   * @param move the placement move specifying neighbor, side, and rotation
   */
  public void onTilePlaced(Move move) {
    if (context.getCurrentTile() == null) {
      return;
    }
    if (isNetworkOpponentTurn()) {
      return;
    }
    IGameEngine engine = context.getEngine();
    Position nbPos = engine.getBoard().getTilePositionsById().get(move.idTile());
    lastPlacedPos = nbPos.getNeighbor(move.side());

    try {
      boolean placed =
          actionService.placeTile(context, move.idTile(), move.side(), move.rotation());
      if (!placed) {
        view.showError(I18n.t("gui.status.invalid_placement"));
        return;
      }
    } catch (CommandException e) {
      view.showError(e.getMessage());
      return;
    }

    if (networkHandler.isNetworkMode()) {
      networkHandler.sendMoveToServer(
          "place " + move.idTile() + " " + move.side() + " " + move.rotation());
    }

    view.setBoardPhase(TurnPhase.AWAIT_MEEPLE, context.getCurrentTile(), lastPlacedPos);
    view.refreshAll();
    view.setStatus(I18n.t("gui.status.tile_placed"));
  }

  /**
   * Handles meeple placement on the just-placed tile.
   *
   * @param side the side index of the tile segment (0=North, 1=East, 2=South, 3=West, 4=Monastery)
   * @param param the sub-position index within the side
   */
  public void onMeeplePlaced(int side, int param) {
    if (context.getCurrentTile() == null) {
      return;
    }
    if (isNetworkOpponentTurn()) {
      return;
    }

    try {
      actionService.placeMeeple(context, side, param);
    } catch (CommandException e) {
      String msg = e.getMessage();
      view.setStatus(
          msg != null && msg.contains("No meeples")
              ? I18n.t("gui.status.no_meeples")
              : I18n.t("gui.status.zone_occupied"));
      return;
    }

    if (networkHandler.isNetworkMode()) {
      networkHandler.sendMoveToServer("meeple " + side + " " + param);
    }

    lastPlacedPos = null;
    advanceTurn();
  }

  /** Skips meeple placement for the current turn and advances to the next player. */
  public void handleSkipMeeple() {
    if (context.getTurnPhase() != TurnPhase.AWAIT_MEEPLE || context.getEngine() == null) {
      return;
    }
    if (isNetworkOpponentTurn()) {
      return;
    }

    try {
      actionService.skipMeeple(context);
    } catch (CommandException e) {
      view.showError(e.getMessage());
      return;
    }

    if (networkHandler.isNetworkMode()) {
      networkHandler.sendMoveToServer("meeple pass");
    }

    lastPlacedPos = null;
    advanceTurn();
  }

  // ── Turn flow ─────────────────────────────────────────────

  private void advanceTurn() {
    boolean gameOver = actionService.endTurn(context);
    if (gameOver) {
      endGame();
    } else {
      view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
      view.refreshAll();
      IPlayer nextPlayer = context.getEngine().whoseTurn();

      if (networkHandler.isNetworkMode() && isNetworkOpponentTurn()) {
        view.setStatus(I18n.t("gui.status.waiting_next", nextPlayer.getUserName()));
        return;
      }

      view.setStatus(I18n.t("gui.status.start_turn", nextPlayer.getUserName()));
      if (aiHandler.isAI(nextPlayer)) {
        view.runOnUiThread(() -> aiHandler.executeAITurn(aiTurnCallback));
      }
    }
  }

  private void endGame() {
    IGameEngine engine = context.getEngine();
    view.stopPingTimer();
    view.stopBlitzRefresh();
    engine.endGame();
    context.setCurrentState(GameState.GAME_OVER);
    context.setTurnPhase(null);
    view.setBoardPhase(null, null, null);
    view.renderBoard();
    view.refreshAll();

    StringBuilder sb = new StringBuilder(I18n.t("gui.dialog.game_over.scores")).append("\n\n");
    for (int i = 0; i < engine.getPlayerCount(); i++) {
      IPlayer p = engine.getPlayer(i);
      sb.append("  ")
          .append(I18n.t("gui.dialog.game_over.score_line", p.getUserName(), p.getScore()))
          .append("\n");
    }
    List<IPlayer> winners = engine.getWinners();
    sb.append("\n").append(I18n.t("gui.dialog.game_over.winner", winners.get(0).getUserName()));
    String statusMsg =
        I18n.t(
            "gui.status.game_over_winner", winners.get(0).getUserName(), winners.get(0).getScore());

    view.showGameOverDialog(sb.toString(), statusMsg);
    view.fireGameOverCallback();
  }

  // ── Undo / Redo ───────────────────────────────────────────

  /** Undoes the last completed turn and reverts the board to the previous draw phase. */
  public void handleUndo() {
    if (context.getEngine() == null || context.getCurrentState() != GameState.IN_GAME) {
      return;
    }
    if (context.getTurnPhase() != TurnPhase.AWAIT_DRAW) {
      view.setStatus(I18n.t("gui.status.undo_disallowed"));
      return;
    }
    try {
      actionService.undo(context, 1);
      context.setCurrentTile(null);
      lastPlacedPos = null;
      view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
      view.renderBoard();
      view.refreshAll();
      view.setStatus(I18n.t("gui.status.undo_done"));
    } catch (Exception ex) {
      view.setStatus(I18n.t("gui.status.undo_nothing"));
    }
  }

  /** Redoes the last undone turn and reapplies the board state. */
  public void handleRedo() {
    if (context.getEngine() == null || context.getCurrentState() != GameState.IN_GAME) {
      return;
    }
    if (context.getTurnPhase() != TurnPhase.AWAIT_DRAW) {
      view.setStatus(I18n.t("gui.status.redo_disallowed"));
      return;
    }
    try {
      actionService.redo(context, 1);
      context.setCurrentTile(null);
      lastPlacedPos = null;
      view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
      view.renderBoard();
      view.refreshAll();
      view.setStatus(I18n.t("gui.status.redo_done"));
    } catch (Exception ex) {
      view.setStatus(I18n.t("gui.status.redo_nothing"));
    }
  }

  // ── Hint / Pause ──────────────────────────────────────────

  public void handleHint() {
    aiHandler.handleHint(context.getEngine(), context.getCurrentTile());
  }

  public void handlePause() {
    view.setStatus(I18n.t("gui.status.pause_not_impl"));
  }

  // ── Player timeout ────────────────────────────────────────

  /**
   * Called when a blitz-mode player's time runs out; skips the player's turn or ends the game.
   *
   * @param player the player whose time expired
   */
  public void onPlayerTimedOut(IPlayer player) {
    view.showTimeoutAlert(player);
    if (context.getEngine().getPlayerCount() <= 1) {
      view.stopBlitzRefresh();
      context.setCurrentState(GameState.GAME_OVER);
      context.setTurnPhase(null);
      view.setBoardPhase(null, null, null);
      view.renderBoard();
      view.refreshAll();
      view.setStatus(I18n.t("gui.status.game_over_timeout", player.getUserName()));
      view.fireGameOverCallback();
    } else {
      context.setCurrentTile(null);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);
      view.setBoardPhase(TurnPhase.AWAIT_DRAW, null, null);
      view.refreshAll();
      view.setStatus(
          I18n.t("gui.status.start_turn", context.getEngine().whoseTurn().getUserName()));
    }
  }

  // ── Utility ───────────────────────────────────────────────

  private static final String[] HINT_SIDE_KEYS = {
    "gui.hint.side.north",
    "gui.hint.side.east",
    "gui.hint.side.south",
    "gui.hint.side.west",
    "gui.hint.side.monastery"
  };
  private static final String[] HINT_PARAM_KEYS = {
    "gui.hint.param.left", "gui.hint.param.centre", "gui.hint.param.right"
  };

  static String segmentLabel(TileSegment seg) {
    String sideStr =
        seg.side() < HINT_SIDE_KEYS.length
            ? I18n.t(HINT_SIDE_KEYS[seg.side()])
            : "side " + seg.side();
    if (seg.side() == 4) {
      return sideStr;
    }
    String paramStr =
        seg.param() < HINT_PARAM_KEYS.length
            ? I18n.t(HINT_PARAM_KEYS[seg.param()])
            : "param " + seg.param();
    return sideStr + " (" + paramStr + ")";
  }
}
