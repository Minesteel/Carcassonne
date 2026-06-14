package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;

/**
 * Place command - places the current tile on the board adjacent to an existing tile.
 *
 * <p>Usage: place &lt;neighborTileId&gt; &lt;side&gt;
 *
 * <p>Sides: 0=North 1=East 2=South 3=West
 */
public class PlaceCommand implements Command {

  private final GameActionService actionService;

  public PlaceCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    final CommandOutput out = context.getOutput();
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No tile in hand. Use 'draw' first.");
    }

    ParsedCommand parsed = context.getParsedCommand();
    if (parsed.getArgumentCount() < 2) {
      throw new CommandException("Usage: place <neighborTileId> <side>  (side: 0=N 1=E 2=S 3=W)");
    }

    int neighborId;
    int side;
    try {
      neighborId = Integer.parseInt(parsed.getArguments().get(0));
      side = Integer.parseInt(parsed.getArguments().get(1));
    } catch (NumberFormatException e) {
      throw new CommandException("Arguments must be integers: place <neighborTileId> <side>");
    }

    // Optional 3rd argument: explicit rotation (used by network mode)
    if (parsed.getArgumentCount() >= 3) {
      try {
        int explicitRotation = Integer.parseInt(parsed.getArguments().get(2));
        tile.setRotation(explicitRotation % 4);
      } catch (NumberFormatException e) {
        // Ignore: use current tile rotation
      }
    }

    boolean placed = actionService.placeTile(context, neighborId, side);

    if (!placed) {
      List<Move> hints = engine.getBoard().getPossibleMoves(tile);
      out.println(
          "Invalid placement: no rotation of this tile fits side "
              + side
              + " of tile "
              + neighborId
              + ".");
      if (hints.isEmpty()) {
        out.println("No valid placement exists for the current tile in any rotation.");
        out.println("Use 'redraw' to discard it and draw the next tile.");
      } else {
        out.println(hints.size() + " valid placement(s) available:");
        for (Move hint : hints) {
          out.println(
              "  place "
                  + hint.idTile()
                  + " "
                  + hint.side()
                  + "  (rotation "
                  + hint.rotation()
                  + ")");
        }
      }
      return;
    }

    Move move = new Move(neighborId, side, tile.getRotation());
    out.println(
        "Tile #"
            + tile.getId()
            + " placed successfully (rotation "
            + (move.rotation() * 90)
            + "°).");
    out.println("Place a meeple with 'meeple <side> <param>' (side 0-3, param 0-2),");
    out.println("or skip with 'meeple pass' to end your turn.");
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Place the tile currently in hand adjacent to an existing tile on the board.

        Arguments:
          <neighborTileId>  - ID of an already-placed tile (visible via 'board' or 'hint')
          <side>            - Side of that tile to place against: 0=North 1=East 2=South 3=West

        The tile will be automatically rotated to the first valid orientation for the
        chosen position. If no rotation fits, an error is shown with valid alternatives.

        Usage:
          >> place 0 1    (place next to tile 0 on its East side)
          >> place 3 0    (place next to tile 3 on its North side)\
        """;
  }

  @Override
  public String getName() {
    return "place";
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_PLACE;
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }
}
