package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameEngine;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import fr.ubordeaux.pdp.carcassonne.view.cli.CLIGameObserver;
import java.io.File;
import java.io.IOException;

/** Load command - loads a game from a save file. */
public class LoadCommand implements Command {

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();
    ParsedCommand parsed = context.getParsedCommand();

    if (parsed.getArgumentCount() == 0) {
      throw new CommandException(getHelp());
    }

    if (parsed.getArgumentCount() >= 2) {
      throw new CommandException("Too many arguments (Usage: load <filename>)");
    }

    String filePath = parsed.getArguments().get(0);
    File saveFile = new File(filePath);
    if (!saveFile.exists()) {
      throw new CommandException("File not found: " + filePath);
    }

    if (!saveFile.canRead()) {
      throw new CommandException("Cannot read file: " + filePath);
    }

    // Create the game
    try {
      GameEngine engine = new GameEngine(context.getConfig());

      context.setEngine(engine);
      engine.attach(new CLIGameObserver(System.out));
    } catch (IOException e) {
      throw new CommandException("Failed to initialize game engine: " + e.getMessage(), e);
    }

    GameLogger.verbose("LoadCommand", "Loading game from: " + filePath);

    try {
      context.getEngine().loadGame(filePath);

      context.setCurrentPlayer(context.getEngine().whoseTurn());
      context.setCurrentState(GameState.IN_GAME);
      context.setTurnPhase(TurnPhase.AWAIT_DRAW);

      out.println("New game started!");
      out.println("Players: " + context.getConfig().getNumberOfPlayers());

      out.println(
          "It's "
              + context.getEngine().whoseTurn().getUserName()
              + "'s turn. Type 'draw' to draw your first tile.");

    } catch (IOException e) {
      throw new CommandException("Error reading file: " + e.getMessage(), e);
    }
  }

  @Override
  public String getHelp() {
    return new StringBuilder()
        .append("load <filename>\n\n")
        .append("Load a saved game from a file.\n\n")
        .append("Arguments:\n")
        .append("  <filename> - Path to the save file\n\n")
        .append("The save file should contain a previously saved game state.\n\n")
        .append("Examples:\n")
        .append("  >> load mygame.txt\n")
        .append("  >> load /path/to/save.txt")
        .toString();
  }

  @Override
  public String getName() {
    return "load";
  }

  @Override
  public boolean isValidInState(GameState state) {
    // Can load from INIT or GAME_OVER state
    return state == GameState.INIT || state == GameState.GAME_OVER;
  }
}
