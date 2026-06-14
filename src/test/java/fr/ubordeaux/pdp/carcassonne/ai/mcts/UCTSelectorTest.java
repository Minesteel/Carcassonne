package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy.ActionStatistics;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class UCTSelectorTest {

  @Test
  void getNameReturnsUCT() {
    UCTSelector selector = new UCTSelector();
    assertEquals("UCT", selector.getName());
  }

  @Test
  void selectsUnvisitedActionFirst() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("A", "B", "C");
    Map<String, ActionStatistics> stats = new HashMap<>();
    stats.put("A", new ActionStatistics(5, 3.0));
    // B and C are unvisited

    String selected = selector.selectAction(actions, stats);
    assertTrue("B".equals(selected) || "C".equals(selected));
  }

  @Test
  void selectsNullStatsAsUnvisited() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("A", "B");
    Map<String, ActionStatistics> stats = new HashMap<>();
    // No stats at all => all unvisited
    String selected = selector.selectAction(actions, stats);
    assertNotNull(selected);
  }

  @Test
  void selectsZeroVisitsAsUnvisited() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("A", "B");
    Map<String, ActionStatistics> stats = new HashMap<>();
    stats.put("A", new ActionStatistics(0, 0.0));
    stats.put("B", new ActionStatistics(10, 8.0));

    String selected = selector.selectAction(actions, stats);
    assertEquals("A", selected);
  }

  @Test
  void selectsBestUCTScoreWhenAllVisited() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("A", "B", "C");
    Map<String, ActionStatistics> stats = new HashMap<>();
    // A: high mean reward
    stats.put("A", new ActionStatistics(100, 90.0));
    // B: low mean reward
    stats.put("B", new ActionStatistics(100, 10.0));
    // C: medium mean reward
    stats.put("C", new ActionStatistics(100, 50.0));

    String selected = selector.selectAction(actions, stats);
    assertEquals("A", selected);
  }

  @Test
  void explorationFavorsLessVisitedActions() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("A", "B");
    Map<String, ActionStatistics> stats = new HashMap<>();
    // A: many visits, moderate reward
    stats.put("A", new ActionStatistics(1000, 500.0));
    // B: very few visits, similar mean reward -> UCT exploration should favor B
    stats.put("B", new ActionStatistics(1, 0.5));

    String selected = selector.selectAction(actions, stats);
    assertEquals("B", selected);
  }

  @Test
  void singleActionAlwaysSelected() {
    UCTSelector selector = new UCTSelector(new Random(42));
    List<String> actions = List.of("only");
    Map<String, ActionStatistics> stats = new HashMap<>();
    stats.put("only", new ActionStatistics(5, 3.0));

    assertEquals("only", selector.selectAction(actions, stats));
  }

  @Test
  void nullRandomDefaultsToNewRandom() {
    UCTSelector selector = new UCTSelector(null);
    List<String> actions = List.of("A");
    Map<String, ActionStatistics> stats = new HashMap<>();
    assertNotNull(selector.selectAction(actions, stats));
  }

  @Test
  void defaultConstructorWorks() {
    UCTSelector selector = new UCTSelector();
    List<String> actions = List.of("A", "B");
    Map<String, ActionStatistics> stats = new HashMap<>();
    assertNotNull(selector.selectAction(actions, stats));
  }
}
