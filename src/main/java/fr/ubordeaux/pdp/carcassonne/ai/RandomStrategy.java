package fr.ubordeaux.pdp.carcassonne.ai;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import java.util.List;
import java.util.Random;

/**
 * Random AI strategy.
 *
 * <p>Picks a random valid move and optionally places a random meeple.
 */
public class RandomStrategy implements AIStrategy {

  private final Random random;
  private TileSegment bestMeepleSegment = null;
  private Move bestMoveSoFar = null;

  /**
   * Creates a random strategy with a fixed seed for reproducibility.
   *
   * @param seed the random seed
   */
  public RandomStrategy(long seed) {
    this.random = new Random(seed);
  }

  /** Creates a random strategy with a non-deterministic seed. */
  public RandomStrategy() {
    this.random = new Random();
  }

  @Override
  public Move findBestMove(
      IGameEngine engine,
      List<ITile> remainingTiles,
      ITile tile,
      IPlayer player,
      IPlayer opponent) {
    IBoard board = engine.getBoard();
    List<Move> possibleMoves = board.getPossibleMoves(tile);

    if (possibleMoves.isEmpty()) {
      bestMeepleSegment = null;
      bestMoveSoFar = null;
      return null;
    }

    Move move = possibleMoves.get(random.nextInt(possibleMoves.size()));
    bestMoveSoFar = move;

    // Temporarily place on the board (raw, no engine scoring/events/undo)
    // to check which meeple segments are valid, then remove.
    tile.setRotation(move.rotation());
    board.placeTile(tile, move);
    List<TileSegment> validSegments =
        MeeplePlacementHelper.getValidMeepleSegments(tile, board, player, false);
    board.removeTile(move);

    if (!validSegments.isEmpty() && random.nextBoolean()) {
      bestMeepleSegment = validSegments.get(random.nextInt(validSegments.size()));
    } else {
      bestMeepleSegment = null;
    }

    return move;
  }

  @Override
  public TileSegment getBestMeepleSegment() {
    return bestMeepleSegment;
  }

  @Override
  public Move getBestMoveSoFar() {
    return bestMoveSoFar;
  }

  @Override
  public String getName() {
    return "Random";
  }
}
