package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.ai.Hint;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/** Hint command - provides a move suggestion. */
public class HintCommand implements Command {

  private static final String[] SIDE_NAMES = {"North", "East", "South", "West", "monastery"};
  private static final String[] PARAM_NAMES = {"left corner", "centre", "right corner"};

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    IGameEngine engine = context.getEngine();
    ITile currentTile = context.getCurrentTile();
    if (currentTile == null) {
      out.println("No tile in hand.");
      return;
    }

    IPlayer player = engine.whoseTurn();
    out.println("Computing best move...");
    Hint hint = new Hint();
    Move bestMove = hint.suggestMove(engine, currentTile, player);

    if (bestMove == null) {
      out.println("No valid placement found for the current tile.");
      return;
    }

    Position nb = engine.getBoard().getTilePositionsById().get(bestMove.idTile());
    Position target = nb.getNeighbor(bestMove.side());

    out.println(
        "Best move: position ("
            + target.x()
            + ", "
            + target.y()
            + "), rotation "
            + bestMove.rotation());

    TileSegment meepleSegment = hint.suggestMeepleSegment();
    if (meepleSegment != null) {
      out.println("Suggested meeple: " + segmentLabel(meepleSegment));
    } else {
      out.println("Suggested meeple: skip");
    }
  }

  private static String segmentLabel(TileSegment seg) {
    String sideStr = seg.side() < SIDE_NAMES.length ? SIDE_NAMES[seg.side()] : "side " + seg.side();
    if (seg.side() == 4) {
      return sideStr;
    }
    String paramStr =
        seg.param() < PARAM_NAMES.length ? PARAM_NAMES[seg.param()] : "param " + seg.param();
    return sideStr + " (" + paramStr + ")";
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("hint\n\n")
        .append("Get a move suggestion from the AI.\n\n")
        .append("This command analyzes the current board state and suggests\n")
        .append("a good move for the current player.\n\n")
        .append("Can only be used during an active game.\n\n")
        .append("Usage:\n")
        .append("  >> hint")
        .toString();
  }

  @Override
  public String getName() {
    return "hint";
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_PLACE;
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Hint only valid during active game
    return state == GameState.IN_GAME;
  }
}
