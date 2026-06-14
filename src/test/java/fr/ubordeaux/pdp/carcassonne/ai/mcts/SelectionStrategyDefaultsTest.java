package fr.ubordeaux.pdp.carcassonne.ai.mcts;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class SelectionStrategyDefaultsTest {

  @Test
  void initializeDefaultIsNoOp() {
    // Verify the default initialize() doesn't throw
    SelectionStrategy strategy = new UCTSelector();
    strategy.initialize();
  }

  @Test
  void recordOutcomeDefaultIsNoOp() {
    // Verify the default recordOutcome() doesn't throw
    SelectionStrategy strategy = new UCTSelector();
    strategy.recordOutcome("action", 0.5);
  }
}
