package fr.ubordeaux.pdp.carcassonne.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class AIStrategyTest {

  @Test
  void concreteStrategiesImplementInterface() {
    assertTrue(AIStrategy.class.isAssignableFrom(MiniMaxStrategy.class));
    assertTrue(AIStrategy.class.isAssignableFrom(IterativeMinMaxStrategy.class));
    assertTrue(AIStrategy.class.isAssignableFrom(RandomStrategy.class));
  }

  @Test
  void strategyNamesAreNonBlank() {
    AIStrategy miniMax = new MiniMaxStrategy();
    AIStrategy iterative = new IterativeMinMaxStrategy();
    final AIStrategy random = new RandomStrategy(123L);

    assertFalse(miniMax.getName().isBlank());
    assertFalse(iterative.getName().isBlank());
    assertFalse(random.getName().isBlank());
  }
}
