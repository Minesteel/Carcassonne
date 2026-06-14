package fr.ubordeaux.pdp.carcassonne.controller.command;

import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.net.server.GameSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStatus;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.util.List;

/** Start a remote game with specified idle players. */
public class RemoteNewGameCommand implements Command {

  private final ServerStateManager stateManager;

  public RemoteNewGameCommand(ServerStateManager stateManager) {
    this.stateManager = stateManager;
  }

  @Override
  public void execute(CommandContext context) throws CommandException {
    final CommandOutput out = context.getOutput();

    if (stateManager == null) {
      throw new CommandException("No server running");
    }

    List<String> playerIds = context.getParsedCommand().getArguments();

    if (playerIds.isEmpty()) {
      throw new CommandException("Usage: rnew PLAYER_ID [PLAYER_ID...]");
    }

    // Validate all players exist and are idle
    for (String playerId : playerIds) {
      PlayerSession player = stateManager.findPlayer(playerId).orElse(null);
      if (player == null) {
        throw new CommandException("Player not found: " + playerId);
      }
      if (player.getStatus() != PlayerStatus.IDLE) {
        throw new CommandException(
            "Player '"
                + player.getPlayerName()
                + "' is not available (status: "
                + player.getStatus()
                + ")");
      }
    }

    // Create game
    GameSession game = stateManager.createGame(playerIds);
    out.println(
        "Remote game created: "
            + game.getGameId()
            + " with players: "
            + String.join(", ", playerIds));

    // Show starting tile and whose turn it is
    IGameEngine engine = game.getContext().getEngine();
    if (engine != null) {
      ITile startTile = engine.getCurrentTile();
      if (startTile != null) {
        DrawCommand.printTile(out, startTile);
      }
      if (engine.whoseTurn() != null) {
        out.println(
            "It's "
                + engine.whoseTurn().getUserName()
                + "'s turn. Type 'draw' to draw the first tile.");
      }
    }
  }

  @Override
  public String getHelp() {
    return "rnew PLAYER_ID [PLAYER_ID...]\n\nStarts a remote game with idle players.";
  }

  @Override
  public String getName() {
    return "rnew";
  }

  @Override
  public boolean isValidInState(GameState state) {
    return true;
  }
}
