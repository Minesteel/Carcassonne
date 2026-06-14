package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameSidePanelExtendedTest {

  private GameSidePanel panel;
  private GameEngine engine;
  private GameConfig config;

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Toolkit already initialized
    }
  }

  @BeforeEach
  void setUp() throws IOException {
    config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    panel = new GameSidePanel(tc);
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
  }

  @Test
  void testUpdatePlayerInfoWithRealEngine() {
    panel.updatePlayerInfo(engine, GameState.IN_GAME, TurnPhase.AWAIT_DRAW, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoAwaitPlace() {
    engine.drawTile();
    panel.updatePlayerInfo(
        engine, GameState.IN_GAME, TurnPhase.AWAIT_PLACE, engine.getCurrentTile());
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoAwaitMeeple() {
    engine.drawTile();
    panel.updatePlayerInfo(
        engine, GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE, engine.getCurrentTile());
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoGameOver() {
    panel.updatePlayerInfo(engine, GameState.GAME_OVER, TurnPhase.AWAIT_DRAW, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateButtonsAllStates() {
    for (GameState state : GameState.values()) {
      for (TurnPhase phase : TurnPhase.values()) {
        panel.updateButtons(state, phase);
      }
    }
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateTilePreviewWithTile() {
    engine.drawTile();
    panel.updateTilePreview(engine.getCurrentTile());
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateTilePreviewNull() {
    panel.updateTilePreview(null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusConnectedHost() {
    panel.updateNetworkStatus(true, true);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusConnectedClient() {
    panel.updateNetworkStatus(false, true);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusDisconnected() {
    panel.updateNetworkStatus(false, false);
    assertNotNull(panel.getPanel());
  }
}
