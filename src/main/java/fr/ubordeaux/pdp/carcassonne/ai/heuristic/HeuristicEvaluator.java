package fr.ubordeaux.pdp.carcassonne.ai.heuristic;

import fr.ubordeaux.pdp.carcassonne.model.IBoard;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;

/** Contract for board evaluation functions used by AI search algorithms. */
public interface HeuristicEvaluator {

  /**
   * Evaluates a board position from the perspective of {@code player}.
   *
   * @param board current board state
   * @param player maximizing player
   * @param opponent minimizing player
   * @return heuristic score where higher is better for {@code player}
   */
  double evaluate(IBoard board, IPlayer player, IPlayer opponent);
}
