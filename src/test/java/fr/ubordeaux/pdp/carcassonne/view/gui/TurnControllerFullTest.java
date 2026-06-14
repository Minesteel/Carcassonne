package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.AIMoveHandler;
import fr.ubordeaux.pdp.carcassonne.controller.GameTurnManager;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TurnControllerFullTest {

  private TurnController tc;
  private GameConfig config;
  private GameWindow window;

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
    config = new GameConfig.Builder().seed(42).build();
    window = new GameWindow();
    tc = new TurnController(config, window);
  }

  @Test
  void testSegmentLabelNorthCenter() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    TileSegment seg = new TileSegment(0, 0, 1);
    String result = (String) m.invoke(null, seg);
    assertNotNull(result);
    assert result.contains("North");
    assert result.contains("centre");
  }

  @Test
  void testSegmentLabelEastLeftCorner() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    TileSegment seg = new TileSegment(0, 1, 0);
    String result = (String) m.invoke(null, seg);
    assertNotNull(result);
    assert result.contains("East");
    assert result.contains("left corner");
  }

  @Test
  void testSegmentLabelMonastery() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    TileSegment seg = new TileSegment(0, 4, 0);
    String result = (String) m.invoke(null, seg);
    assertNotNull(result);
    assert result.contains("monastery");
  }

  @Test
  void testSegmentLabelHighSide() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    TileSegment seg = new TileSegment(0, 10, 0);
    String result = (String) m.invoke(null, seg);
    assertNotNull(result);
    assert result.contains("side 10");
  }

  @Test
  void testSegmentLabelHighParam() throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    TileSegment seg = new TileSegment(0, 0, 10);
    String result = (String) m.invoke(null, seg);
    assertNotNull(result);
    assert result.contains("param 10");
  }

  @Test
  void testGetSearchOpponent() throws Exception {
    GameBoardPane pane = new GameBoardPane();
    GameSidePanel sidePanel = new GameSidePanel(tc);
    ZoomPanHandler zph =
        new ZoomPanHandler(pane, pane, new Group(), new Scale(1, 1), new Translate(0, 0));
    tc.setBoardPane(pane);
    tc.setSidePanel(sidePanel);
    tc.setZoomPan(zph);
    tc.setOnGameOver(() -> {});
    // Inject engine into GameTurnManager via reflection
    var engine = new fr.ubordeaux.pdp.carcassonne.model.GameEngine(config);
    engine.newGame(java.util.Arrays.asList("A", "B"));
    Field managerField = TurnController.class.getDeclaredField("manager");
    managerField.setAccessible(true);
    Object manager = managerField.get(tc);
    Field ctxField = GameTurnManager.class.getDeclaredField("context");
    ctxField.setAccessible(true);
    CommandContext ctx = (CommandContext) ctxField.get(manager);
    ctx.setEngine(engine);
    // getSearchOpponent is now on AIMoveHandler
    Field aiHandlerField = GameTurnManager.class.getDeclaredField("aiHandler");
    aiHandlerField.setAccessible(true);
    Object aiHandler = aiHandlerField.get(manager);
    Method getOpp =
        AIMoveHandler.class.getDeclaredMethod(
            "getSearchOpponent", IGameEngine.class, IPlayer.class);
    getOpp.setAccessible(true);
    IPlayer p0 = engine.getPlayer(0);
    IPlayer p1 = engine.getPlayer(1);
    IPlayer opp = (IPlayer) getOpp.invoke(aiHandler, engine, p0);
    // Opponent of player 0 should be player 1
    assertNotNull(opp);
    assert opp.getUserName().equals("B");
    IPlayer oppOfP1 = (IPlayer) getOpp.invoke(aiHandler, engine, p1);
    assert oppOfP1.getUserName().equals("A");
  }

  @Test
  void testSetOnGameOver() {
    tc.setOnGameOver(() -> {});
    assertNotNull(tc);
  }

  @Test
  void testObserverCallbacksNoOp() {
    // These should not throw before engine is set
    tc.onTileDrawn(null, null);
    tc.onTilePlaced(null, null, null);
    tc.onMeepleSkipped(null);
    tc.onGameEnded(null);
    tc.onScoreUpdated(null, 0);
    tc.onUndoPerformed();
    tc.onRedoPerformed();
    assertNotNull(tc);
  }
}
