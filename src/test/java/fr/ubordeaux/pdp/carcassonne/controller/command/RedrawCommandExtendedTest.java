package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
class RedrawCommandExtendedTest {

  private GameEngine engine;
  private CommandContext context;
  private CapturingOutput output;

  @BeforeEach
  void setUp() throws IOException {
    GameConfig config = new GameConfig.Builder().seed(42).build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    output = new CapturingOutput();
    context = new CommandContext();
    context.setEngine(engine);
    context.setOutput(output);
    context.setCurrentState(GameState.IN_GAME);
    context.setTurnPhase(TurnPhase.AWAIT_PLACE);
  }

  @Test
  void testGetName() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    assertEquals("redraw", cmd.getName());
  }

  @Test
  void testGetHelp() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("redraw"));
  }

  @Test
  void testIsValidInPhase() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testIsValidInState() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testNoEngine() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    CommandContext ctx = new CommandContext();
    ctx.setOutput(output);
    ctx.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testNoTileInHand() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    context.setCurrentTile(null);
    context.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testRedrawNotAllowedWhenPlacementsExist() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));
    // Most tiles will have valid placements
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      assertThrows(CommandException.class, () -> cmd.execute(context));
    }
  }

  static class CapturingOutput implements CommandOutput {
    final StringBuilder sb = new StringBuilder();

    @Override
    public void println(String s) {
      sb.append(s).append('\n');
    }

    @Override
    public void print(String s) {
      sb.append(s);
    }

    @Override
    public void printf(String format, Object... args) {
      sb.append(String.format(format, args));
    }
  }
}
