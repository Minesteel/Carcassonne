package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;

/** Show Hand command - displays the current tile and available meeples. */
public class ShowHandCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();
    String subcmd = parsed.getArgumentCount() > 0 ? parsed.getArguments().get(0) : "";

    if (!"hand".equals(subcmd)) {
      throw new CommandException(
          "Unknown show subcommand. Try: show hand, show score, show history, show configuration");
    }

    ITile currentTile = context.getCurrentTile();

    if (currentTile == null) {
      out.println("No tile in hand (draw a tile first)");
      return;
    }

    IPlayer currentPlayer = context.getCurrentPlayer();

    out.println("Current Hand:");
    out.println("  Tile: " + currentTile.toString());

    if (currentPlayer != null) {
      out.println("  Meeples available: " + currentPlayer.getMeeples() + "/7");
    } else {
      out.println("  (Player information not available)");
    }
  }

  @Override
  @SuppressWarnings("checkstyle:Indentation")
  public String getHelp() {
    return """

        Display the current tile and available meeples.

        Shows:
          - The tile you drew this turn
          - Number of meeples you have remaining

        Can only be used during an active game.

        Usage:
          >> show hand\
        """;
  }

  @Override
  public String getName() {
    return "show";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Show hand only valid during active game
    return state == GameState.IN_GAME;
  }
}
