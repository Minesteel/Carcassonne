package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class MLSelectorTest {

  @Test
  void testMLSelectorCreation() {
    MLSelector selector = new MLSelector(new Random(42));
    assertNotNull(selector);
    assertEquals("ML", selector.getName());
  }

  @Test
  void testMLSelectorSelectsUnvisitedActionsFirst() {
    MLSelector selector = new MLSelector(new Random(42));
    List<String> actions = List.of("A", "B", "C");
    Map<String, SelectionStrategy.ActionStatistics> stats = new HashMap<>();
    stats.put("A", new SelectionStrategy.ActionStatistics(5, 3.5));
    stats.put("B", new SelectionStrategy.ActionStatistics(0, 0.0)); // unvisited
    stats.put("C", new SelectionStrategy.ActionStatistics(3, 2.0));

    // Should prefer unvisited actions
    String selected = selector.selectAction(actions, stats);
    assertEquals("B", selected);
  }

  @Test
  void testMLSelectorSelectsGoodActions() {
    MLSelector selector = new MLSelector(new Random(42));
    List<String> actions = List.of("A", "B", "C");
    Map<String, SelectionStrategy.ActionStatistics> stats = new HashMap<>();
    // All visited, but B has best mean reward
    stats.put("A", new SelectionStrategy.ActionStatistics(10, 5.0)); // mean=0.5
    stats.put("B", new SelectionStrategy.ActionStatistics(10, 7.5)); // mean=0.75
    stats.put("C", new SelectionStrategy.ActionStatistics(10, 3.0)); // mean=0.3

    String selected = selector.selectAction(actions, stats);
    assertEquals("B", selected);
  }

  @Test
  void testMLSelectorUsesPretrainedPriorsWhenStatsEqual() {
    MLSelector selector = new MLSelector(new Random(42));

    List<String> actions = List.of("strong-action", "weak-action");
    Map<String, SelectionStrategy.ActionStatistics> stats = new HashMap<>();
    // Equal online stats: pretrained priors should drive selection.
    stats.put("strong-action", new SelectionStrategy.ActionStatistics(12, 6.0));
    stats.put("weak-action", new SelectionStrategy.ActionStatistics(12, 6.0));

    String selected = selector.selectAction(actions, stats);
    assertEquals("strong-action", selected);
  }

  @Test
  void testUCTSelectorConsistentWithUCT() {
    UCTSelector selector = new UCTSelector();
    assertNotNull(selector);
    assertEquals("UCT", selector.getName());

    List<String> actions = List.of("A", "B", "C");
    Map<String, SelectionStrategy.ActionStatistics> stats = new HashMap<>();
    stats.put("A", new SelectionStrategy.ActionStatistics(10, 5.0));
    stats.put("B", new SelectionStrategy.ActionStatistics(5, 4.0));
    stats.put("C", new SelectionStrategy.ActionStatistics(2, 1.5));

    // Should select valid action
    String selected = selector.selectAction(actions, stats);
    assertNotNull(selected);
    assertTrue(actions.contains(selected));
  }

  @Test
  void testSelectionStrategyRecordsOutcomes() {
    MLSelector selector = new MLSelector(new Random(42));

    // Record some outcomes
    selector.recordOutcome("action1", 0.8);
    selector.recordOutcome("action2", 0.3);
    selector.recordOutcome("action1", 0.9);

    // No exceptions should be thrown
    assertNotNull(selector);
  }

  @Test
  void testMLSelectorFallbackToUctWhenModelMissing() {
    MLSelector selector = new MLSelector(new Random(42), "/ai/missing_model.json");

    List<String> actions = List.of("A", "B");
    Map<String, SelectionStrategy.ActionStatistics> stats = new HashMap<>();
    stats.put("A", new SelectionStrategy.ActionStatistics(10, 8.0));
    stats.put("B", new SelectionStrategy.ActionStatistics(10, 4.0));

    String selected = selector.selectAction(actions, stats);
    assertEquals("A", selected);
  }
}
