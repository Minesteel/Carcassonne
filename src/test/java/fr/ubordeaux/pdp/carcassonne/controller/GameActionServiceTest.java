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

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameActionServiceTest {

  private GameActionService service;
  private CommandContext context;
  private GameEngine engine;

  @BeforeEach
  void setUp() throws IOException {
    service = new GameActionService();
    context = new CommandContext();
    GameConfig config =
        new GameConfig.Builder()
            .seed(42)
            .shuffleAlgorithm("fisher-yates")
            .riverMode(false)
            .build();
    engine = new GameEngine(config);
    engine.newGame(Arrays.asList("Alice", "Bob"));
    context.setEngine(engine);
    context.setConfig(config);
  }

  // ── drawTile ──

  @Test
  void drawTileSetsCurrentTileAndPhase() throws CommandException {
    service.drawTile(context);
    assertNotNull(context.getCurrentTile());
    assertEquals(TurnPhase.AWAIT_PLACE, context.getTurnPhase());
  }

  @Test
  void drawTileThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.drawTile(context));
  }

  // ── placeTile ──

  @Test
  void placeTileSucceeds() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      boolean result = service.placeTile(context, move.idTile(), move.side());
      assertTrue(result);
      assertEquals(TurnPhase.AWAIT_MEEPLE, context.getTurnPhase());
    }
  }

  @Test
  void placeTileThrowsWhenNoTile() {
    context.setCurrentTile(null);
    assertThrows(CommandException.class, () -> service.placeTile(context, 0, 0));
  }

  @Test
  void placeTileThrowsWhenNoEngine() {
    context.setEngine(null);
    context.setCurrentTile(engine.getCurrentTile());
    assertThrows(CommandException.class, () -> service.placeTile(context, 0, 0));
  }

  @Test
  void placeTileThrowsForInvalidSide() throws CommandException {
    service.drawTile(context);
    assertThrows(CommandException.class, () -> service.placeTile(context, 0, 5));
    assertThrows(CommandException.class, () -> service.placeTile(context, 0, -1));
  }

  @Test
  void placeTileThrowsForInvalidNeighborId() throws CommandException {
    service.drawTile(context);
    assertThrows(CommandException.class, () -> service.placeTile(context, 999, 0));
  }

  @Test
  void placeTileWithExplicitRotation() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      boolean result = service.placeTile(context, move.idTile(), move.side(), move.rotation());
      assertTrue(result);
    }
  }

  @Test
  void placeTileWithExplicitRotationThrowsWhenNoTile() {
    context.setCurrentTile(null);
    assertThrows(CommandException.class, () -> service.placeTile(context, 0, 0, 0));
  }

  // ── skipMeeple ──

  @Test
  void skipMeepleClearsCurrentTile() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    List<Move> moves = engine.getBoard().getPossibleMoves(tile);
    if (!moves.isEmpty()) {
      Move move = moves.get(0);
      service.placeTile(context, move.idTile(), move.side());
      service.skipMeeple(context);
      assertNull(context.getCurrentTile());
    }
  }

  @Test
  void skipMeepleThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.skipMeeple(context));
  }

  // ── endTurn ──

  @Test
  void endTurnReturnsFalseWhenGameContinues() {
    boolean result = service.endTurn(context);
    assertFalse(result);
    assertEquals(TurnPhase.AWAIT_DRAW, context.getTurnPhase());
  }

  // ── rotateTile ──

  @Test
  void rotateTileChangesRotation() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    int initialRotation = tile.getRotation();
    service.rotateTile(context, 1);
    assertEquals((initialRotation + 1) % 4, tile.getRotation());
  }

  @Test
  void rotateTileThrowsWhenNoTile() {
    context.setCurrentTile(null);
    assertThrows(CommandException.class, () -> service.rotateTile(context, 1));
  }

  @Test
  void rotateTileMultipleSteps() throws CommandException {
    service.drawTile(context);
    ITile tile = context.getCurrentTile();
    service.rotateTile(context, 3);
    assertEquals(3, tile.getRotation());
  }

  // ── redrawTile ──

  @Test
  void redrawTileThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.redrawTile(context));
  }

  @Test
  void redrawTileThrowsWhenNoTile() {
    assertThrows(CommandException.class, () -> service.redrawTile(context));
  }

  // ── undo / redo ──

  @Test
  void undoThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.undo(context, 1));
  }

  @Test
  void redoThrowsWhenNoEngine() {
    context.setEngine(null);
    assertThrows(CommandException.class, () -> service.redo(context, 1));
  }

  @Test
  void undoWithCountZeroDoesNothing() throws CommandException {
    service.undo(context, 0);
    // Should not throw
  }

  @Test
  void redoWithCountZeroDoesNothing() throws CommandException {
    service.redo(context, 0);
    // Should not throw
  }
}
