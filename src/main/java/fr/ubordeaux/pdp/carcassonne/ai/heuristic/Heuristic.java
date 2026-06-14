package fr.ubordeaux.pdp.carcassonne.ai.heuristic;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;

/**
 * Heuristic evaluation function for the Carcassonne AI.
 *
 * <p>Evaluates a board state from the perspective of the maximizing player. The returned value is
 * positive when the position favours {@code player}, negative when it favours {@code opponent}, and
 * zero for an even position.
 *
 * <p>Evaluation criteria.
 *
 * <p>Current score difference – the most reliable signal. Potential points from incomplete
 * structures – cities, roads and monasteries where the player has placed meeples but that are not
 * yet complete (weighted down to reflect uncertainty). Meeple advantage – having more available
 * meeples provides future flexibility.
 */
public class Heuristic implements HeuristicEvaluator {

  // Tunable weights

  /** Weight for the current confirmed score difference. */
  private static final double WEIGHT_SCORE = 1.0;

  /** Weight for potential (incomplete) city points. */
  private static final double WEIGHT_POTENTIAL_CITY = 0.6;

  /** Weight for potential (incomplete) road points. */
  private static final double WEIGHT_POTENTIAL_ROAD = 0.4;

  /** Weight for potential monastery points. */
  private static final double WEIGHT_POTENTIAL_MONASTERY = 0.5;

  /** Weight per available meeple advantage. */
  private static final double WEIGHT_MEEPLE = 0.3;

  /**
   * Evaluates the board from the perspective of the player (maximizing) versus the opponent
   * (minimizing).
   *
   * @param board the current board state
   * @param player the maximizing player (the AI)
   * @param opponent the minimizing player
   * @return a heuristic score (higher is better for the player)
   */
  @Override
  public double evaluate(IBoard board, IPlayer player, IPlayer opponent) {
    double score = 0.0;

    // 1. Current confirmed score difference
    score += WEIGHT_SCORE * (player.getScore() - opponent.getScore());

    // 2. Potential points from structures where the player has meeples
    score += evaluateStructures(board, player, opponent);

    // 3. Meeple availability advantage
    score += WEIGHT_MEEPLE * (player.getMeeples() - opponent.getMeeples());

    return score;
  }

  private double evaluateStructures(IBoard board, IPlayer player, IPlayer opponent) {
    return HeuristicStructureEvaluator.evaluateStructures(
        board,
        player,
        opponent,
        WEIGHT_POTENTIAL_CITY,
        WEIGHT_POTENTIAL_ROAD,
        WEIGHT_POTENTIAL_MONASTERY,
        -1.0,
        0.2);
  }
}
