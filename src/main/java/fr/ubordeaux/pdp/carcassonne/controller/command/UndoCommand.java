package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.controller.GameActionService;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;

/** Undo command - undoes the last N moves. Only allowed at the start of a turn. */
public class UndoCommand implements Command {

  private final GameActionService actionService;

  public UndoCommand(GameActionService actionService) {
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

    actionService.undo(context, count);

    out.println("Undid " + count + " move(s).");
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("undo [N]\n\n")
        .append("Undo the last N moves (default: 1).\n\n")
        .append("Arguments:\n")
        .append("  N - Number of moves to undo (optional, default: 1)\n\n")
        .append("Can only be used during an active game.\n\n")
        .append("Examples:\n")
        .append("  >> undo        (undo last move)\n")
        .append("  >> undo 3      (undo last 3 moves)")
        .toString();
  }

  @Override
  public String getName() {
    return "undo";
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
