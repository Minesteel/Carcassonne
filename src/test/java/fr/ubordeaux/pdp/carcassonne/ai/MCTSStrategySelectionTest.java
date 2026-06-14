package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.ai.heuristic.AggressiveHeuristic;
import fr.ubordeaux.pdp.carcassonne.ai.heuristic.Heuristic;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.MLSelector;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.SelectionStrategy;
import fr.ubordeaux.pdp.carcassonne.ai.mcts.UCTSelector;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class MCTSStrategySelectionTest {

  @Test
  void testMCTSStrategyWithUCTSelector() {
    SelectionStrategy uct = new UCTSelector();
    MCTSStrategy strategy = new MCTSStrategy(5000L, new Heuristic(), "standard", uct);

    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("UCT"));
  }

  @Test
  void testMCTSStrategyWithMLSelector() {
    SelectionStrategy ml = new MLSelector();
    MCTSStrategy strategy = new MCTSStrategy(5000L, new Heuristic(), "standard", ml);

    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("ML"));
  }

  @Test
  void testMCTSStrategyDefaultsToUCT() {
    // Default constructor should use UCT
    MCTSStrategy strategy = new MCTSStrategy();
    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("UCT"));
  }

  @Test
  void testMCTSStrategyWithAggressiveHeuristic() {
    SelectionStrategy selector = new MLSelector();
    MCTSStrategy strategy =
        new MCTSStrategy(5000L, new AggressiveHeuristic(), "aggressive", selector);

    assertNotNull(strategy);
    assertTrue(strategy.getName().contains("aggressive"));
    assertTrue(strategy.getName().contains("ML"));
  }
}
