package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import java.util.List;
import java.util.Map;

/**
 * Strategy for selecting actions during MCTS tree traversal.
 *
 * <p>Implementations include UCT (Upper Confidence bound applied to Trees) and machine learning
 * based selection strategies.
 */
public interface SelectionStrategy {

  /**
   * Selects an action from the given list based on visit statistics.
   *
   * @param actions List of possible actions
   * @param stats Map of action statistics (visits and rewards)
   * @return Selected action
   */
  <T> T selectAction(List<T> actions, Map<T, ActionStatistics> stats);

  /**
   * Returns the name of this selection strategy.
   *
   * @return strategy name
   */
  String getName();

  /** Initializes the strategy (can be used for training data loading or model setup). */
  default void initialize() {
    // Default no-op
  }

  /**
   * Notifies the strategy of action results (can be used for online learning).
   *
   * @param action Selected action
   * @param reward Received reward
   */
  default <T> void recordOutcome(T action, double reward) {
    // Default no-op
  }

  /**
   * Statistics for an action: visits and accumulated rewards.
   *
   * @param visits number of times visited
   * @param totalReward accumulated reward sum
   */
  record ActionStatistics(int visits, double totalReward) {
    public double meanReward() {
      return visits > 0 ? totalReward / visits : 0.0;
    }
  }
}
