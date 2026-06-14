package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.GameTurnManager;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class TurnControllerTest {

  private TurnController tc;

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
    tc = new TurnController(config, window);
  }

  // ── construction ───────────────────────────────────────────

  @Test
  void testConstruction() {
    assertNotNull(tc);
  }

  @Test
  void testSetBoardPane() {
    GameBoardPane pane = new GameBoardPane();
    tc.setBoardPane(pane);
    assertNotNull(tc);
  }

  @Test
  void testSetSidePanel() {
    GameSidePanel panel = new GameSidePanel(tc);
    tc.setSidePanel(panel);
    assertNotNull(tc);
  }

  @Test
  void testSetOnGameOver() {
    tc.setOnGameOver(() -> {});
    assertNotNull(tc);
  }

  // ── segmentLabel via reflection ────────────────────────────

  private static String invokeSegmentLabel(TileSegment seg) throws Exception {
    Method m = GameTurnManager.class.getDeclaredMethod("segmentLabel", TileSegment.class);
    m.setAccessible(true);
    return (String) m.invoke(null, seg);
  }

  @Test
  void testSegmentLabelNorthLeftCorner() throws Exception {
    // side=0 → "North", param=0 → "left corner"
    assertEquals("North (left corner)", invokeSegmentLabel(new TileSegment(1, 0, 0)));
  }

  @Test
  void testSegmentLabelEastCentre() throws Exception {
    // side=1 → "East", param=1 → "centre"
    assertEquals("East (centre)", invokeSegmentLabel(new TileSegment(1, 1, 1)));
  }

  @Test
  void testSegmentLabelSouthRightCorner() throws Exception {
    // side=2 → "South", param=2 → "right corner"
    assertEquals("South (right corner)", invokeSegmentLabel(new TileSegment(1, 2, 2)));
  }

  @Test
  void testSegmentLabelWest() throws Exception {
    // side=3 → "West", param=0 → "left corner"
    assertEquals("West (left corner)", invokeSegmentLabel(new TileSegment(1, 3, 0)));
  }

  @Test
  void testSegmentLabelMonastery() throws Exception {
    // side=4 → "monastery", returns just the side label
    assertEquals("monastery", invokeSegmentLabel(new TileSegment(1, 4, 0)));
  }

  @Test
  void testSegmentLabelUnknownSide() throws Exception {
    // side=5 → "side 5"
    String result = invokeSegmentLabel(new TileSegment(1, 5, 0));
    assertEquals("side 5 (left corner)", result);
  }

  @Test
  void testSegmentLabelUnknownParam() throws Exception {
    // param=3 → "param 3"
    String result = invokeSegmentLabel(new TileSegment(1, 0, 3));
    assertEquals("North (param 3)", result);
  }

  @Test
  void testSegmentLabelUnknownSideAndParam() throws Exception {
    // side=10, param=7 → "side 10 (param 7)"
    assertEquals("side 10 (param 7)", invokeSegmentLabel(new TileSegment(1, 10, 7)));
  }

  // ── observer callbacks (no-op when no FX thread) ───────────

  @Test
  void testUpdateObserverDoesNotThrow() {
    tc.update(null);
  }

  @Test
  void testOnGameStartedDoesNotThrow() {
    tc.onGameStarted(null, null);
  }

  @Test
  void testOnTurnAdvancedDoesNotThrow() {
    tc.onTurnAdvanced(null);
  }

  @Test
  void testOnScoreUpdatedDoesNotThrow() {
    tc.onScoreUpdated(null, 0);
  }

  @Test
  void testOnUndoPerformedDoesNotThrow() {
    tc.onUndoPerformed();
  }

  @Test
  void testOnRedoPerformedDoesNotThrow() {
    tc.onRedoPerformed();
  }

  @Test
  void testOnMeeplePlacedObserverDoesNotThrow() {
    tc.onMeeplePlaced(null, null);
  }
}
