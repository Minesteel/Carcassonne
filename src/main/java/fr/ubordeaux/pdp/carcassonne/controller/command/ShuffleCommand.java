package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;

/** Shuffle command - shuffles the tile deck before game starts. */
public class ShuffleCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    if (context.getEngine() == null) {
      throw new CommandException("No game engine available. Use 'new' to start a game first.");
    }
    context.getEngine().shuffleDeck();
    out.println("Deck shuffled.");
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("shuffle\n\n")
        .append("Shuffle the tile deck.\n\n")
        .append("This command can only be used before the game starts.\n")
        .append("It randomizes the order of tiles in the deck.\n\n")
        .append("Usage:\n")
        .append("  >> shuffle")
        .toString();
  }

  @Override
  public String getName() {
    return "shuffle";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Shuffle only valid before game starts
    return state == GameState.INIT;
  }
}
