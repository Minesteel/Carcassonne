package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.controller.GameTurnManager;
import fr.ubordeaux.pdp.carcassonne.model.GameObserverAdapter;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ISubject;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/**
 * Thin UI layer for the turn flow. Delegates all game logic to {@link GameTurnManager} and handles
 * only JavaFX-specific concerns: rendering, dialogs, timelines, and observer callbacks.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class TurnController extends GameObserverAdapter
    implements BoardInteractionListener, GameTurnManager.ViewCallback {

  private final GameWindow window;
  private GameBoardPane boardPane;
  private GameSidePanel sidePanel;
  private ZoomPanHandler zoomPan;
  private Runnable onGameOver;

  private final GameTurnManager manager;

  // Blitz mode - periodic 1-second refresh to update the countdown display
  private Timeline blitzTimeline;

  // Network ping timer
  private Timeline pingTimeline;
  private Runnable pingAction;

  // Drag-and-drop state
  private static final int DRAG_TILE_SIZE = 80;
  private static final double DRAG_OPACITY = 0.70;
  private Canvas dragCanvas;
  private EventHandler<MouseEvent> dragMoveHandler;
  private EventHandler<MouseEvent> dragReleaseHandler;

  TurnController(GameConfig config, GameWindow window) {
    this.window = window;
    this.manager = new GameTurnManager(config, this, this);
  }

  void setBoardPane(GameBoardPane boardPane) {
    this.boardPane = boardPane;
  }

  void setSidePanel(GameSidePanel sidePanel) {
    this.sidePanel = sidePanel;
  }

  void setZoomPan(ZoomPanHandler zoomPan) {
    this.zoomPan = zoomPan;
  }

  void setOnGameOver(Runnable callback) {
    this.onGameOver = callback;
  }

  // ── Delegation to GameTurnManager ─────────────────────────

  void loadGame(String filename) {
    manager.loadGame(filename);
  }

  void saveGame(String filename, boolean isRestart, String comment) {
    manager.saveGame(filename, isRestart, comment);
  }

  boolean isNetworkMode() {
    return manager.isNetworkMode();
  }

  boolean isGameInProgress() {
    return manager.getGameState() == fr.ubordeaux.pdp.carcassonne.model.GameState.IN_GAME;
  }

  void leaveNetworkGame() {
    manager.leaveNetworkGame();
  }

  void startNewGame(int numPlayers) {
    manager.startNewGame(numPlayers);
  }

  void startNewGame(GameConfig newConfig, int numPlayers) {
    manager.startNewGame(newConfig, numPlayers);
  }

  void startNetworkGame(
      GameConfig netConfig, List<String> playerNames, int myIndex, NetworkService service) {
    manager.startNetworkGame(netConfig, playerNames, myIndex, service);
  }

  void handleDraw() {
    manager.handleDraw();
  }

  void handleRotateClockwise() {
    manager.handleRotateClockwise();
  }

  void handleRotateCounterClockwise() {
    manager.handleRotateCounterClockwise();
  }

  void handleSkipMeeple() {
    manager.handleSkipMeeple();
  }

  void handleUndo() {
    manager.handleUndo();
  }

  void handleRedo() {
    manager.handleRedo();
  }

  void handleHint() {
    manager.handleHint();
  }

  void handlePause() {
    manager.handlePause();
  }

  // ── Drag-and-drop tile placement ─────────────────────────

  /**
   * Starts a drag-and-drop interaction for tile placement.
   *
   * @param e the mouse pressed event on the tile preview
   */
  void startTileDrag(MouseEvent e) {
    ITile tile = manager.getCurrentTile();
    if (tile == null || dragCanvas != null) {
      return;
    }

    // Create floating tile canvas
    dragCanvas = new Canvas(DRAG_TILE_SIZE, DRAG_TILE_SIZE);
    dragCanvas.setOpacity(DRAG_OPACITY);
    dragCanvas.setMouseTransparent(true);
    TileRenderer.drawTile(dragCanvas.getGraphicsContext2D(), tile, 0, 0, DRAG_TILE_SIZE);

    window.addOverlay(dragCanvas);
    updateDragPosition(e.getSceneX(), e.getSceneY());

    // Register scene-level handlers for drag and release
    dragMoveHandler = this::onDragMoved;
    dragReleaseHandler = this::onDragDropped;
    window.getStage().getScene().addEventFilter(MouseEvent.MOUSE_DRAGGED, dragMoveHandler);
    window.getStage().getScene().addEventFilter(MouseEvent.MOUSE_RELEASED, dragReleaseHandler);
  }

  private void onDragMoved(MouseEvent e) {
    updateDragPosition(e.getSceneX(), e.getSceneY());

    // Update board hover for ghost tile feedback
    Position boardPos = boardPane.positionFromScene(e.getSceneX(), e.getSceneY());
    boardPane.setDragHover(boardPos);
  }

  private void onDragDropped(MouseEvent e) {
    Position boardPos = boardPane.positionFromScene(e.getSceneX(), e.getSceneY());
    Move move = boardPane.tryFindMoveFor(boardPos);
    cleanupDrag();
    if (move != null) {
      onTilePlaced(move);
    }
  }

  private void updateDragPosition(double sceneX, double sceneY) {
    if (dragCanvas != null) {
      dragCanvas.setTranslateX(sceneX - DRAG_TILE_SIZE / 2.0);
      dragCanvas.setTranslateY(sceneY - DRAG_TILE_SIZE / 2.0);
    }
  }

  private void cleanupDrag() {
    if (dragCanvas != null) {
      window.removeOverlay(dragCanvas);
      dragCanvas = null;
    }
    if (dragMoveHandler != null) {
      window.getStage().getScene().removeEventFilter(MouseEvent.MOUSE_DRAGGED, dragMoveHandler);
      dragMoveHandler = null;
    }
    if (dragReleaseHandler != null) {
      window.getStage().getScene().removeEventFilter(MouseEvent.MOUSE_RELEASED, dragReleaseHandler);
      dragReleaseHandler = null;
    }
    // Clear board hover state
    boardPane.setDragHover(null);
  }

  // ── BoardInteractionListener ──────────────────────────────

  @Override
  public void onTilePlaced(Move move) {
    manager.onTilePlaced(move);
  }

  @Override
  public void onMeeplePlaced(int side, int param) {
    manager.onMeeplePlaced(side, param);
  }

  // ── GameObserverAdapter (observer callbacks from engine) ──

  @Override
  public void onMeeplePlaced(IPlayer player, TileSegment segment) {
    refreshIfOnFxThread();
  }

  @Override
  public void onPlayerTimedOut(IPlayer player) {
    Platform.runLater(
        () -> {
          window.setStatus(I18n.t("gui.status.player_timeout", player.getUserName()));
          manager.onPlayerTimedOut(player);
        });
  }

  @Override
  public void update(ISubject subject) {
    refreshIfOnFxThread();
  }

  @Override
  public void onGameStarted(List<IPlayer> players, ITile firstTile) {
    refreshIfOnFxThread();
  }

  @Override
  public void onTurnAdvanced(IPlayer nextPlayer) {
    refreshIfOnFxThread();
  }

  @Override
  public void onScoreUpdated(IPlayer player, int newScore) {
    refreshIfOnFxThread();
  }

  @Override
  public void onUndoPerformed() {
    refreshIfOnFxThread();
  }

  @Override
  public void onRedoPerformed() {
    refreshIfOnFxThread();
  }

  @Override
  public void onError(String message) {
    window.showError(message);
  }

  // ── ViewCallback implementation ───────────────────────────

  @Override
  public void setStatus(String message) {
    window.setStatus(message);
  }

  @Override
  public void showError(String message) {
    window.showError(message);
  }

  @Override
  public void setBoardPhase(TurnPhase phase, ITile tile, Position pos) {
    boardPane.setPhase(phase, tile, pos);
  }

  @Override
  public void setEngineOnBoard(IGameEngine engine) {
    boardPane.setEngine(engine);
  }

  @Override
  public void renderBoard() {
    boardPane.render();
  }

  @Override
  public void scrollToCenter() {
    zoomPan.scrollToCenter();
  }

  @Override
  public void setHintPosition(Position pos) {
    boardPane.setHintPosition(pos);
  }

  @Override
  public void updateTilePreview(ITile tile) {
    sidePanel.updateTilePreview(tile);
  }

  @Override
  public void refreshAll() {
    sidePanel.updatePlayerInfo(
        manager.getEngine(),
        manager.getGameState(),
        manager.getTurnPhase(),
        manager.getCurrentTile());
    sidePanel.updateTilePreview(manager.getCurrentTile());
    sidePanel.updateButtons(manager.getGameState(), manager.getTurnPhase());
    if (manager.isNetworkMode() && manager.getNetworkService() != null) {
      NetworkService ns = manager.getNetworkService();
      boolean serverRunning = ns.serverStatus().serverRunning();
      boolean connected = ns.isConnected();
      String endpoint = ns.getEndpoint();
      sidePanel.updateNetworkStatus(
          serverRunning, connected, endpoint, manager.getLastPingResult());
    }
    boardPane.render();
  }

  @Override
  public void showGameOverDialog(String scoresContent, String statusMessage) {
    window.setStatus(statusMessage);
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(I18n.t("gui.dialog.game_over.title"));
    alert.setHeaderText(I18n.t("gui.dialog.game_over.header"));
    alert.setContentText(scoresContent);
    alert.showAndWait();
  }

  @Override
  public void showTimeoutAlert(IPlayer player) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle(I18n.t("gui.dialog.timeout.title"));
    alert.setHeaderText(I18n.t("gui.dialog.timeout.header", player.getUserName()));
    alert.setContentText(I18n.t("gui.dialog.timeout.content", player.getUserName()));
    alert.show();
  }

  @Override
  public void runOnUiThread(Runnable action) {
    Platform.runLater(action);
  }

  @Override
  public void startBlitzRefresh() {
    stopBlitzRefresh();
    blitzTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> refreshAll()));
    blitzTimeline.setCycleCount(Timeline.INDEFINITE);
    blitzTimeline.play();
  }

  @Override
  public void stopBlitzRefresh() {
    if (blitzTimeline != null) {
      blitzTimeline.stop();
      blitzTimeline = null;
    }
  }

  @Override
  public void setupPingAction(Runnable action) {
    this.pingAction = action;
    sidePanel.setPingAction(action);
  }

  @Override
  public void startPingTimer() {
    stopPingTimer();
    if (pingAction != null) {
      pingAction.run();
    }
    pingTimeline = new Timeline(
        new KeyFrame(
            Duration.seconds(10),
            e -> {
              if (pingAction != null) {
                pingAction.run();
              }
            }));
    pingTimeline.setCycleCount(Timeline.INDEFINITE);
    pingTimeline.play();
  }

  @Override
  public void stopPingTimer() {
    if (pingTimeline != null) {
      pingTimeline.stop();
      pingTimeline = null;
    }
  }

  @Override
  public void fireGameOverCallback() {
    if (onGameOver != null) {
      onGameOver.run();
    }
  }

  // ── Internal helpers ──────────────────────────────────────

  void refresh() {
    refreshAll();
  }

  private void refreshIfOnFxThread() {
    if (Platform.isFxApplicationThread()) {
      refreshAll();
    }
  }
}
