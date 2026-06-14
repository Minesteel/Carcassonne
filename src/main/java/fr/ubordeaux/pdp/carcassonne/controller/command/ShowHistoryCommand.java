package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import java.util.List;

/** Show History command - displays the move history. */
public class ShowHistoryCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();
    String subcmd = parsed.getArgumentCount() > 0 ? parsed.getArguments().get(0) : "";

    if (!"history".equals(subcmd)) {
      throw new CommandException(
          "Unknown show subcommand. Try: show hand, show score, show history, show configuration");
    }

    List<String> history = context.getMoveHistory();

    if (history.isEmpty()) {
      out.println("No moves yet");
      return;
    }

    out.println("Move History:");
    for (int i = 0; i < history.size(); i++) {
      out.println("  " + (i + 1) + ". " + history.get(i));
    }
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Display the history of moves played in this game.

        Shows a chronological list of all moves made.

        Usage:
          >> show history\
        """;
  }

  @Override
  public String getName() {
    return "show";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Show history valid during game and after game ends
    return state == GameState.IN_GAME || state == GameState.GAME_OVER;
  }
}
