package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStats;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;

/** Display connected players with id, name, and status. Supports: players [PLAYER_ID]. */
public class PlayersCommand implements Command {

  private final ServerStateManager stateManager;

  public PlayersCommand(ServerStateManager stateManager) {
    this.stateManager = stateManager;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    CommandOutput out = context.getOutput();

    if (stateManager == null) {
      throw new CommandException("No server running");
    }

    List<String> args = context.getParsedCommand().getArguments();

    if (!args.isEmpty()) {
      // Detailed info for a specific player
      String targetId = args.get(0);
      PlayerSession player = stateManager.findPlayer(targetId).orElse(null);
      if (player == null) {
        throw new CommandException("Player not found: " + targetId);
      }
      final PlayerStats stats = stateManager.scoreboardView().get(targetId);
      out.println("\n=== Player Info ===");
      out.printf("ID:     %s\n", player.getPlayerId());
      out.printf("Name:   %s\n", player.getPlayerName());
      out.printf("Status: %s\n", player.getStatus());
      if (stats != null) {
        out.printf("Wins:   %d\n", stats.getWins());
        out.printf("Losses: %d\n", stats.getLosses());
        out.printf("Games:  %d\n", stats.getGamesPlayed());
      }
      out.println("");
      return;
    }

    List<PlayerSession> players = stateManager.listPlayers();

    if (players.isEmpty()) {
      out.println("No players connected");
      return;
    }

    out.println("\n=== Connected Players ===");
    out.printf("%-5s %-20s %-15s\n", "ID", "Name", "Status");
    out.println("-".repeat(42));

    for (PlayerSession player : players) {
      out.printf(
          "%-5s %-20s %-15s\n", player.getPlayerId(), player.getPlayerName(), player.getStatus());
    }
    out.println("\n");
  }

  @Override
  public String getHelp() {
    return "players [PLAYER_ID]\n\nDisplays connected players. If ID given, shows detailed info.";
  }

  @Override
  public String getName() {
    return "players";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return true;
  }
}
