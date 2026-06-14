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
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class PlaceCommandTest {

  private final PlaceCommand cmd = new PlaceCommand(new GameActionService());
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute(String... args) throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("place", List.of(), List.of(args)));
    cmd.execute(ctx);
  }

  private GameEngine buildEngine() throws IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    return engine;
  }

  @Test
  void testIsValidInStateInGame() {
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testIsNotValidInStateInit() {
    assertFalse(cmd.isValidInState(GameState.INIT));
  }

  @Test
  void testIsValidInPhaseAwaitPlace() {
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testIsNotValidInPhaseAwaitDraw() {
    assertFalse(cmd.isValidInPhase(TurnPhase.AWAIT_DRAW));
  }

  @Test
  void testGetName() {
    assertEquals("place", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("place"));
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testNoEngineThrows() {
    assertThrows(CommandException.class, () -> execute("0", "0"));
  }

  @Test
  void testNoTileThrows() throws IOException {
    ctx.setEngine(buildEngine());
    assertThrows(CommandException.class, () -> execute("0", "0"));
  }

  @Test
  void testTooFewArgsThrows() throws IOException {
    ctx.setEngine(buildEngine());
    ctx.setCurrentTile(buildEngine().getTiles().get(0));
    assertThrows(CommandException.class, () -> execute("0"));
  }

  @Test
  void testNonIntegerArgsThrows() throws IOException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    assertThrows(CommandException.class, () -> execute("abc", "0"));
  }

  @Test
  void testInvalidSideThrows() throws IOException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    assertThrows(CommandException.class, () -> execute("0", "5"));
  }

  @Test
  void testNegativeSideThrows() throws IOException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    assertThrows(CommandException.class, () -> execute("0", "-1"));
  }

  @Test
  void testNeighborNotOnBoardThrows() throws IOException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    engine.drawTile();
    ctx.setCurrentTile(engine.getCurrentTile());
    assertThrows(CommandException.class, () -> execute("999", "0"));
  }

  // ── happy path ────────────────────────────────────────────

  @Test
  void testPlaceTileSuccess() throws IOException, CommandException {
    GameEngine engine = buildEngine();
    ctx.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    ctx.setCurrentTile(tile);

    // Find a valid move
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move m = moves.get(0);
      execute(String.valueOf(m.idTile()), String.valueOf(m.side()));
      assertEquals(TurnPhase.AWAIT_MEEPLE, ctx.getTurnPhase());
      assertTrue(out.get().contains("placed successfully"));
    }
  }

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
