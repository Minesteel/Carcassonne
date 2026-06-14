package fr.ubordeaux.pdp.carcassonne.controller;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.Move;
import fr.ubordeaux.pdp.carcassonne.model.Position;
import fr.ubordeaux.pdp.carcassonne.model.TileSegment;
import fr.ubordeaux.pdp.carcassonne.model.TileSegmentHelper;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import fr.ubordeaux.pdp.carcassonne.net.NetworkGameListener;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Handles all network multiplayer logic: sending moves, receiving opponent moves, and ping
 * management. Used by {@link GameTurnManager} to isolate network concerns.
 */
public class NetworkTurnHandler {

  /** Callback so the handler can drive turn state changes in the manager. */
  public interface TurnCallback {
    IGameEngine getEngine();

    ITile getCurrentTile();

    void setCurrentTile(ITile tile);

    void setLastPlacedPos(Position pos);

    void setTurnPhase(TurnPhase phase);

    void advanceTurn();

    void endGame();

    boolean isInGame();
  }

  private final GameTurnManager.ViewCallback view;
  private NetworkService networkService;
  private int myPlayerIndex = -1;
  private boolean networkMode = false;
  private volatile String lastPingResult;

  /**
   * Creates a new NetworkTurnHandler bound to the given view callback.
   *
   * @param view the view callback used for UI updates
   */
  public NetworkTurnHandler(GameTurnManager.ViewCallback view) {
    this.view = view;
  }

  // ── Getters ───────────────────────────────────────────────

  /** Returns {@code true} if network mode is active. */
  public boolean isNetworkMode() {
    return networkMode;
  }

  /** Returns the active network service, or {@code null} if not in network mode. */
  public NetworkService getNetworkService() {
    return networkService;
  }

  public String getLastPingResult() {
    return lastPingResult;
  }

  // ── Configuration ─────────────────────────────────────────

  /** Activates network mode for the given service and player index. */
  public void setNetworkMode(NetworkService service, int playerIndex) {
    this.networkService = service;
    this.myPlayerIndex = playerIndex;
    this.networkMode = true;
  }

  /** Clears the network mode and resets network state. */
  public void clearNetworkMode() {
    if (networkService != null) {
      networkService.setGameListener(null);
    }
    this.networkMode = false;
    this.myPlayerIndex = -1;
    this.networkService = null;
    this.lastPingResult = null;
  }

  /**
   * Leave the current network game gracefully: send LEAVE_GAME to server, disconnect, and stop the
   * server if this client was hosting.
   */
  public void leaveNetworkGame() {
    if (!networkMode || networkService == null) {
      return;
    }
    NetworkService svc = this.networkService;
    new Thread(
        () -> {
          try {
            if (svc.isConnected()) {
              svc.leaveGame();
              svc.disconnect();
            }
          } catch (Exception e) {
            // Best-effort cleanup
          }
          svc.stopServer();
        },
        "net-leave-game")
            .start();
  }

  /** Returns whether it is the network opponent's turn using the current engine state. */
  public boolean isNetworkOpponentTurn() {
    if (!networkMode) {
      return false;
    }
    // Caller must ensure engine is not null before checking this
    return false; // overridden via engine check in GameTurnManager
  }

  /**
   * Returns whether it is the network opponent's turn given the provided engine.
   *
   * @param engine the game engine to inspect for whose turn it is
   * @return {@code true} if the current turn belongs to the remote opponent
   */
  public boolean isNetworkOpponentTurn(IGameEngine engine) {
    if (!networkMode || engine == null) {
      return false;
    }
    return engine.whoseTurn() != engine.getPlayer(myPlayerIndex);
  }

  // ── Listener setup ────────────────────────────────────────

  /** Registers a game listener on the given network service. */
  public void setupGameListener(NetworkService service, TurnCallback callback) {
    service.setGameListener(
        new NetworkGameListener() {
          @Override
          public void onGameStart(
              String gid,
              int s,
              String d,
              String sh,
              List<String> pn,
              int mi,
              boolean r,
              boolean bm,
              int bt,
              boolean cm) {
            // Already started — ignore further GAME_START messages
          }

          @Override
          public void onOpponentMove(String command) {
            applyOpponentMove(command, callback);
          }

          @Override
          public void onGameOver() {
            view.runOnUiThread(callback::endGame);
          }

          @Override
          public void onPlayerLeft(String playerName) {
            view.runOnUiThread(
                () -> {
                  view.showError(playerName + " " + I18n.t("gui.status.player_left"));
                  callback.endGame();
                });
          }
        });
  }

  // ── Sending moves ─────────────────────────────────────────

