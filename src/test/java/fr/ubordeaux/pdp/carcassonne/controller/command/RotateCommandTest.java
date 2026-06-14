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
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class RotateCommandTest {

  private final RotateCommand cmd = new RotateCommand(new GameActionService());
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
    ctx.setParsedCommand(new ParsedCommand("rotate", List.of(), List.of(args)));
    cmd.execute(ctx);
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
    assertEquals("rotate", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("rotate"));
  }

  // ── error cases ───────────────────────────────────────────

  @Test
  void testNoTileThrows() {
    CommandException ex = assertThrows(CommandException.class, this::execute);
    assertTrue(ex.getMessage().contains("No tile in hand"));
  }

  @Test
  void testInvalidStepsZeroThrows() throws IOException {
    setUpTile();
    assertThrows(CommandException.class, () -> execute("0"));
  }

  @Test
  void testInvalidStepsFourThrows() throws IOException {
    setUpTile();
    assertThrows(CommandException.class, () -> execute("4"));
  }

  @Test
  void testNonNumericThrows() throws IOException {
    setUpTile();
    CommandException ex = assertThrows(CommandException.class, () -> execute("abc"));
    assertTrue(ex.getMessage().contains("Invalid number"));
  }

  // ── happy path ────────────────────────────────────────────

  @Test
  void testRotateDefaultOneStep() throws IOException, CommandException {
    ITile tile = setUpTile();
    int origRotation = tile.getRotation();
    execute();
    assertEquals((origRotation + 1) % 4, tile.getRotation());
    assertTrue(out.get().contains("90°"));
  }

  @Test
  void testRotateTwoSteps() throws IOException, CommandException {
    ITile tile = setUpTile();
    int origRotation = tile.getRotation();
    execute("2");
    assertEquals((origRotation + 2) % 4, tile.getRotation());
    assertTrue(out.get().contains("180°"));
  }

  @Test
  void testRotateThreeSteps() throws IOException, CommandException {
    ITile tile = setUpTile();
    int origRotation = tile.getRotation();
    execute("3");
    assertEquals((origRotation + 3) % 4, tile.getRotation());
    assertTrue(out.get().contains("270°"));
  }

  @Test
  void testRotateWrapsAround() throws IOException, CommandException {
    ITile tile = setUpTile();
    tile.setRotation(3);
    execute("2");
    assertEquals(1, tile.getRotation());
  }

  @Test
  void testRotatePrintsTileBox() throws IOException, CommandException {
    setUpTile();
    execute();
    assertTrue(out.get().contains("┌───────┐"));
  }

  private ITile setUpTile() throws IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    ctx.setCurrentTile(tile);
    return tile;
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
