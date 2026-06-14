package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class GameTurnManagerExtendedCoverageTest {

  private RecordingView view;

  @BeforeAll
  static void initI18n() {
    I18n.init();
  }

  @BeforeEach
  void setUp() {
    view = new RecordingView();
  }

  @Test
  void leaveNetworkGameWhenNotNetworkDoesNotThrow() {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.startNewGame(2);
    manager.leaveNetworkGame();
    // Should not throw
  }

  @Test
  void saveGameWithValidPath() {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.startNewGame(2);
    // Play a turn before saving
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    if (tile != null) {
      List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
      if (!moves.isEmpty()) {
        Move m = moves.get(0);
        tile.setRotation(m.rotation());
        manager.onTilePlaced(m);
        manager.handleSkipMeeple();
      }
    }
    manager.saveGame("games_save/test_gtm_save.carcassonne", false, "test");
    // Clean up
    new java.io.File("games_save/test_gtm_save.carcassonne").delete();
  }

  @Test
  void handleRotateCounterClockwiseWithTile() {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.startNewGame(2);
    manager.handleDraw();
    ITile tile = manager.getCurrentTile();
    if (tile != null) {
      int origRotation = tile.getRotation();
      manager.handleRotateCounterClockwise();
      assertEquals((origRotation + 3) % 4, tile.getRotation());
    }
  }

  @Test
  void startNewGameWithAIStrategies() throws InterruptedException {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .aiStrategies(Map.of(1, "random"))
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.startNewGame(2);
    assertNotNull(manager.getEngine());
    assertEquals(GameState.IN_GAME, manager.getGameState());
  }

  @Test
  void segmentLabelAllSidesAndParams() {
    // Test all four sides (0-3) with all three params (0-2)
    for (int side = 0; side <= 3; side++) {
      for (int param = 0; param <= 2; param++) {
        String label = GameTurnManager.segmentLabel(new TileSegment(0, side, param));
        assertNotNull(label);
      }
    }
    // Side 4 = monastery
    String monasteryLabel = GameTurnManager.segmentLabel(new TileSegment(0, 4, 0));
    assertNotNull(monasteryLabel);
  }

  @Test
  void multipleDrawPlaceSkipCycles() {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.startNewGame(2);

    for (int i = 0; i < 10; i++) {
      if (manager.getGameState() == GameState.GAME_OVER) {
        break;
      }
      if (manager.getTurnPhase() != TurnPhase.AWAIT_DRAW) {
        break;
      }

      try {
        manager.handleDraw();
      } catch (NullPointerException e) {
        break;
      }
      if (manager.getGameState() == GameState.GAME_OVER) {
        break;
      }

      ITile tile = manager.getCurrentTile();
      if (tile == null) {
        break;
      }
      List<Move> moves = manager.getEngine().getBoard().getPossibleMoves(tile);
      if (moves.isEmpty()) {
        continue;
      }
      Move move = moves.get(0);
      tile.setRotation(move.rotation());
      manager.onTilePlaced(move);

      // Try meeple placement on some turns
      if (i % 2 == 0) {
        IPlayer player = manager.getEngine().whoseTurn();
        if (player.hasMeeples()) {
          Set<TileSegment> segs = manager.getEngine().getBoard().getSegmentsById(tile.getId());
          boolean placed = false;
          for (TileSegment seg : segs) {
            if (manager.getEngine().getBoard().isValidMeeple(seg, player)) {
              manager.onMeeplePlaced(seg.side(), seg.param());
              placed = true;
              break;
            }
          }
          if (!placed) {
            manager.handleSkipMeeple();
          }
        } else {
          manager.handleSkipMeeple();
        }
      } else {
        manager.handleSkipMeeple();
      }
    }
    assertTrue(view.refreshAllCount > 0);
  }

  @Test
  void handleHintBeforeGameDoesNotThrow() {
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    GameTurnManager manager = new GameTurnManager(config, view, subject -> {
    });
    manager.handleHint();
    // Should not throw even before game started
  }

  // ── Recording ViewCallback ─────────────────────────────────

  private static class RecordingView implements GameTurnManager.ViewCallback {
    String lastStatus;
    int refreshAllCount;

    @Override
    public void setStatus(String msg) {
      lastStatus = msg;
    }

    @Override
    public void showError(String msg) {
    }

    @Override
    public void setBoardPhase(TurnPhase phase, ITile tile, Position pos) {
    }

    @Override
    public void setEngineOnBoard(IGameEngine engine) {
    }

    @Override
    public void renderBoard() {
    }

    @Override
    public void scrollToCenter() {
    }

    @Override
    public void setHintPosition(Position pos) {
    }

    @Override
    public void updateTilePreview(ITile tile) {
    }

    @Override
    public void refreshAll() {
      refreshAllCount++;
    }

    @Override
    public void showGameOverDialog(String s, String st) {
    }

    @Override
    public void showTimeoutAlert(IPlayer player) {
    }

    @Override
    public void runOnUiThread(Runnable action) {
      action.run();
    }

    @Override
    public void startBlitzRefresh() {
    }

    @Override
    public void stopBlitzRefresh() {
    }

    @Override
    public void setupPingAction(Runnable action) {
    }

    @Override
    public void startPingTimer() {
    }

    @Override
    public void stopPingTimer() {
    }

    @Override
    public void fireGameOverCallback() {
    }
  }
}
