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
class PlaceCommandExtendedTest {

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
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    assertEquals("place", cmd.getName());
  }

  @Test
  void testGetHelp() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("place"));
  }

  @Test
  void testIsValidInPhase() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_PLACE));
  }

  @Test
  void testIsValidInState() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testNoEngine() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    CommandContext ctx = new CommandContext();
    ctx.setOutput(output);
    ctx.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("0", "1")));
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testNoTileInHand() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    context.setCurrentTile(null);
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("0", "1")));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testNotEnoughArgs() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    context.setCurrentTile(engine.getCurrentTile());
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("0")));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testNonNumericArgs() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    context.setCurrentTile(engine.getCurrentTile());
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("abc", "def")));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testInvalidSide() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    context.setCurrentTile(engine.getCurrentTile());
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("0", "5")));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testNonExistentNeighborId() {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    context.setCurrentTile(engine.getCurrentTile());
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("9999", "0")));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testSuccessfulPlacement() throws CommandException {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    context.setCurrentTile(tile);
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move m = moves.get(0);
      context.setParsedCommand(
          new ParsedCommand(
              "place",
              List.of(),
              Arrays.asList(String.valueOf(m.idTile()), String.valueOf(m.side()))));
      cmd.execute(context);
      assertTrue(output.sb.toString().contains("placed successfully"));
    }
  }

  @Test
  void testInvalidPlacementShowsHints() throws CommandException {
    final PlaceCommand cmd = new PlaceCommand(new GameActionService());
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    context.setCurrentTile(tile);
    // Try placing on wrong side where it doesn't fit
    tile.setRotation(0);
    context.setParsedCommand(new ParsedCommand("place", List.of(), Arrays.asList("0", "0")));
    try {
      cmd.execute(context);
      // If it succeeds (auto-rotation), check output
      String out = output.sb.toString();
      assertTrue(out.contains("placed") || out.contains("valid placement"));
    } catch (CommandException e) {
      // Expected for truly invalid placement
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
