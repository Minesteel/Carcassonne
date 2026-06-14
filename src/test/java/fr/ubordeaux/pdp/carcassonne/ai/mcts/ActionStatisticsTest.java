package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy.ActionStatistics;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class ActionStatisticsTest {

  @Test
  void meanRewardWithPositiveVisits() {
    ActionStatistics stats = new ActionStatistics(10, 5.0);
    assertEquals(0.5, stats.meanReward(), 0.001);
  }

  @Test
  void meanRewardWithZeroVisits() {
    ActionStatistics stats = new ActionStatistics(0, 0.0);
    assertEquals(0.0, stats.meanReward(), 0.001);
  }

  @Test
  void meanRewardWithOneVisit() {
    ActionStatistics stats = new ActionStatistics(1, 0.75);
    assertEquals(0.75, stats.meanReward(), 0.001);
  }

  @Test
  void recordFields() {
    ActionStatistics stats = new ActionStatistics(42, 21.0);
    assertEquals(42, stats.visits());
    assertEquals(21.0, stats.totalReward(), 0.001);
  }
}
