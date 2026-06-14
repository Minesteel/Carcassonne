package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
class CommandContextTest {

  @Test
  void testDefaultState() {
    CommandContext ctx = new CommandContext();
    assertEquals(GameState.INIT, ctx.getCurrentState());
  }

  @Test
  void testSetAndGetConfig() {
    CommandContext ctx = new CommandContext();
    GameConfig config = new GameConfig.Builder().seed(42).build();
    ctx.setConfig(config);
    assertEquals(config, ctx.getConfig());
  }

  @Test
  void testSetAndGetEngine() {
    CommandContext ctx = new CommandContext();
    assertNull(ctx.getEngine());
    ctx.setEngine(null);
    assertNull(ctx.getEngine());
  }

  @Test
  void testSetAndGetCurrentState() {
    CommandContext ctx = new CommandContext();
    ctx.setCurrentState(GameState.IN_GAME);
    assertEquals(GameState.IN_GAME, ctx.getCurrentState());
  }

  @Test
  void testSetAndGetTurnPhase() {
    CommandContext ctx = new CommandContext();
    ctx.setTurnPhase(TurnPhase.AWAIT_DRAW);
    assertEquals(TurnPhase.AWAIT_DRAW, ctx.getTurnPhase());
  }

  @Test
  void testSetAndGetCurrentTile() {
    CommandContext ctx = new CommandContext();
    assertNull(ctx.getCurrentTile());
    ctx.setCurrentTile(null);
    assertNull(ctx.getCurrentTile());
  }

  @Test
  void testSetAndGetCurrentPlayer() {
    CommandContext ctx = new CommandContext();
    assertNull(ctx.getCurrentPlayer());
    ctx.setCurrentPlayer(null);
    assertNull(ctx.getCurrentPlayer());
  }

  @Test
  void testMoveHistory() {
    CommandContext ctx = new CommandContext();
    assertTrue(ctx.getMoveHistory().isEmpty());
    ctx.addToHistory("move 1");
    ctx.addToHistory("move 2");
    assertEquals(2, ctx.getMoveHistory().size());
    assertEquals("move 1", ctx.getMoveHistory().get(0));
  }

  @Test
  void testSetAndGetParsedCommand() {
    CommandContext ctx = new CommandContext();
    ParsedCommand pc = new ParsedCommand("test", List.of(), List.of());
    ctx.setParsedCommand(pc);
    assertEquals(pc, ctx.getParsedCommand());
  }

  @Test
  void testSetAndGetOutput() {
    CommandContext ctx = new CommandContext();
    CommandOutput output =
        new CommandOutput() {
          @Override
          public void println(String msg) {}

          @Override
          public void print(String msg) {}

          @Override
          public void printf(String fmt, Object... args) {}
        };
    ctx.setOutput(output);
    assertEquals(output, ctx.getOutput());
  }

  @Test
  void testGetOutputDefaultNotNull() {
    CommandContext ctx = new CommandContext();
    // getOutput() lazy-creates a ConsoleOutput if none set
    assertNotNull(ctx.getOutput());
  }
}