  /**
   * Sends a move command to the server asynchronously.
   *
   * @param moveArgs the move command string to send
   */
  public void sendMoveToServer(String moveArgs) {
    if (networkService == null) {
      return;
    }
    new Thread(
        () -> {
          try {
            networkService.sendMove(moveArgs);
          } catch (IOException e) {
            view.runOnUiThread(
                () -> view.setStatus(I18n.t("gui.status.network_error", e.getMessage())));
          }
        },
        "net-send-move")
            .start();
  }

  // ── Receiving opponent moves ──────────────────────────────

  /**
   * Applies an opponent's move command received from the server to the local game state.
   *
   * @param command the raw move command string from the opponent
   * @param callback the turn callback used to update engine and UI state
   */
  public void applyOpponentMove(String command, TurnCallback callback) {
    view.runOnUiThread(
        () -> {
          if (!callback.isInGame()) {
            return;
          }
          String cmd = command.trim().toLowerCase(Locale.ROOT);
          String[] parts = cmd.split("\\s+");

          if (parts[0].equals("draw")) {
            applyRemoteDraw(callback);
          } else if (parts[0].equals("place") && parts.length >= 3) {
            int neighborId = Integer.parseInt(parts[1]);
            int side = Integer.parseInt(parts[2]);
            int rotation = parts.length >= 4 ? Integer.parseInt(parts[3]) : 0;
            applyRemotePlace(neighborId, side, rotation, callback);
          } else if (parts[0].equals("meeple")) {
            if (parts.length >= 2 && (parts[1].equals("pass") || parts[1].equals("skip"))) {
              applyRemoteMeepleSkip(callback);
            } else if (parts.length >= 3) {
              int side = Integer.parseInt(parts[1]);
              int param = Integer.parseInt(parts[2]);
              applyRemoteMeeple(side, param, callback);
            }
          }
        });
  }

  private void applyRemoteDraw(TurnCallback callback) {
    IGameEngine engine = callback.getEngine();
    if (engine.isEndGame()) {
      callback.endGame();
      return;
    }
    engine.drawTile();
    ITile tile = engine.getCurrentTile();
    callback.setCurrentTile(tile);
    callback.setTurnPhase(TurnPhase.AWAIT_PLACE);
    view.setBoardPhase(TurnPhase.AWAIT_PLACE, tile, null);
    view.refreshAll();
    view.setStatus(I18n.t("gui.status.opponent_drew", engine.whoseTurn().getUserName()));
  }

  private void applyRemotePlace(int neighborId, int side, int rotation, TurnCallback callback) {
    ITile currentTile = callback.getCurrentTile();
    if (currentTile == null) {
      return;
    }
    IGameEngine engine = callback.getEngine();
    currentTile.setRotation(rotation);
    Move move = new Move(neighborId, side, rotation);
    Position nbPos = engine.getBoard().getTilePositionsById().get(neighborId);
    Position lastPlacedPos = null;
    if (nbPos != null) {
      lastPlacedPos = nbPos.getNeighbor(move.side());
    }
    callback.setLastPlacedPos(lastPlacedPos);
    engine.placeTile(move, currentTile);
    callback.setTurnPhase(TurnPhase.AWAIT_MEEPLE);
    view.setBoardPhase(TurnPhase.AWAIT_MEEPLE, currentTile, lastPlacedPos);
    view.refreshAll();
    view.setStatus(I18n.t("gui.status.opponent_placed", engine.whoseTurn().getUserName()));
  }

  private void applyRemoteMeeple(int side, int param, TurnCallback callback) {
    ITile currentTile = callback.getCurrentTile();
    if (currentTile == null) {
      return;
    }
    IGameEngine engine = callback.getEngine();
    TileSegment seg = TileSegmentHelper.canonicalCorner(currentTile, currentTile.getId(), side,
        param);
    engine.placeMeeple(seg);
    callback.setCurrentTile(null);
    callback.setLastPlacedPos(null);
    callback.advanceTurn();
  }

  private void applyRemoteMeepleSkip(TurnCallback callback) {
    callback.getEngine().skipMeeple();
    callback.setCurrentTile(null);
    callback.setLastPlacedPos(null);
    callback.advanceTurn();
  }

  // ── Ping ──────────────────────────────────────────────────

  /** Sends a ping to the server asynchronously and updates the last ping result. */
  public void triggerPing() {
    if (networkService == null) {
      return;
    }
    new Thread(
        () -> {
          try {
            String result = networkService.ping();
            int idx = result.indexOf("TIME=");
            String ms = idx >= 0 ? result.substring(idx + 5) : result;
            lastPingResult = ms;
            view.runOnUiThread(view::refreshAll);
          } catch (IOException e) {
            lastPingResult = "timeout";
            view.runOnUiThread(view::refreshAll);
          }
        },
        "ping-thread")
            .start();
  }
}
