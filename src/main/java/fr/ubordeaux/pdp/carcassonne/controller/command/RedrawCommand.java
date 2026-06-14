package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;

/**
 * Redraw command - discards the current tile and draws the next one when no valid placement exists.
 *
 * <p>Only allowed when {@code getPossibleMoves()} returns an empty list for the tile in hand,
 * meaning no placement exists in any rotation.
 */
public class RedrawCommand implements Command {

  private final GameActionService actionService;

  public RedrawCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    final CommandOutput out = context.getOutput();

    ITile oldTile = context.getCurrentTile();
    if (oldTile == null) {
      throw new CommandException("No tile in hand. Use 'draw' first.");
    }

    out.println("Tile #" + oldTile.getId() + " cannot be placed anywhere — discarding it.");

    try {
      actionService.redrawTile(context);
    } catch (CommandException e) {
      if (e.getMessage() != null && e.getMessage().contains("valid placement")) {
        throw e;
      }
      out.println("No tiles remaining in the deck. The game is over.");
      return;
    }

    ITile nextTile = context.getCurrentTile();
    DrawCommand.printTile(out, nextTile);
    List<Move> nextMoves = context.getEngine().getBoard().getPossibleMoves(nextTile);
    if (nextMoves.isEmpty()) {
      out.println("This tile also has no valid placements. Use 'redraw' again to discard it.");
    } else {
      out.println(nextMoves.size() + " valid placement(s) available.");
      out.println("Use 'rotate [N]' to rotate, 'hint' to see valid placements,");
      out.println("then 'place <neighborTileId> <side>' to place it.");
    }
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Discard the current tile and draw the next one when no valid placement exists.

        This command is only allowed when the tile in hand cannot be placed anywhere on
        the board in any rotation. If valid placements exist, use 'hint' or 'place' instead.

        Usage:
          >> redraw\
        """;
  }

  @Override
  public String getName() {
    return "redraw";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_PLACE;
  }
}
