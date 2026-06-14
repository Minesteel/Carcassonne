package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.SideType;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import java.util.List;

/** Draw command - draws the next tile from the deck and displays it. */
public class DrawCommand implements Command {

  private final GameActionService actionService;

  public DrawCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    final CommandOutput out = context.getOutput();

    actionService.drawTile(context);

    ITile tile = context.getCurrentTile();
    out.println("It's " + context.getEngine().whoseTurn().getUserName() + "'s turn.");
    printTile(out, tile);

    List<Move> possibleMoves = context.getEngine().getBoard().getPossibleMoves(tile);
    if (possibleMoves.isEmpty()) {
      out.println("No valid placement exists for this tile in any rotation.");
      out.println("Use 'redraw' to discard it and draw the next tile.");
    } else {
      out.println("Use 'hint' to see valid placements,");
      out.println("then 'place <neighborTileId> <side>' to place it" + " (side: 0=N 1=E 2=S 3=W).");
      out.println(
          "The tile will be auto-rotated to fit."
              + " Use 'rotate [N]' if you want a specific orientation.");
    }
  }

  /**
   * Prints a tile using the same box style as the board display.
   *
   * <pre>
   * ┌───────┐
   * │   N   │
   * │W[ id]E│
   * │   S   │
   * └───────┘
   * </pre>
   *
   * @param out the output to write to
   * @param tile the tile to print
   */
  static void printTile(CommandOutput out, ITile tile) {
    String n = sideChar(tile.getSide(0));
    String e = sideChar(tile.getSide(1));
    String s = sideChar(tile.getSide(2));
    String w = sideChar(tile.getSide(3));
    out.println("Tile #" + tile.getId() + " (rotation: " + (tile.getRotation() * 90) + "°):");
    out.println("┌───────┐");
    out.println("│   " + n + "   │");
    out.printf("│%s[%3d]%s│%n", w, tile.getId(), e);
    out.println("│   " + s + "   │");
    out.println("└───────┘");
    if (tile.hasMonastery()) {
      out.println("  (monastery)");
    }
    if (tile.hasBanner()) {
      out.println("  (banner)");
    }
  }

  static String sideChar(SideType type) {
    return switch (type) {
      case CITY -> "C";
      case FIELD -> "F";
      case ROAD -> "R";
      case STREAM -> "S";
    };
  }

  /**
   * Prints a tile with '@' marking the meeple position.
   *
   * <p>Segment mapping ({@code side}, {@code param}):
   *
   * <ul>
   *   <li>NW corner: (0,0) or (3,2)
   *   <li>N center: (0,1)
   *   <li>NE corner: (0,2) or (1,0)
   *   <li>W center: (3,1)
   *   <li>E center: (1,1)
   *   <li>SW corner: (2,2) or (3,0)
   *   <li>S center: (2,1)
   *   <li>SE corner: (2,0) or (1,2)
   * </ul>
   *
   * @param out the output to write to
   * @param tile the tile to print
   * @param side the side of the meeple
   * @param param the param of the meeple
   */
  static void printTileWithMeeple(CommandOutput out, ITile tile, int side, int param) {
    String n = sideChar(tile.getSide(0));
    String e = sideChar(tile.getSide(1));
    String s = sideChar(tile.getSide(2));
    String w = sideChar(tile.getSide(3));
    String nw = (side == 0 && param == 0) || (side == 3 && param == 2) ? "@" : " ";
    String ne = (side == 0 && param == 2) || (side == 1 && param == 0) ? "@" : " ";
    String sw = (side == 2 && param == 2) || (side == 3 && param == 0) ? "@" : " ";
    String se = (side == 2 && param == 0) || (side == 1 && param == 2) ? "@" : " ";
    String nc = (side == 0 && param == 1) ? n + "@ " : " " + n + " ";
    String sc = (side == 2 && param == 1) ? s + "@ " : " " + s + " ";
    String wc = (side == 3 && param == 1) ? w + "@" : w + " ";
    String ec = (side == 1 && param == 1) ? "@" + e : " " + e;
    out.println("┌─────────┐");
    out.printf("│%s  %s  %s│%n", nw, nc, ne);
    out.printf("│%s[%3d]%s│%n", wc, tile.getId(), ec);
    out.printf("│%s  %s  %s│%n", sw, sc, se);
    out.println("└─────────┘");
    out.println("  (@=meeple  C=City F=Field R=Road S=Stream)");
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Draw the next tile from the deck for your turn.

        Displays the tile you drew with its sides (C=City F=Field R=Road S=Stream).
        Use 'rotate' to rotate it, then 'place' to put it on the board.

        Usage:
          >> draw\
        """;
  }

  @Override
  public String getName() {
    return "draw";
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_DRAW;
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }
}
