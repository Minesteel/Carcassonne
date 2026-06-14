package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.Map;

/** Board command - displays the current state of the board as an ASCII grid. */
@SuppressWarnings({
    "checkstyle:AbbreviationAsWordInName",
    "checkstyle:LocalVariableName",
    "checkstyle:MethodName",
    "checkstyle:VariableDeclarationUsageDistance"
})
public class BoardCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    Map<Position, ITile> tiles = engine.getBoard().getTilesByPosition();
    Map<TileSegment, IPlayer> meeples = engine.getBoard().getMeeples();
    if (tiles.isEmpty()) {
      out.println("The board is empty.");
      return;
    }

    // Compute bounding box
    int minX = Integer.MAX_VALUE;
    int maxX = Integer.MIN_VALUE;
    int minY = Integer.MAX_VALUE;
    int maxY = Integer.MIN_VALUE;
    for (Position p : tiles.keySet()) {
      if (p.x() < minX) {
        minX = p.x();
      }
      if (p.x() > maxX) {
        maxX = p.x();
      }
      if (p.y() < minY) {
        minY = p.y();
      }
      if (p.y() > maxY) {
        maxY = p.y();
      }
    }

    // Each cell = 9-char inner + 2 border + 1 trailing space = 12 chars wide.
    // ┌─────────┐ ← top border (┌ + 9×─ + ┐ + space = 12 chars)
    // │nw nc ne│ ← nw(1)+2sp+nc(3)+2sp+ne(1) = 9 inner (nc = "X " or "X@")
    // │wc[ id]ec│ ← wc(2)+5+ec(2) = 9 inner (wc = "X " or "X@")
    // │sw sc se│ ← same as north row
    // └─────────┘ ← bottom border
    final String BLANK = "            "; // 12 spaces
    final String PREFIX = "      "; // 6-char prefix — matches " %3d " label width
    final String TOP = "┌─────────┐ "; // 12 chars
    final String BOT = "└─────────┘ "; // 12 chars

    // Column header
    out.print(PREFIX);
    for (int x = minX; x <= maxX; x++) {
      out.printf("%5d       ", x); // 5+7 = 12 chars
    }
    out.println("");

    // Grid: y decreasing so north is up
    for (int y = maxY; y >= minY; y--) {

      // Line 1 — top borders
      out.print(PREFIX);
      for (int x = minX; x <= maxX; x++) {
        out.print(tiles.get(new Position(x, y)) != null ? TOP : BLANK);
      }
      out.println("");

      // Line 2 — north row with corner meeple indicators
      out.print(PREFIX);
      for (int x = minX; x <= maxX; x++) {
        ITile tile = tiles.get(new Position(x, y));
        if (tile != null) {
          int tid = tile.getId();
          String nc_raw = DrawCommand.sideChar(tile.getSide(0));
          String nw = mAt(meeples, tid, 0, 0, 3, 2) ? "@" : " ";
          String nc = mAt(meeples, tid, 0, 1) ? nc_raw + "@ " : " " + nc_raw + " ";
          String ne = mAt(meeples, tid, 0, 2, 1, 0) ? "@" : " ";
          out.printf("│%s  %s  %s│ ", nw, nc, ne);
        } else {
          out.print(BLANK);
        }
      }
      out.println("");

      // Line 3 — │W[id]E│ ← row label on this line
      out.printf(" %3d  ", y); // 6-char row label
      for (int x = minX; x <= maxX; x++) {
        ITile tile = tiles.get(new Position(x, y));
        if (tile != null) {
          int tid = tile.getId();
          String wc_raw = DrawCommand.sideChar(tile.getSide(3));
          String ec_raw = DrawCommand.sideChar(tile.getSide(1));
          String wc = mAt(meeples, tid, 3, 1) ? wc_raw + "@" : wc_raw + " ";
          String ec = mAt(meeples, tid, 1, 1) ? "@" + ec_raw : " " + ec_raw;
          out.printf("│%s[%3d]%s│ ", wc, tid, ec);
        } else {
          out.print(BLANK);
        }
      }
      out.println("");

      // Line 4 — south row with corner meeple indicators
      out.print(PREFIX);
      for (int x = minX; x <= maxX; x++) {
        ITile tile = tiles.get(new Position(x, y));
        if (tile != null) {
          int tid = tile.getId();
          String sc_raw = DrawCommand.sideChar(tile.getSide(2));
          String sw = mAt(meeples, tid, 2, 2, 3, 0) ? "@" : " ";
          String sc = mAt(meeples, tid, 2, 1) ? sc_raw + "@ " : " " + sc_raw + " ";
          String se = mAt(meeples, tid, 2, 0, 1, 2) ? "@" : " ";
          out.printf("│%s  %s  %s│ ", sw, sc, se);
        } else {
          out.print(BLANK);
        }
      }
      out.println("");

      // Line 5 — bottom borders
      out.print(PREFIX);
      for (int x = minX; x <= maxX; x++) {
        out.print(tiles.get(new Position(x, y)) != null ? BOT : BLANK);
      }
      out.println("");
      // no blank line — rows are directly adjacent so it stays uniform and compact
    }

    out.println("Tiles: " + tiles.size() + "  |  C=City  F=Field  R=Road  S=Stream  @=Meeple");
  }

  /** Returns true if any of the (side, param) pairs has a meeple on the given tile. */
  private static boolean mAt(Map<TileSegment, IPlayer> meeples, int tileId, int... sp) {
    for (int i = 0; i < sp.length; i += 2) {
      if (meeples.containsKey(new TileSegment(tileId, sp[i], sp[i + 1]))) {
        return true;
      }
    }
    return false;
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Display the current state of the board.

        Shows all placed tiles with their sides (C=City F=Field R=Road S=Stream).
        Each tile shows: north side on top, south on bottom, west on left, east on right.
        The tile ID is shown in the centre of each cell.

        Usage:
          >> board\
        """;
  }

  @Override
  public String getName() {
    return "board";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME || state == GameState.GAME_OVER;
  }
}
