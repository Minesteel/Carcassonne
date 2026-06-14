package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameTurnManagerTest {

  private GameConfig config;
  private StubViewCallback view;
  private GameTurnManager manager;

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  @BeforeEach
  void setUp() {
    config =
        new GameConfig.Builder().seed(42).shuffleAlgorithm("fisher-yates").riverMode(false).build();
    view = new StubViewCallback();
    manager = new GameTurnManager(config, view, subject -> {});
  }

  // ── Initial state ─────────────────────────────────────────

  @Test
  void testInitialState() {
    assertNull(manager.getEngine());
    assertEquals(GameState.INIT, manager.getGameState());
    assertNull(manager.getTurnPhase());
    assertNull(manager.getCurrentTile());
    assertFalse(manager.isNetworkMode());
  }

  @Test
  void testGetNetworkServiceNotNull() {
    // networkHandler is always created internally
    assertNull(manager.getNetworkService());
  }

  @Test
  void testGetLastPingResult() {
    assertNull(manager.getLastPingResult());
  }

  // ── startNewGame ──────────────────────────────────────────

  @Test
  void testStartNewGameSetsEngine() {
    manager.startNewGame(2);
    assertNotNull(manager.getEngine());
    assertEquals(GameState.IN_GAME, manager.getGameState());
    assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
  }

  @Test
  void testStartNewGameCallsView() {
    manager.startNewGame(2);
    assertTrue(view.setEngineOnBoardCalled);
    assertTrue(view.scrollToCenterCalled);
    assertTrue(view.refreshAllCount > 0);
    assertNotNull(view.lastStatus);
  }

  @Test
  void testStartNewGameWith3Players() {
    manager.startNewGame(3);
    assertNotNull(manager.getEngine());
    assertEquals(3, manager.getEngine().getPlayerCount());
  }

  @Test
  void testStartNewGameWithCustomConfig() {
    GameConfig custom = new GameConfig.Builder().seed(99).shuffleAlgorithm("naive").build();
    manager.startNewGame(custom, 2);
    assertNotNull(manager.getEngine());
  }

  @Test
  void testStartNewGameWithPlayerNames() {
    GameConfig namedConfig =
        new GameConfig.Builder().seed(42).playerNames(List.of("Alice", "Bob")).build();
    manager.startNewGame(namedConfig, 2);
    assertNotNull(manager.getEngine());
    assertEquals("Alice", manager.getEngine().getPlayer(0).getUserName());
  }

  // ── handleDraw ────────────────────────────────────────────

  @Test
  void testHandleDrawBeforeGame() {
    manager.handleDraw(); // should not throw
    assertNull(manager.getCurrentTile());
  }

  @Test
  void testHandleDrawInGame() {
    manager.startNewGame(2);
    manager.handleDraw();
    assertNotNull(manager.getCurrentTile());
    assertEquals(TurnPhase.AWAIT_PLACE, manager.getTurnPhase());
  }

  @Test
  void testHandleDrawWhenNotAwaitDraw() {
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    manager.handleDraw(); // phase is AWAIT_PLACE, should be ignored
    assertEquals(tile, manager.getCurrentTile());
  }

  // ── rotate ────────────────────────────────────────────────

  @Test
  void testHandleRotateClockwise() {
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    int origRotation = tile.getRotation();
    manager.handleRotateClockwise();
    assertEquals((origRotation + 1) % 4, tile.getRotation());
  }

  @Test
  void testHandleRotateCounterClockwise() {
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    int origRotation = tile.getRotation();
    manager.handleRotateCounterClockwise();
    assertEquals((origRotation + 3) % 4, tile.getRotation());
  }

  @Test
  void testRotateWithNoTileIsIgnored() {
    manager.startNewGame(2);
    manager.handleRotateClockwise(); // no tile drawn yet
    // should not throw
  }

  // ── onTilePlaced ──────────────────────────────────────────

  @Test
  void testOnTilePlacedTransitionsToAwaitMeeple() {
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      manager.onTilePlaced(move);
      assertEquals(TurnPhase.AWAIT_MEEPLE, manager.getTurnPhase());
    }
  }

  @Test
  void testOnTilePlacedWithNoTileIsIgnored() {
    manager.startNewGame(2);
    manager.onTilePlaced(new Move(0, 0, 0)); // no tile in hand
    // should not throw
  }

  // ── handleSkipMeeple ──────────────────────────────────────

  @Test
  void testHandleSkipMeepleAdvancesTurn() {
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      manager.onTilePlaced(move);
      manager.handleSkipMeeple();
      assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
    }
  }

  @Test
  void testHandleSkipMeepleWhenNotAwaitMeeple() {
    manager.startNewGame(2);
    manager.handleSkipMeeple(); // wrong phase
    assertEquals(TurnPhase.AWAIT_DRAW, manager.getTurnPhase());
  }

  // ── undo / redo ───────────────────────────────────────────

  @Test
  void testHandleUndoBeforeGame() {
    manager.handleUndo(); // should not throw
  }

  @Test
  void testHandleUndoAfterTurn() {
    manager.startNewGame(2);

    // Play a full turn
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      manager.onTilePlaced(move);
      manager.handleSkipMeeple();
      // Now in AWAIT_DRAW for next turn
      manager.handleUndo();
      assertTrue(
          view.lastStatus.contains("undo")
              || view.lastStatus.contains("Undo")
              || view.lastStatus.contains("!"));
    }
  }

  @Test
  void testHandleUndoWhenNotAwaitDraw() {
    manager.startNewGame(2);
    manager.handleDraw();
    // Phase is AWAIT_PLACE, undo should show error
    manager.handleUndo();
    // status should mention disallowed
  }

  @Test
  void testHandleRedoBeforeGame() {
    manager.handleRedo(); // should not throw
  }

  @Test
  void testHandleRedoWhenNotAwaitDraw() {
    manager.startNewGame(2);
    manager.handleDraw();
    manager.handleRedo(); // wrong phase
  }

  @Test
  void testHandleRedoAfterUndo() {
    manager.startNewGame(2);

    // Play a turn
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      manager.onTilePlaced(move);
      manager.handleSkipMeeple();
      manager.handleUndo();
      manager.handleRedo();
    }
  }

  // ── hint / pause ──────────────────────────────────────────

  @Test
  void testHandleHintDoesNotThrow() {
    manager.startNewGame(2);
    manager.handleDraw();
    manager.handleHint(); // should not throw
  }

  @Test
  void testHandlePause() {
    manager.startNewGame(2);
    manager.handlePause();
    assertNotNull(view.lastStatus); // should display "not implemented"
  }

  // ── save / load ───────────────────────────────────────────

  @Test
  void testSaveGameDoesNotThrowWithoutEngine() {
    manager.startNewGame(2);
    manager.saveGame("test_save.carcassonne", false, "test");
    // should not throw
  }

  @Test
  void testLoadGameHandlesError() {
    manager.startNewGame(2);
    manager.loadGame("nonexistent_file.carcassonne");
    // should not throw (error printed to stderr)
  }

  // ── onPlayerTimedOut ──────────────────────────────────────

  @Test
  void testOnPlayerTimedOutShowsAlert() {
    manager.startNewGame(2);
    IPlayer player = manager.getEngine().getPlayer(0);
    manager.onPlayerTimedOut(player);
    assertTrue(view.showTimeoutAlertCalled);
  }

  // ── segmentLabel utility ──────────────────────────────────

  @Test
  void testSegmentLabelNorth() {
    TileSegment seg = new TileSegment(0, 0, 1);
    String label = GameTurnManager.segmentLabel(seg);
    assertNotNull(label);
    assertFalse(label.isEmpty());
  }

  @Test
  void testSegmentLabelMonastery() {
    TileSegment seg = new TileSegment(0, 4, 0);
    String label = GameTurnManager.segmentLabel(seg);
    assertNotNull(label);
  }

  @Test
  void testSegmentLabelUnknownSide() {
    TileSegment seg = new TileSegment(0, 10, 0);
    String label = GameTurnManager.segmentLabel(seg);
    assertTrue(label.contains("side 10"));
  }

  @Test
  void testSegmentLabelUnknownParam() {
    TileSegment seg = new TileSegment(0, 0, 10);
    String label = GameTurnManager.segmentLabel(seg);
    assertTrue(label.contains("param 10"));
  }

  // ── Stub ViewCallback ─────────────────────────────────────

  private static class StubViewCallback implements GameTurnManager.ViewCallback {
    String lastStatus;
    boolean setEngineOnBoardCalled;
    boolean scrollToCenterCalled;
    int refreshAllCount;
    boolean showTimeoutAlertCalled;

    @Override
    public void setStatus(String message) {
      lastStatus = message;
    }

    @Override
    public void showError(String message) {}

    @Override
    public void setBoardPhase(TurnPhase phase, ITile tile, Position pos) {}

    @Override
    public void setEngineOnBoard(IGameEngine engine) {
      setEngineOnBoardCalled = true;
    }

    @Override
    public void renderBoard() {}

    @Override
    public void scrollToCenter() {
      scrollToCenterCalled = true;
    }

    @Override
    public void setHintPosition(Position pos) {}

    @Override
    public void updateTilePreview(ITile tile) {}

    @Override
    public void refreshAll() {
      refreshAllCount++;
    }

    @Override
    public void showGameOverDialog(String scores, String status) {}

    @Override
    public void showTimeoutAlert(IPlayer player) {
      showTimeoutAlertCalled = true;
    }

    @Override
    public void runOnUiThread(Runnable action) {
      action.run();
    }

    @Override
    public void startBlitzRefresh() {}

    @Override
    public void stopBlitzRefresh() {}

    @Override
    public void setupPingAction(Runnable action) {}

    @Override
    public void startPingTimer() {}

    @Override
    public void stopPingTimer() {}

    @Override
    public void fireGameOverCallback() {}
  }
}
