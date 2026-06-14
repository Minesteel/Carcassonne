package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameSidePanelTest {

  private GameSidePanel panel;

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
  void setUp() {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameWindow window = new GameWindow();
    TurnController tc = new TurnController(config, window);
    panel = new GameSidePanel(tc);
  }

  // ── construction ──────────────────────────────────────────

  @Test
  void testGetPanel() {
    assertNotNull(panel.getPanel());
  }

  @Test
  void testGetPanelHasChildren() {
    assertNotNull(panel.getPanel().getChildren());
  }

  // ── updatePlayerInfo ──────────────────────────────────────

  @Test
  void testUpdatePlayerInfoNullEngine() {
    panel.updatePlayerInfo(null, null, null, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoWithEngine() throws IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(1).build());
    panel.updatePlayerInfo(engine, GameState.IN_GAME, TurnPhase.AWAIT_DRAW, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoGameOver() throws IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(1).build());
    panel.updatePlayerInfo(engine, GameState.GAME_OVER, null, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdatePlayerInfoInit() throws IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(1).build());
    panel.updatePlayerInfo(engine, GameState.INIT, null, null);
    assertNotNull(panel.getPanel());
  }

  // ── updateButtons ──────────────────────────────────────────

  @Test
  void testUpdateButtonsInit() {
    panel.updateButtons(GameState.INIT, null);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateButtonsInGameAwaitDraw() {
    panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_DRAW);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateButtonsInGameAwaitPlace() {
    panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_PLACE);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateButtonsInGameAwaitMeeple() {
    panel.updateButtons(GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateButtonsGameOver() {
    panel.updateButtons(GameState.GAME_OVER, null);
    assertNotNull(panel.getPanel());
  }

  // ── tile preview ──────────────────────────────────────────

  @Test
  void testClearTilePreview() {
    panel.clearTilePreview();
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateTilePreviewNull() {
    panel.updateTilePreview(null);
    assertNotNull(panel.getPanel());
  }

  // ── updateNetworkStatus ────────────────────────────────────

  @Test
  void testUpdateNetworkStatusBothFalse() {
    panel.updateNetworkStatus(false, false);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusServerRunning() {
    panel.updateNetworkStatus(true, false);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusClientConnected() {
    panel.updateNetworkStatus(false, true);
    assertNotNull(panel.getPanel());
  }

  @Test
  void testUpdateNetworkStatusBothTrue() {
    panel.updateNetworkStatus(true, true);
    assertNotNull(panel.getPanel());
  }

  // ── phaseLabel via reflection ──────────────────────────────

  private String invokePhaseLabel(GameState gs, TurnPhase tp) throws Exception {
    Method m =
        GameSidePanel.class.getDeclaredMethod("phaseLabel", GameState.class, TurnPhase.class);
    m.setAccessible(true);
    return (String) m.invoke(panel, gs, tp);
  }

  @Test
  void testPhaseLabelGameOver() throws Exception {
    assertEquals("Game Over", invokePhaseLabel(GameState.GAME_OVER, null));
  }

  @Test
  void testPhaseLabelInit() throws Exception {
    assertEquals("Start a new game", invokePhaseLabel(GameState.INIT, null));
  }

  @Test
  void testPhaseLabelInGameAwaitDraw() throws Exception {
    assertEquals("Draw a tile", invokePhaseLabel(GameState.IN_GAME, TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testPhaseLabelInGameAwaitPlace() throws Exception {
    assertEquals("Place your tile", invokePhaseLabel(GameState.IN_GAME, TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testPhaseLabelInGameAwaitMeeple() throws Exception {
    assertEquals(
        "Place meeple or skip", invokePhaseLabel(GameState.IN_GAME, TurnPhase.AWAIT_MEEPLE));
  }

  // ── turnPhaseLabel via reflection ──────────────────────────

  private String invokeTurnPhaseLabel(TurnPhase tp) throws Exception {
    Method m = GameSidePanel.class.getDeclaredMethod("turnPhaseLabel", TurnPhase.class);
    m.setAccessible(true);
    return (String) m.invoke(panel, tp);
  }

  @Test
  void testTurnPhaseLabelAwaitDraw() throws Exception {
    assertEquals("Draw a tile", invokeTurnPhaseLabel(TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testTurnPhaseLabelAwaitPlace() throws Exception {
    assertEquals("Place your tile", invokeTurnPhaseLabel(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testTurnPhaseLabelAwaitMeeple() throws Exception {
    assertEquals("Place meeple or skip", invokeTurnPhaseLabel(TurnPhase.AWAIT_MEEPLE));
  }
}
