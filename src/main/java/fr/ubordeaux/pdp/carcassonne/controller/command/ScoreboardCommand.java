package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStats;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;

/** Display the scoreboard with wins, losses and games played for known players. */
public class ScoreboardCommand implements Command {

  private final ServerStateManager stateManager;

  public ScoreboardCommand(ServerStateManager stateManager) {
    this.stateManager = stateManager;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();

    if (stateManager == null) {
      throw new CommandException("No server running");
    }

    List<PlayerStats> scoreboard = stateManager.listScoreboard();

    if (scoreboard.isEmpty()) {
      out.println("No players recorded yet");
      return;
    }

    out.println("\n=== Scoreboard ===");
    out.printf("%-20s %5s %5s %5s %10s\n", "Player", "Wins", "Loss", "Games", "Win Rate");
    out.println("-".repeat(55));

    for (PlayerStats stats : scoreboard) {
      String name = stats.getPlayerName();
      int wins = stats.getWins();
      int losses = stats.getLosses();
      int games = stats.getGamesPlayed();
      double winRate = games > 0 ? (100.0 * wins / games) : 0.0;
      out.printf("%-20s %5d %5d %5d %9.1f%%\n", name, wins, losses, games, winRate);
    }
    out.println("\n");
  }

  @Override
  public String getHelp() {
    return "scoreboard\n\nDisplays wins, losses and played games for known players.";
  }

  @Override
  public String getName() {
    return "scoreboard";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return true;
  }
}
