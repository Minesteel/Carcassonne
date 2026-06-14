package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class DrawCommandTest {

  private final DrawCommand cmd = new DrawCommand(new GameActionService());
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private GameEngine buildEngine() throws IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  private void execute() throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("draw", List.of(), List.of()));
    cmd.execute(ctx);
  }

  // ── state validation ──────────────────────────────────────

  @Test
  void testIsValidInStateInGame() {
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testIsValidInStateInit() {
    assertFalse(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsValidInStateGameOver() {
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
  }

  @Test
  void testIsValidInPhaseAwaitDraw() {
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testIsValidInPhaseAwaitPlace() {
    assertFalse(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testIsValidInPhaseAwaitMeeple() {
    assertFalse(cmd.isValidInPhase(TurnPhase.AWAIT_MEEPLE));
  }

  @Test
  void testGetName() {
    assertEquals("draw", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("draw"));
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testNoEngineThrows() {
    assertThrows(CommandException.class, this::execute);
  }

  @Test
  void testNoEngineMessage() {
    CommandException ex = assertThrows(CommandException.class, this::execute);
    assertTrue(ex.getMessage().contains("No game in progress"));
  }

  // ── happy path ────────────────────────────────────────────

  @Test
  void testDrawTileSuccess() throws Exception {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    execute();
    assertNotNull(ctx.getCurrentTile());
  }

  @Test
  void testDrawTileSetsPhaseToAwaitPlace() throws Exception {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    execute();
    assertEquals(TurnPhase.AWAIT_PLACE, ctx.getTurnPhase());
  }

  @Test
  void testDrawTilePrintsPlayerName() throws Exception {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    execute();
    assertTrue(out.get().contains("turn"));
  }

  @Test
  void testDrawTilePrintsTileBox() throws Exception {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    execute();
    assertTrue(out.get().contains("┌───────┐"));
    assertTrue(out.get().contains("└───────┘"));
  }

  // ── sideChar ──────────────────────────────────────────────

  @Test
  void testSideCharCity() {
    assertEquals("C", DrawCommand.sideChar(SideType.CITY));
  }

  @Test
  void testSideCharField() {
    assertEquals("F", DrawCommand.sideChar(SideType.FIELD));
  }

  @Test
  void testSideCharRoad() {
    assertEquals("R", DrawCommand.sideChar(SideType.ROAD));
  }

  @Test
  void testSideCharStream() {
    assertEquals("S", DrawCommand.sideChar(SideType.STREAM));
  }

  // ── printTile ─────────────────────────────────────────────

  @Test
  void testPrintTile() throws Exception {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    ctx.setCurrentState(GameState.IN_GAME);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput tileOut = new CapturingOutput();
    DrawCommand.printTile(tileOut, tile);
    assertTrue(tileOut.get().contains("Tile #"));
    assertTrue(tileOut.get().contains("rotation"));
  }

  // ── printTileWithMeeple ───────────────────────────────────

  @Test
  void testPrintTileWithMeepleNorthCenter() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 0, 1);
    assertTrue(mockOut.get().contains("@"));
    assertTrue(mockOut.get().contains("@=meeple"));
  }

  @Test
  void testPrintTileWithMeepleWestCenter() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 3, 1);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleNWCorner() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 0, 0);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleSECorner() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 2, 0);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleEastCenter() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 1, 1);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleSouthCenter() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 2, 1);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleSWCorner() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 3, 0);
    assertTrue(mockOut.get().contains("@"));
  }

  @Test
  void testPrintTileWithMeepleNECorner() throws Exception {
    GameEngine engine = buildEngine();
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    CapturingOutput mockOut = new CapturingOutput();
    DrawCommand.printTileWithMeeple(mockOut, tile, 1, 0);
    assertTrue(mockOut.get().contains("@"));
  }

  // ── helper ────────────────────────────────────────────────

  private static class CapturingOutput implements CommandOutput {
    private final StringBuilder buf = new StringBuilder();

    @Override
    public void println(String msg) {
      buf.append(msg).append('\n');
    }

    @Override
    public void print(String msg) {
      buf.append(msg);
    }

    @Override
    public void printf(String fmt, Object... args) {
      buf.append(String.format(fmt, args));
    }

    public String get() {
      return buf.toString();
    }
  }
}
