package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.IOException;

/** Save command - saves the current game to a file. */
public class SaveCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();

    IGameEngine engine = context.getEngine();
    if (engine == null) {
      throw new CommandException("No game in progress.");
    }

    if (parsed.getArgumentCount() == 0) {
      throw new CommandException(getHelp());
    }

    String filePath = parsed.getArguments().get(0);
    try {
      if (parsed.getArgumentCount() == 1) {
        engine.saveGame(false, filePath);
      } else if (parsed.getArgumentCount() >= 2) {
        String message = "";
        for (int i = 1; i < parsed.getArgumentCount(); i++) {
          message += parsed.getArguments().get(i);
          message += " ";
        }
        GameLogger.debug("SaveCommand", message);
        engine.saveGame(false, filePath, message);
      } else {
        throw new CommandException("Game could't be save: no argument");
      }
      out.println("Game saved to " + engine.getSaveFilepath());
    } catch (IOException e) {
      throw new CommandException("Error saving file: " + e.getMessage(), e);
    }
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("save <filename>\n\n")
        .append("Save the current game state to a file.\n\n")
        .append("Arguments:\n")
        .append("  <filename> - Path where the game will be saved\n\n")
        .append("The game state will be serialized to the specified file.\n")
        .append("You can load it later using the 'load' command.\n\n")
        .append("Examples:\n")
        .append("  >> save mygame.txt\n")
        .append("  >> save /path/to/save.txt")
        .toString();
  }

  @Override
  public String getName() {
    return "save";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Can only save during active game
    return state == GameState.IN_GAME;
  }
}
