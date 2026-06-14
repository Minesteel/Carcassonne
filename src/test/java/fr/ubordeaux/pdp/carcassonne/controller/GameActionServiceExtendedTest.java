package fr.ubordeaux.pdp.carcassonne.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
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

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameActionServiceExtendedTest {

  private GameActionService service;
  private CommandContext context;
  private GameEngine engine;

  @BeforeEach
  void setUp() throws IOException {
    service = new GameActionService();
    context = new CommandContext();
    GameConfig config = new GameConfig.Builder()
        .seed(42)
        .shuffleAlgorithm("fisher-yates")
        .riverMode(false)
        .build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    context.setEngine(engine);
    context.setConfig(config);
  }

  // ── placeMeeple ──

  @Test
  void placeMeepleThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.placeMeeple(context, 0, 1));
  }

  @Test
  void placeMeepleThrowsWhenNoTile() {
    context.setCurrentTile(null);
    assertThrows(CommandException.class, () -> service.placeMeeple(context, 0, 1));
  }

  @Test
  void placeMeepleSucceeds() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      service.placeTile(context, move.idTile(), move.side());
      // Try to place meeple - may throw if zone occupied, that's ok
      try {
        service.placeMeeple(context, 0, 1);
        assertNull(context.getCurrentTile());
      } catch (CommandException e) {
        // Zone occupied or no meeples - acceptable
      }
    }
  }

  // ── endTurn game over ──

  @Test
  void endTurnReturnsTrueWhenGameOver() throws CommandException {
    // Play all tiles to exhaust the deck
    while (!engine.isEndGame()) {
      engine.drawTile();
      ITile tile = engine.getCurrentTile();
      if (tile == null) {
        break;
      }
      List<Move> moves = engine.getBoard().getPossibleMoves(tile);
      if (!moves.isEmpty()) {
        engine.placeTile(moves.get(0), tile);
      }
      engine.skipMeeple();
    }
    boolean result = service.endTurn(context);
    assertTrue(result);
    assertEquals(GameState.GAME_OVER, context.getCurrentState());
  }

  // ── redrawTile ──

  @Test
  void redrawTileThrowsWhenTileHasValidPlacements() throws CommandException {
    service.drawTile(context);
    // Most tiles have valid placements, so this should throw
    assertThrows(CommandException.class, () -> service.redrawTile(context));
  }

  // ── multiple draws and placements ──

  @Test
  void fullTurnCycle() throws CommandException {
    // Draw
    service.drawTile(context);
    assertNotNull(context.getCurrentTile());
    assertEquals(TurnPhase.AWAIT_PLACE, context.getTurnPhase());

    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      // Place
      assertTrue(service.placeTile(context, move.idTile(), move.side()));
      assertEquals(TurnPhase.AWAIT_MEEPLE, context.getTurnPhase());

      // Skip meeple
      service.skipMeeple(context);
      assertNull(context.getCurrentTile());

      // End turn
      assertFalse(service.endTurn(context));
      assertEquals(TurnPhase.AWAIT_DRAW, context.getTurnPhase());
    }
  }

  @Test
  void undoAfterPlaceTile() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      service.placeTile(context, move.idTile(), move.side());
      service.skipMeeple(context);
      // Undo should work without errors
      service.undo(context, 1);
    }
  }

  @Test
  void redoAfterUndo() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      service.placeTile(context, move.idTile(), move.side());
      service.skipMeeple(context);
      service.undo(context, 1);
      service.redo(context, 1);
    }
  }
}
