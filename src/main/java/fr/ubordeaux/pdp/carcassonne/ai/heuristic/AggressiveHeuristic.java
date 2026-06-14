package fr.ubordeaux.pdp.carcassonne.ai.heuristic;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;

/**
 * Aggressive heuristic that values pressure and denial more strongly than the balanced heuristic.
 */
public class AggressiveHeuristic implements HeuristicEvaluator {

  private static final double WEIGHT_SCORE = 1.2;
  private static final double WEIGHT_POTENTIAL_CITY = 0.95;
  private static final double WEIGHT_POTENTIAL_ROAD = 0.65;
  private static final double WEIGHT_POTENTIAL_MONASTERY = 0.45;
  private static final double WEIGHT_MEEPLE = 0.1;

  @Override
  public double evaluate(IBoard board, IPlayer player, IPlayer opponent) {
    double score = 0.0;
    score += WEIGHT_SCORE * (player.getScore() - opponent.getScore());
    score += evaluateStructures(board, player, opponent);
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
        -1.3,
        -0.2);
  }
}
