package fr.ubordeaux.pdp.carcassonne.controller.command;

import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class CommandInterfaceCoverageTest {

  @Test
  void defaultIsValidInPhaseReturnsTrue() {
    // Create a minimal anonymous implementation to test the default method
    Command command = new Command() {
      @Override
      public void execute(CommandContext ctx) throws CommandException {
      }

      @Override
      public String getHelp() {
        return "help";
      }

      @Override
      public String getName() {
        return "test";
      }

      @Override
      public boolean isValidInState(GameState state) {
        return true;
      }
    };

    // The default isValidInPhase should always return true
    assertTrue(command.isValidInPhase(TurnPhase.AWAIT_DRAW));
    assertTrue(command.isValidInPhase(TurnPhase.AWAIT_PLACE));
    assertTrue(command.isValidInPhase(TurnPhase.AWAIT_MEEPLE));
    assertTrue(command.isValidInPhase(null));
  }
}
