package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/** Redo command - redoes the last N undone moves. Only allowed at the start of a turn. */
public class RedoCommand implements Command {

  private final GameActionService actionService;

  public RedoCommand(GameActionService actionService) {
    this.actionService = actionService;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();

    int count = 1;

    if (parsed.getArgumentCount() > 0) {
      try {
        count = Integer.parseInt(parsed.getArguments().get(0));

        if (count <= 0) {
          throw new CommandException("Number of moves must be positive");
        }
      } catch (NumberFormatException e) {
        throw new CommandException("Invalid number: " + parsed.getArguments().get(0));
      }
    }

    actionService.redo(context, count);

    out.println("Redid " + count + " move(s).");
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("redo [N]\n\n")
        .append("Redo the last N undone moves (default: 1).\n\n")
        .append("Arguments:\n")
        .append("  N - Number of moves to redo (optional, default: 1)\n\n")
        .append("Can only be used during an active game after using undo.\n\n")
        .append("Examples:\n")
        .append("  >> redo        (redo last undone move)\n")
        .append("  >> redo 2      (redo last 2 undone moves)")
        .toString();
  }

  @Override
  public String getName() {
    return "redo";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return state == GameState.IN_GAME;
  }

  @Override
  public boolean isValidInPhase(TurnPhase phase) {
    return phase == TurnPhase.AWAIT_DRAW;
  }
}
