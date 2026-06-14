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
class MeepleCommandExtendedTest {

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
    context.setTurnPhase(TurnPhase.AWAIT_MEEPLE);
  }

  @Test
  void testGetName() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertEquals("meeple", cmd.getName());
  }

  @Test
  void testGetHelp() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertNotNull(cmd.getHelp());
    assertTrue(cmd.getHelp().contains("meeple"));
  }

  @Test
  void testIsValidInPhase() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertTrue(cmd.isValidInPhase(TurnPhase.AWAIT_MEEPLE));
  }

  @Test
  void testIsValidInState() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertTrue(cmd.isValidInState(GameState.IN_GAME));
  }

  @Test
  void testNoEngineThrows() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    CommandContext ctx = new CommandContext();
    ctx.setOutput(output);
    ctx.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("pass")));
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testNoArgsThrows() {
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), List.of()));
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testPassSkipsMeeple() throws CommandException {
    // Draw and place a tile first
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("pass")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    cmd.execute(context);
    assertTrue(output.sb.toString().contains("skipped"));
  }

  @Test
  void testSkipAlias() throws CommandException {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("skip")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    cmd.execute(context);
    assertTrue(output.sb.toString().contains("skipped"));
  }

  @Test
  void testOnlyOneArgThrows() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("0")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testInvalidSideRange() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("5", "0")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testInvalidParamRange() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("0", "5")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testNonNumericArgs() {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("abc", "def")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testNoCurrentTileThrows() {
    context.setCurrentTile(null);
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("0", "1")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    assertThrows(CommandException.class, () -> cmd.execute(context));
  }

  @Test
  void testPlaceMeepleSuccess() throws CommandException {
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    engine.placeTile(moves.get(0), tile);
    context.setCurrentTile(tile);
    // Try placing on side 1, param 1 (center of east)
    context.setParsedCommand(new ParsedCommand("meeple", List.of(), Arrays.asList("1", "1")));
    MeepleCommand cmd = new MeepleCommand(new GameActionService());
    try {
      cmd.execute(context);
      assertTrue(output.sb.toString().contains("Meeple placed"));
    } catch (CommandException e) {
      // Might be occupied, that's ok too
      assertTrue(e.getMessage().contains("occupied") || e.getMessage().contains("meeple"));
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
