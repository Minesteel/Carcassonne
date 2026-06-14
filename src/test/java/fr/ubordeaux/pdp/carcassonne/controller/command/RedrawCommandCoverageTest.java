package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class RedrawCommandCoverageTest {

  static class Cap implements CommandOutput {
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

  private CommandContext makeContext(GameEngine engine, ITile tile) {
    Cap out = new Cap();
    CommandContext ctx = new CommandContext();
    ctx.setEngine(engine);
    ctx.setOutput(out);
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);
    ctx.setCurrentTile(tile);
    ctx.setCurrentPlayer(engine.whoseTurn());
    ctx.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));
    return ctx;
  }

  @Test
  void testRedrawNoEngine() {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    CommandContext ctx = new CommandContext();
    ctx.setOutput(new Cap());
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testRedrawNoTile() throws IOException {
    final RedrawCommand cmd = new RedrawCommand(new GameActionService());
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("A", "B"));
    CommandContext ctx = new CommandContext();
    ctx.setEngine(engine);
    ctx.setOutput(new Cap());
    ctx.setCurrentState(GameState.IN_GAME);
    ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);
    ctx.setCurrentTile(null);
    ctx.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));
    assertThrows(CommandException.class, () -> cmd.execute(ctx));
  }

  @Test
  void testRedrawTileHasValidMoves() throws IOException {
    RedrawCommand cmd = new RedrawCommand(new GameActionService());
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("A", "B"));
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      CommandContext ctx = makeContext(engine, tile);
      CommandException ex = assertThrows(CommandException.class, () -> cmd.execute(ctx));
      assertTrue(ex.getMessage().contains("valid placement"));
    }
  }

  @Test
  void testRedrawExhaustDeckAllPaths() throws Exception {
    RedrawCommand cmd = new RedrawCommand(new GameActionService());
    // Try seeds to find an unplaceable tile
    for (int seed = 0; seed < 300; seed++) {
      GameConfig config = new GameConfig.Builder().seed(seed).build();
      GameEngine engine = new GameEngine(config);
      engine.newGame(List.of("A", "B"));

      for (int turn = 0; turn < 80; turn++) {
        if (engine.isEndGame()) {
          break;
        }
        engine.drawTile();
        ITile tile = engine.getCurrentTile();
        if (tile == null) {
          break;
        }
        List<Move> moves = engine.getBoard().getPossibleMoves(tile);
        if (moves.isEmpty()) {
          Cap out = new Cap();
          CommandContext ctx = makeContext(engine, tile);
          ctx.setOutput(out);
          cmd.execute(ctx);
          String output = out.sb.toString();
          assertTrue(output.contains("cannot be placed"));

          if (output.contains("game is over") || output.contains("No tiles remaining")) {
            assertNull(ctx.getCurrentTile());
            assertEquals(TurnPhase.AWAIT_DRAW, ctx.getTurnPhase());
            return;
          }
          if (ctx.getCurrentTile() != null) {
            // Next tile drawn successfully
            assertEquals(TurnPhase.AWAIT_PLACE, ctx.getTurnPhase());
            return;
          }
          return;
        }
        // Place tile
        Move m = moves.get(0);
        tile.setRotation(m.rotation());
        engine.placeTile(m, tile);
        engine.skipMeeple();
      }
    }
  }

  @Test
  void testRedrawEndGamePath() throws Exception {
    RedrawCommand cmd = new RedrawCommand(new GameActionService());
    GameConfig config = new GameConfig.Builder().seed(42).build();
    GameEngine engine = new GameEngine(config);
    engine.newGame(List.of("A", "B"));

    // Exhaust all tiles
    while (!engine.isEndGame()) {
      engine.drawTile();
      ITile tile = engine.getCurrentTile();
      if (tile == null) {
        break;
      }
      List<Move> moves = engine.getBoard().getPossibleMoves(tile);
      if (moves.isEmpty()) {
        engine.skipMeeple();
        continue;
      }
      Move m = moves.get(0);
      tile.setRotation(m.rotation());
      engine.placeTile(m, tile);
      engine.skipMeeple();
    }

    if (engine.isEndGame()) {
      // Get a tile reference that has no moves and isEndGame is true
      // Reset to earlier state to get an actual tile
      GameConfig config2 = new GameConfig.Builder().seed(42).build();
      GameEngine engine2 = new GameEngine(config2);
      engine2.newGame(List.of("A", "B"));
      engine2.drawTile();
      ITile fakeTile = engine2.getCurrentTile();
      if (fakeTile != null) {
        // Build context with original exhausted engine but a tile that has no placement
        // Actually just test with the real engine which says isEndGame=true
        // We need any tile object—use the one from engine2 and check against engine1's board
        Cap out = new Cap();
        CommandContext ctx = new CommandContext();
        ctx.setEngine(engine);
        ctx.setOutput(out);
        ctx.setCurrentState(GameState.IN_GAME);
        ctx.setTurnPhase(TurnPhase.AWAIT_PLACE);
        ctx.setCurrentTile(fakeTile);
        ctx.setCurrentPlayer(engine.whoseTurn());
        ctx.setParsedCommand(new ParsedCommand("redraw", List.of(), List.of()));

        List<Move> movesForFake = engine.getBoard().getPossibleMoves(fakeTile);
        if (movesForFake.isEmpty()) {
          cmd.execute(ctx);
          String text = out.sb.toString();
          assertTrue(
              text.contains("cannot be placed")
                  || text.contains("game is over")
                  || text.contains("No tiles"));
        }
      }
    }
  }
}
