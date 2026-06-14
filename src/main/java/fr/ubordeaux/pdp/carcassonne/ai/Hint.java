package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;

/** Provides move hints for human players using the MiniMax AI algorithm. */
public class Hint {

  private static final int HINT_DEPTH = 2;

  private final MiniMax miniMax;

  public Hint() {
    this.miniMax = new MiniMax();
  }

  /**
   * Computes a suggested tile placement and optional meeple placement.
   *
   * @param engine current game engine
   * @param tile tile to place
   * @param player player asking for the hint
   * @return suggested move, or {@code null} if no move is possible
   */
  public Move suggestMove(IGameEngine engine, ITile tile, IPlayer player) {
    if (engine == null || tile == null || player == null) {
      return null;
    }

    IPlayer opponent = findOpponent(engine, player);
    List<ITile> remainingTiles = engine.getRemainingTiles();
    Move move = miniMax.findBestMove(engine, tile, remainingTiles, player, opponent, HINT_DEPTH);

    return move;
  }

  /**
   * Returns the meeple segment selected by the latest search.
   *
   * @return suggested meeple segment, or {@code null} if none
   */
  public TileSegment suggestMeepleSegment() {
    return miniMax.getBestMeepleSegment();
  }

  private IPlayer findOpponent(IGameEngine engine, IPlayer player) {
    for (int i = 0; i < engine.getPlayerCount(); i++) {
      IPlayer candidate = engine.getPlayer(i);
      if (!player.equals(candidate)) {
        return candidate;
      }
    }
    return player;
  }
}
