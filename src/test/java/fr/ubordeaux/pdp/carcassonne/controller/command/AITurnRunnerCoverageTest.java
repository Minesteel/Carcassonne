package fr.ubordeaux.pdp.carcassonne.controller.command;

import org.junit.jupiter.api.Test;

@SuppressWarnings({
  "checkstyle:MissingJavadocType",
  "checkstyle:MagicNumber",
  "checkstyle:AbbreviationAsWordInName"
})
class AITurnRunnerCoverageTest {

  @Test
  void runIfAIDoesNotThrow() {
    CommandContext context = new CommandContext();
    NullCommandOutput output = new NullCommandOutput();
    // This is a documented no-op, should not throw
    AITurnRunner.runIfAI(context, output);
  }

  @Test
  void runIfAIWithNullArgs() {
    // No-op should handle nulls gracefully
    AITurnRunner.runIfAI(null, null);
  }
}
