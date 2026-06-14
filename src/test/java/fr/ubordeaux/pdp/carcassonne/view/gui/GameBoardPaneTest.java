package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameBoardPaneTest {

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

  private GameEngine buildEngine() throws IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(42).build());
    List<String> names = new ArrayList<>();
    names.add("P0");
    names.add("P1");
    engine.newGame(names);
    return engine;
  }

  // ── construction ──────────────────────────────────────────

  @Test
  void testDefaultConstructor() {
    GameBoardPane pane = new GameBoardPane();
    assertNotNull(pane);
  }

  @Test
  void testConstructorWithNullListener() {
    GameBoardPane pane = new GameBoardPane(null);
    assertNotNull(pane);
  }

  @Test
  void testHasChildren() {
    GameBoardPane pane = new GameBoardPane();
    assertNotNull(pane.getChildren());
  }

  // ── setEngine ─────────────────────────────────────────────

  @Test
  void testSetEngineNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(null);
    assertNotNull(pane);
  }

  @Test
  void testSetEngineReal() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(buildEngine());
    assertNotNull(pane);
  }

  // ── setInteractionListener ─────────────────────────────────

  @Test
  void testSetInteractionListenerNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setInteractionListener(null);
    assertNotNull(pane);
  }

  // ── setPhase with no engine ────────────────────────────────

  @Test
  void testSetPhaseAwaitDrawNoEngine() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitPlaceNoEngine() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(TurnPhase.AWAIT_PLACE, null, null);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitMeepleNoEngine() {
    GameBoardPane pane = new GameBoardPane();
    pane.setPhase(TurnPhase.AWAIT_MEEPLE, null, new Position(0, 0));
    assertNotNull(pane);
  }

  // ── setPhase with engine ───────────────────────────────────

  @Test
  void testSetPhaseAwaitDrawWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(buildEngine());
    pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseAwaitMeepleWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(buildEngine());
    pane.setPhase(TurnPhase.AWAIT_MEEPLE, null, new Position(0, 0));
    assertNotNull(pane);
  }

  // ── setHintPosition ────────────────────────────────────────

  @Test
  void testSetHintPositionNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setHintPosition(null);
    assertNotNull(pane);
  }

  @Test
  void testSetHintPositionNonNull() {
    GameBoardPane pane = new GameBoardPane();
    pane.setHintPosition(new Position(1, 1));
    assertNotNull(pane);
  }

  // ── render ─────────────────────────────────────────────────

  @Test
  void testRenderNoEngine() {
    GameBoardPane pane = new GameBoardPane();
    pane.render();
    assertNotNull(pane);
  }

  @Test
  void testRenderWithEngine() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(buildEngine());
    pane.render();
    assertNotNull(pane);
  }

  @Test
  void testRenderAfterSetPhase() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    pane.setEngine(buildEngine());
    pane.setPhase(TurnPhase.AWAIT_DRAW, null, null);
    pane.render();
    assertNotNull(pane);
  }

  // ── coordinate methods ─────────────────────────────────────

  @Test
  void testToCanvasX() {
    GameBoardPane pane = new GameBoardPane();
    double cx = pane.toCanvasX(0);
    assertTrue(cx > 0);
  }

  @Test
  void testToCanvasY() {
    GameBoardPane pane = new GameBoardPane();
    double cy = pane.toCanvasY(0);
    assertTrue(cy > 0);
  }

  @Test
  void testBoardOriginOnCanvas() {
    GameBoardPane pane = new GameBoardPane();
    double[] origin = pane.boardOriginOnCanvas();
    assertNotNull(origin);
    assertTrue(origin.length == 2);
  }

  @Test
  void testCanvasWidth() {
    GameBoardPane pane = new GameBoardPane();
    assertTrue(pane.canvasWidth() > 0);
  }

  @Test
  void testCanvasHeight() {
    GameBoardPane pane = new GameBoardPane();
    assertTrue(pane.canvasHeight() > 0);
  }

  // ── setPhase with tile ─────────────────────────────────────

  @Test
  void testSetPhaseAwaitPlaceWithTile() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameEngine engine = buildEngine();
    pane.setEngine(engine);
    engine.drawTile();
    fr.ubordeaux.pdp.carcassonne.model.ITile tile = engine.getCurrentTile();
    pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);
    assertNotNull(pane);
  }

  @Test
  void testRenderInAwaitPlaceWithTile() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameEngine engine = buildEngine();
    pane.setEngine(engine);
    engine.drawTile();
    fr.ubordeaux.pdp.carcassonne.model.ITile tile = engine.getCurrentTile();
    pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);
    pane.render();
    assertNotNull(pane);
  }

  @Test
  void testSetPhaseWithHint() throws IOException {
    GameBoardPane pane = new GameBoardPane();
    GameEngine engine = buildEngine();
    pane.setEngine(engine);
    engine.drawTile();
    fr.ubordeaux.pdp.carcassonne.model.ITile tile = engine.getCurrentTile();
    pane.setHintPosition(new Position(1, 0));
    pane.setPhase(TurnPhase.AWAIT_PLACE, tile, null);
    pane.render();
    assertNotNull(pane);
  }
}
