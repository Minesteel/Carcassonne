package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** UCT (Upper Confidence bound applied to Trees) selection strategy for MCTS. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class UCTSelector implements SelectionStrategy {

  private static final double EXPLORATION_CONSTANT = Math.sqrt(2.0);

  private final Random random;

  /** Creates a UCT selector with system random. */
  public UCTSelector() {
    this(new Random());
  }

  /**
   * Creates a UCT selector with the given random generator.
   *
   * @param random random number generator (used for tie-breaking)
   */
  public UCTSelector(Random random) {
    this.random = random != null ? random : new Random();
  }

  @Override
  public <T> T selectAction(List<T> actions, Map<T, ActionStatistics> stats) {
    List<T> unvisited = new ArrayList<>();
    int totalVisits = 0;

    // Collect unvisited actions and total visit count
    for (T action : actions) {
      ActionStatistics actionStats = stats.get(action);
      if (actionStats == null || actionStats.visits() == 0) {
        unvisited.add(action);
      } else {
        totalVisits += actionStats.visits();
      }
    }

    // Prefer unvisited actions (exploration phase)
    if (!unvisited.isEmpty()) {
      return unvisited.get(random.nextInt(unvisited.size()));
    }

    // Apply UCT formula to visited actions
    T bestAction = actions.getFirst();
    double bestScore = Double.NEGATIVE_INFINITY;
    int normalizedTotal = Math.max(1, totalVisits);

    for (T action : actions) {
      ActionStatistics actionStats = stats.get(action);
      double meanReward = actionStats.meanReward();
      double exploration =
          Math.sqrt(Math.log(normalizedTotal + 1.0) / Math.max(1, actionStats.visits()));
      double score = meanReward + (EXPLORATION_CONSTANT * exploration);

      if (score > bestScore) {
        bestScore = score;
        bestAction = action;
      }
    }

    return bestAction;
  }

  @Override
  public String getName() {
    return "UCT";
  }
}
