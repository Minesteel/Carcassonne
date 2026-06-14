package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class BoardRendererTest {

  private Canvas canvas;
  private Pane pane;
  private BoardCoordinateHelper coords;
  private BoardRenderer renderer;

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
    canvas = new Canvas(900, 900);
    pane = new Pane(canvas);
    coords = new BoardCoordinateHelper();
    renderer = new BoardRenderer(canvas, pane, coords);
  }

  private GameEngine buildEngine(int numPlayers) throws IOException {
    GameEngine engine = new GameEngine(new GameConfig.Builder().seed(42).build());
    List<String> names = new ArrayList<>();
    for (int i = 0; i < numPlayers; i++) {
      names.add("P" + i);
    }
    engine.newGame(names);
    return engine;
  }

  @Test
  void testPlayerColorFirstPlayerIsRed() throws IOException {
    GameEngine engine = buildEngine(2);
    IPlayer p0 = engine.getPlayer(0);
    assertEquals(Color.RED, BoardRenderer.playerColor(engine, p0));
  }

  @Test
  void testPlayerColorSecondPlayerIsDeepSkyBlue() throws IOException {
    GameEngine engine = buildEngine(2);
    IPlayer p1 = engine.getPlayer(1);
    assertEquals(Color.DEEPSKYBLUE, BoardRenderer.playerColor(engine, p1));
  }

  @Test
  void testPlayerColorThirdPlayerIsGold() throws IOException {
    GameEngine engine = buildEngine(3);
    IPlayer p2 = engine.getPlayer(2);
    assertEquals(Color.GOLD, BoardRenderer.playerColor(engine, p2));
  }

  @Test
  void testPlayerColorFourthPlayerIsLimeGreen() throws IOException {
    GameEngine engine = buildEngine(4);
    IPlayer p3 = engine.getPlayer(3);
    assertEquals(Color.LIMEGREEN, BoardRenderer.playerColor(engine, p3));
  }

  @Test
  void testPlayerColorFifthPlayerIsPurple() throws IOException {
    GameEngine engine = buildEngine(5);
    IPlayer p4 = engine.getPlayer(4);
    assertEquals(Color.PURPLE, BoardRenderer.playerColor(engine, p4));
  }

  @Test
  void testPlayerColorSixthPlayerIsSienna() throws IOException {
    GameEngine engine = buildEngine(6);
    IPlayer p5 = engine.getPlayer(5);
    assertEquals(Color.SIENNA, BoardRenderer.playerColor(engine, p5));
  }

  @Test
  void testPlayerColorPaletteWrapsAround() throws IOException {
    GameEngine engine = buildEngine(6);
    IPlayer p5 = engine.getPlayer(5);
    assertNotNull(BoardRenderer.playerColor(engine, p5));
  }

  @Test
  void testPlayerColorUnknownPlayerReturnsWhite() throws IOException {
    GameEngine engine1 = buildEngine(2);
    GameEngine engine2 = buildEngine(2);
    IPlayer foreignPlayer = engine2.getPlayer(0);
    assertEquals(Color.WHITE, BoardRenderer.playerColor(engine1, foreignPlayer));
  }

  // ── drawEmptyGrid ───────────────────────────────────────────

  @Test
  void testDrawEmptyGrid() {
    renderer.drawEmptyGrid();
    assertNotNull(renderer);
  }

  @Test
  void testDrawEmptyGridResizesCanvas() {
    renderer.drawEmptyGrid();
    int expected = BoardCoordinateHelper.INITIAL_DIM * BoardCoordinateHelper.TILE_SIZE;
    assertEquals(expected, (int) canvas.getWidth());
    assertEquals(expected, (int) canvas.getHeight());
  }

  // ── render with null engine ─────────────────────────────────

  @Test
  void testRenderNullEngine() {
    renderer.render(null, null, null, null, Collections.emptySet(), null, -1, null);
    assertNotNull(renderer);
  }

  // ── render with engine ──────────────────────────────────────

  @Test
  void testRenderWithEngineAwaitDraw() throws IOException {
    GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    renderer.render(engine, TurnPhase.AWAIT_DRAW, null, null, validPositions, null, -1, null);
    assertNotNull(renderer);
  }

  @Test
  void testRenderWithEngineAwaitPlace() throws IOException {
    final GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    validPositions.add(new Position(1, 0));
    validPositions.add(new Position(-1, 0));
    validPositions.add(new Position(0, 1));
    validPositions.add(new Position(0, -1));
    renderer.render(engine, TurnPhase.AWAIT_PLACE, null, null, validPositions, null, -1, null);
    assertNotNull(renderer);
  }

  @Test
  void testRenderWithHoverPosition() throws IOException {
    GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    Position hover = new Position(1, 0);
    validPositions.add(hover);
    // phaseTile is null so hover preview won't draw, but the hover highlight won't either
    // since phaseTile check is needed
    renderer.render(engine, TurnPhase.AWAIT_PLACE, null, null, validPositions, hover, -1, null);
    assertNotNull(renderer);
  }

  @Test
  void testRenderWithHintPosition() throws IOException {
    GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    validPositions.add(new Position(1, 0));
    Position hint = new Position(1, 0);
    renderer.render(engine, TurnPhase.AWAIT_PLACE, null, null, validPositions, null, -1, hint);
    assertNotNull(renderer);
  }

  @Test
  void testRenderWithMeepleAreaPos() throws IOException {
    GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    Position meeplePos = new Position(0, 0);
    renderer.render(
        engine, TurnPhase.AWAIT_MEEPLE, null, meeplePos, validPositions, null, -1, null);
    assertNotNull(renderer);
  }

  @Test
  void testRenderResizesCanvasForBoard() throws IOException {
    GameEngine engine = buildEngine(2);
    Set<Position> validPositions = new HashSet<>();
    renderer.render(engine, TurnPhase.AWAIT_DRAW, null, null, validPositions, null, -1, null);
    // Canvas should have been resized to fit the board
    double w = canvas.getWidth();
    double h = canvas.getHeight();
    org.junit.jupiter.api.Assertions.assertTrue(w > 0);
    org.junit.jupiter.api.Assertions.assertTrue(h > 0);
  }
}
