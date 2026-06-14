package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/**
 * Meeple command - places a meeple on the just-placed tile or skips meeple placement.
 *
 * <p>Usage:
 *
 * <pre>
 *   meeple pass              – skip meeple placement and end turn
 *   meeple &lt;side&gt; &lt;param&gt;   – place on segment (side 0-3, param 0-2)
 * </pre>
 *
 * <p>A tile segment is identified by its side (0=N,1=E,2=S,3=W) and its sub-position
 * (0=left-corner, 1=centre, 2=right-corner) within that side.
 */
public class MeepleCommand implements Command {

  private final GameActionService actionService;

  public MeepleCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    if (context.getEngine() == null) {
      throw new CommandException("No game in progress.");
    }

    ParsedCommand parsed = context.getParsedCommand();
    if (parsed.getArgumentCount() == 0) {
      throw new CommandException(
          "Usage: meeple pass   OR   meeple <side> <param>  (side 0-3, param 0-2)");
    }

    String first = parsed.getArguments().get(0).toLowerCase();

    if ("pass".equals(first) || "skip".equals(first)) {
      actionService.skipMeeple(context);
      out.println("Meeple placement skipped.");
      endTurnAndPrompt(context, out);
      return;
    }

    // Expecting: meeple <side> <param>
    if (parsed.getArgumentCount() < 2) {
      throw new CommandException(
          "Usage: meeple <side> <param>  (side 0-3, param 0-2)  OR  meeple pass");
    }

    int side;
    int param;
    try {
      side = Integer.parseInt(first);
      param = Integer.parseInt(parsed.getArguments().get(1));
    } catch (NumberFormatException e) {
      throw new CommandException("side and param must be integers, or use 'meeple pass'.");
    }

    if (side < 0 || side > 4) {
      throw new CommandException("side must be 0 (N), 1 (E), 2 (S), 3 (W), or 4 (monastery).");
    }
    if (param < 0 || param > 2) {
      throw new CommandException("param must be 0, 1, or 2.");
    }

    ITile tile = context.getCurrentTile();
    if (tile == null) {
      throw new CommandException("No recently placed tile found. Place a tile first.");
    }

    actionService.placeMeeple(context, side, param);

    out.println(
        "Meeple placed on tile #" + tile.getId() + ": " + segmentDescription(side, param) + ".");
    DrawCommand.printTileWithMeeple(out, tile, side, param);
    endTurnAndPrompt(context, out);
  }

  /**
   * Called after every turn end (meeple placed or skipped). Transitions to GAME_OVER if no tiles
   * remain, otherwise sets AWAIT_DRAW for the next player.
   */
  private void endTurnAndPrompt(CommandContext context, CommandOutput out) {
    boolean gameOver = actionService.endTurn(context);
    if (gameOver) {
      out.println("No more tiles. The game is over!");
      out.println("Type 'show score' to see the final scores.");
    } else {
      AITurnRunner.runIfAI(context, out);
      if (context.getCurrentState() != GameState.GAME_OVER) {
        out.println(
            "It's "
                + context.getEngine().whoseTurn().getUserName()
                + "'s turn. Type 'draw' to draw a tile.");
      }
    }
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_MEEPLE;
  }

  private static String segmentDescription(int side, int param) {
    String[] sideNames = { "North", "East", "South", "West", "Monastery" };
    String[] paramNames = { "left corner", "center", "right corner" };
    return sideNames[side] + (side < 4 ? " " + paramNames[param] : "");
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """
        meeple <side> <param>

        After placing a tile, optionally place a meeple on it or skip.

        Arguments (when placing):
          <side>   - Side of the tile: 0=North 1=East 2=South 3=West
          <param>  - Sub-position within the side: 0=left-corner 1=centre 2=right-corner

        Examples:
          >> meeple pass       (skip meeple placement, end turn)
          >> meeple 0 1        (place on north-centre of the just-placed tile)
          >> meeple 2 0        (place on south-left-corner)\
        """;
  }

  @Override
  public String getName() {
    return "meeple";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }
}
