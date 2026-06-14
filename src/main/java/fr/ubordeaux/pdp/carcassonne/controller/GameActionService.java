package fr.ubordeaux.pdp.carcassonne.controller;

import fr.ubordeaux.pdp.carcassonne.controller.command.CommandContext;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TileSegmentHelper;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;

/**
 * Stateless service extracting pure game logic (engine calls and context state transitions) from
 * individual commands. Both CLI commands and the GUI {@link GameTurnManager} delegate to this
 * service, ensuring a single implementation of the turn state machine.
 *
 * <p>This class performs no CLI/GUI output; all state is read from and written to the supplied
 * {@link CommandContext}.
 */
public class GameActionService {

  /**
   * Draws the next tile from the deck and updates the context.
   *
   * @param context the command context
   * @throws CommandException if no game is in progress, no tiles remain, or the draw fails
   */
  public void drawTile(CommandContext context) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }
    if (engine.isEndGame()) {
      throw new CommandException("No tiles remaining. The game is over.");
    }

    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    if (tile == null) {
      context.setCurrentTile(null);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);
      throw new CommandException("No tiles remaining. The game is over.");
    }
    context.setCurrentTile(tile);
    context.setCurrentPlayer(engine.whoseTurn());
    context.setTurnPhase(TurnPhase.AWAIT_PLACE);
  }

  /**
   * Attempts to place the current tile on the board. Tries the tile's current rotation first; if
   * invalid, auto-rotates through all 4 orientations.
   *
   * @param context the command context (must have a current tile)
   * @param neighborId the ID of the neighboring tile to place against
   * @param side the side of the neighbor (0=N, 1=E, 2=S, 3=W)
   * @return {@code true} if placement succeeded, {@code false} if no rotation fits
   * @throws CommandException if no tile is in hand or the neighbor doesn't exist
   */
  public boolean placeTile(CommandContext context, int neighborId, int side)
      throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No tile in hand.");
    }

    if (side < 0 || side > 3) {
      throw new CommandException("Side must be 0 (N), 1 (E), 2 (S), or 3 (W).");
    }

    if (engine.getBoard().getTilePositionsById().get(neighborId) == null) {
      throw new CommandException("No tile with id " + neighborId + " on the board.");
    }

    Move move = new Move(neighborId, side, tile.getRotation());

    if (!engine.getBoard().isValidTile(tile, move)) {
      Move validMove = null;
      for (int r = 0; r < 4; r++) {
        Move candidate = new Move(neighborId, side, r);
        if (engine.getBoard().isValidTile(tile, candidate)) {
          validMove = candidate;
          break;
        }
      }
      if (validMove == null) {
        return false;
      }
      move = validMove;
    }

    tile.setRotation(move.rotation());
    engine.placeTile(move, tile);
    context.addToHistory(
        engine.whoseTurn().getUserName()
            + " placed tile #"
            + tile.getId()
            + " next to tile #"
            + neighborId
            + " on side "
            + side
            + " (rotation "
            + move.rotation()
            + ")");
    context.setTurnPhase(TurnPhase.AWAIT_MEEPLE);
    return true;
  }

  /**
   * Places the current tile with an explicit rotation value, then delegates to the auto-rotation
   * logic.
   *
   * @param context the command context
   * @param neighborId the ID of the neighboring tile
   * @param side the side of the neighbor
   * @param rotation the explicit rotation (0-3)
   * @return {@code true} if placement succeeded
   * @throws CommandException if placement fails for structural reasons
   */
  public boolean placeTile(CommandContext context, int neighborId, int side, int rotation)
      throws CommandException {
    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No tile in hand.");
    }
    tile.setRotation(rotation % 4);
    return placeTile(context, neighborId, side);
  }

  /**
   * Places a meeple on the specified segment of the current tile.
   *
   * @param context the command context
   * @param side the side (0-4, where 4 = monastery)
   * @param param the sub-position (0-2)
   * @throws CommandException if no tile, no meeples, or segment is occupied
   */
  public void placeMeeple(CommandContext context, int side, int param) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No recently placed tile found.");
    }

    IPlayer player = engine.whoseTurn();
    TileSegment segment = TileSegmentHelper.canonicalCorner(tile, tile.getId(), side, param);

    if (!player.hasMeeples()) {
      throw new CommandException("No meeples left.");
    }
    if (!engine.getBoard().isValidMeeple(segment, player)) {
      throw new CommandException("This zone is already occupied by a meeple.");
    }

    engine.placeMeeple(segment);
    context.setCurrentTile(null);
  }

  /**
   * Skips meeple placement for the current turn.
   *
   * @param context the command context
   * @throws CommandException if no game is in progress
   */
  public void skipMeeple(CommandContext context) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }
    engine.skipMeeple();
    context.setCurrentTile(null);
  }

  /**
   * Ends the current turn. If the game is over, transitions to {@link GameState#GAME_OVER}.
   * Otherwise transitions to {@link TurnPhase#AWAIT_DRAW} for the next player.
   *
   * @param context the command context
   * @return {@code true} if the game is over, {@code false} if the game continues
   */
  public boolean endTurn(CommandContext context) {
    IGameEngine engine = context.getEngine();
    if (engine.isEndGame()) {
      context.setCurrentState(GameState.GAME_OVER);
      context.setTurnPhase(null);
      return true;
    }
    context.setTurnPhase(TurnPhase.AWAIT_DRAW);
    return false;
  }

  /**
   * Rotates the tile currently in hand.
   *
   * @param context the command context
   * @param steps number of quarter-turns clockwise (1-3)
   * @throws CommandException if no tile is in hand
   */
  public void rotateTile(CommandContext context, int steps) throws CommandException {
    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No tile in hand.");
    }
    int newRotation = (tile.getRotation() + steps) % 4;
    tile.setRotation(newRotation);
  }

  /**
   * Discards the current unplaceable tile and draws the next one.
   *
   * @param context the command context
   * @throws CommandException if the tile has valid placements, no game is in progress, or no tiles
   *     remain
   */
  public void redrawTile(CommandContext context) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No tile in hand.");
    }

    List<Move> possibleMoves = engine.getBoard().getPossibleMoves(tile);
    if (!possibleMoves.isEmpty()) {
      throw new CommandException(
          "The current tile has "
              + possibleMoves.size()
              + " valid placement(s); redraw is not allowed.");
    }

    if (engine.isEndGame()) {
      context.setCurrentTile(null);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);
      throw new CommandException("No tiles remaining in the deck.");
    }

    engine.drawTile();
    ITile nextTile = engine.getCurrentTile();
    if (nextTile == null) {
      context.setCurrentTile(null);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);
      throw new CommandException("No tiles remaining in the deck.");
    }
    context.setCurrentTile(nextTile);
    context.setCurrentPlayer(engine.whoseTurn());
    context.setTurnPhase(TurnPhase.AWAIT_PLACE);
  }

  /**
   * Undoes the last N moves.
   *
   * @param context the command context
   * @param count number of moves to undo
   * @throws CommandException if no game is in progress
   */
  public void undo(CommandContext context, int count) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }
    for (int i = 0; i < count; i++) {
      engine.undo();
    }
  }

  /**
   * Redoes the last N undone moves.
   *
   * @param context the command context
   * @param count number of moves to redo
   * @throws CommandException if no game is in progress
   */
  public void redo(CommandContext context, int count) throws CommandException {
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }
    for (int i = 0; i < count; i++) {
      engine.redo();
    }
  }
}
