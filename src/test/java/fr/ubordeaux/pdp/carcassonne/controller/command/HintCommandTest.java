package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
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
class HintCommandTest {

  private final HintCommand cmd = new HintCommand();
  private CommandContext ctx;
  private CapturingOutput out;

  @BeforeEach
  void setUp() {
    ctx = new CommandContext();
    ctx.setConfig(new GameConfig.Builder().seed(42).build());
    out = new CapturingOutput();
    ctx.setOutput(out);
  }

  private void execute() throws CommandException {
    ctx.setParsedCommand(new ParsedCommand("hint", List.of(), List.of()));
    cmd.execute(ctx);
  }

  @Test
  void testGetName() {
    assertEquals("hint", cmd.getName());
  }

  @Test
  void testGetHelp() {
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("hint"));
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
  void testIsNotValidInStateGameOver() {
    assertFalse(cmd.isValidInState(GameState.GAME_OVER));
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
  void testIsNotValidInPhaseAwaitMeeple() {
    assertFalse(cmd.isValidInPhase(TurnPhase.AWAIT_MEEPLE));
  }

  @Test
  void testNoTileInHand() throws CommandException, IOException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    ctx.setCurrentTile(null);
    execute();
    assertTrue(out.get().contains("No tile in hand"));
  }

  @Test
  void testWithTileComputesBestMove() throws IOException, CommandException {
    GameEngine engine = new GameEngine(ctx.getConfig());
    engine.newGame(Arrays.asList("Alice", "Bob"));
    ctx.setEngine(engine);
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    ctx.setCurrentTile(tile);
    execute();
    // Should print "Computing best move..." regardless
    assertTrue(out.get().contains("Computing best move"));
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
