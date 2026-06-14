package fr.ubordeaux.pdp.carcassonne.net.server;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import fr.ubordeaux.pdp.carcassonne.net.protocol.MessageType;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.BiConsumer;

/**
 * Central synchronized storage for connected players, game sessions and scoreboard.
 *
 * <p>This class is intentionally scaffold-only for F39.
 */
public class ServerStateManager {

  private final ReadWriteLock lock = new ReentrantReadWriteLock();
  private final Map<String, PlayerSession> playersById = new ConcurrentHashMap<>();
  private final Map<String, GameSession> gamesById = new ConcurrentHashMap<>();
  private final Map<String, PlayerStats> scoreboardByPlayerId = new ConcurrentHashMap<>();
  private final Map<String, Invitation> invitationsById = new ConcurrentHashMap<>();
  private int invitationCounter;

  /** Callback to notify a specific player: (playerId, message). */
  private volatile BiConsumer<String, String> playerNotifier;

  private volatile GameConfig gameConfig = new GameConfig.Builder().build();

  /** Configure the server-side game config used when creating authoritative game sessions. */
  public void setGameConfig(GameConfig config) {
    if (config != null) {
      this.gameConfig = config;
    }
  }

  public Optional<PlayerSession> findPlayer(String playerId) {
    return Optional.ofNullable(playersById.get(playerId));
  }

  /** Find a player by name (case-insensitive). Returns the first match. */
  private Optional<PlayerSession> findPlayerByName(String name) {
    return playersById.values().stream()
        .filter(p -> p.getPlayerName().equalsIgnoreCase(name))
        .findFirst();
  }

  /** Resolve a player by ID first, then by name as fallback. */
  public Optional<PlayerSession> resolvePlayer(String idOrName) {
    Optional<PlayerSession> byId = findPlayer(idOrName);
    if (byId.isPresent()) {
      return byId;
    }
    return findPlayerByName(idOrName);
  }

  /** Returns an unmodifiable snapshot of all currently connected players. */
  public List<PlayerSession> listPlayers() {
    lock.readLock().lock();
    try {
      return List.copyOf(playersById.values());
    } finally {
      lock.readLock().unlock();
    }
  }

  /** Returns an unmodifiable snapshot of all active game sessions. */
  public List<GameSession> listGames() {
    lock.readLock().lock();
    try {
      return List.copyOf(gamesById.values());
    } finally {
      lock.readLock().unlock();
    }
  }

  /** Returns an unmodifiable snapshot of all player statistics for the scoreboard. */
  public List<PlayerStats> listScoreboard() {
    lock.readLock().lock();
    try {
      return List.copyOf(scoreboardByPlayerId.values());
    } finally {
      lock.readLock().unlock();
    }
  }

  /** Assigns an ID and registers a new player connection with the given name. */
  public PlayerSession registerPlayer(String playerName) {
    lock.writeLock().lock();
    try {
      String playerId = String.valueOf(playersById.size() + 1);
      PlayerSession session = new PlayerSession(playerId, playerName);
      playersById.put(playerId, session);
      scoreboardByPlayerId.put(playerId, new PlayerStats(playerId, playerName));
      return session;
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Release player resources and update status. */
  public void unregisterPlayer(String playerId) {
    lock.writeLock().lock();
    try {
      handlePlayerLeave(playerId);
      playersById.remove(playerId);
      // Note: scoreboardByPlayerId is NOT removed to preserve historical scoreboard data
    } finally {
      lock.writeLock().unlock();
    }
  }

  /**
   * Handle a player leaving a game in progress. Cancels the game session, resets both players to
   * IDLE, and notifies the opponent with a PLAYER_LEFT message.
   */
  public void handlePlayerLeave(String playerId) {
    PlayerSession player = playersById.get(playerId);
    if (player == null || player.getStatus() != PlayerStatus.IN_GAME) {
      return;
    }
    String gameId = player.getCurrentGameId();
    if (gameId == null) {
      return;
    }
    GameSession game = gamesById.get(gameId);
    if (game == null) {
      return;
    }

    game.setStatus(GameSessionStatus.CANCELLED);

    String leaverName = safe(player.getPlayerName());
    for (String pid : game.getPlayerIds()) {
      PlayerSession p = playersById.get(pid);
      if (p != null) {
        p.setStatus(PlayerStatus.IDLE);
        p.setCurrentGameId(null);
        if (!pid.equals(playerId)) {
          notifyPlayer(pid, MessageType.PLAYER_LEFT.command() + " " + leaverName);
        }
      }
    }
  }

  /** Validate players are idle, then create a new game session. */
  public GameSession createGame(List<String> playerIds) {
    lock.writeLock().lock();
    try {
      // Validate players exist and are idle
      for (String pid : playerIds) {
        PlayerSession p = playersById.get(pid);
        if (p == null) {
          throw new IllegalArgumentException("Player not found: " + pid);
        }
        if (p.getStatus() != PlayerStatus.IDLE) {
          throw new IllegalArgumentException(
              "Player not available: " + pid + " (status=" + p.getStatus() + ")");
        }
      }

      String gameId = String.valueOf(gamesById.size() + 1);
      GameSession session;
      try {
        session = new GameSession(gameId, playerIds, gameConfig);
      } catch (IOException e) {
        throw new IllegalStateException(
            "Failed to initialize server game engine: " + e.getMessage(), e);
      }
      gamesById.put(gameId, session);

      // Update players
      for (String pid : playerIds) {
        PlayerSession p = playersById.get(pid);
        if (p != null) {
          p.setStatus(PlayerStatus.IN_GAME);
          p.setCurrentGameId(gameId);
        }
      }

      // Broadcast GAME_START to each participant
      StringBuilder names = new StringBuilder();
      for (int i = 0; i < playerIds.size(); i++) {
        if (i > 0) {
          names.append(",");
        }
        String pid = playerIds.get(i);
        PlayerSession ps = playersById.get(pid);
        names.append(ps != null ? safe(ps.getPlayerName()) : "Player-" + pid);
      }
      for (int idx = 0; idx < playerIds.size(); idx++) {
        String pid = playerIds.get(idx);
        String gameStartMsg =
            MessageType.GAME_START.command()
                + " GAME_ID="
                + session.getGameId()
                + " SEED="
                + session.getGameSeed()
                + " DECK="
                + session.getDeckPath()
                + " SHUFFLE="
                + session.getShuffleAlgo()
                + " PLAYERS="
                + names
                + " YOUR_INDEX="
                + idx
                + " RIVER="
                + session.isRiverMode()
                + " BLITZ="
                + session.isBlitzMode()
                + " BLITZ_TIME="
                + session.getBlitzTimeMinutes()
                + " CONTEST="
                + session.isContestMode();
        notifyPlayer(pid, gameStartMsg);
      }

      return session;
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Route a game command to the authoritative session and let it validate via GameEngine. */
  public void executeMove(String gameId, String playerId, String commandLine)
      throws CommandException {
    GameSession session = gamesById.get(gameId);
    if (session == null) {
      throw new CommandException("Invalid game ID: " + gameId);
    }
    PlayerSession player = playersById.get(playerId);
    if (player == null) {
      throw new CommandException("Unknown player: " + playerId);
    }
    if (!gameId.equals(player.getCurrentGameId())) {
      throw new CommandException("Player not in this game");
    }
    session.executeMove(playerId, commandLine);
  }

  /** Returns a snapshot of the server state including player/game counts. */
  public ServerStatusState state(boolean serverRunning, int listeningPort) {
    return new ServerStatusState(
        serverRunning,
        listeningPort,
        playersById.size(),
        (int)
            gamesById.values().stream()
                .filter(
                    g ->
                        g.getStatus() == GameSessionStatus.IN_PROGRESS
                            || g.getStatus() == GameSessionStatus.WAITING)
                .count());
  }

  /** Set the callback used to push messages to individual players. */
  public void setPlayerNotifier(BiConsumer<String, String> notifier) {
    this.playerNotifier = notifier;
  }

  private void notifyPlayer(String playerId, String message) {
    BiConsumer<String, String> n = playerNotifier;
    if (n != null) {
      n.accept(playerId, message);
    }
  }

  // ── Invitation management ──────────────────────────────────────────────

  /** Send an invitation from one player to another. */
  public Invitation sendInvitation(String fromPlayerId, String toPlayerId) {
    lock.writeLock().lock();
    try {
      PlayerSession from = playersById.get(fromPlayerId);
      if (from == null) {
        throw new IllegalArgumentException("Player not found: " + fromPlayerId);
      }
      PlayerSession to = playersById.get(toPlayerId);
      if (to == null) {
        throw new IllegalArgumentException("Player not found: " + toPlayerId);
      }
      if (fromPlayerId.equals(toPlayerId)) {
        throw new IllegalArgumentException("Cannot invite yourself");
      }
      if (from.getStatus() != PlayerStatus.IDLE) {
        throw new IllegalArgumentException(
            "You are not available (status=" + from.getStatus() + ")");
      }
      if (to.getStatus() == PlayerStatus.AWAY) {
        throw new IllegalArgumentException("Player is away");
      }
      if (to.getStatus() == PlayerStatus.IN_GAME) {
        throw new IllegalArgumentException("Player is already in a game");
      }
      if (to.getStatus() == PlayerStatus.WAIT_GAME) {
        throw new IllegalArgumentException("Player already has a pending invitation");
      }

      // Cancel any existing pending invitation from this player
      cancelPendingInvitationsFrom(fromPlayerId);

      String invId = String.valueOf(++invitationCounter);
      Invitation inv = new Invitation(invId, fromPlayerId, toPlayerId);
      invitationsById.put(invId, inv);

      from.setStatus(PlayerStatus.WAIT_GAME);
      to.setStatus(PlayerStatus.WAIT_GAME);
      from.setPendingInvitationId(invId);
      to.setPendingInvitationId(invId);

      long timeoutSec = Invitation.getTimeoutMs() / 1000;
      notifyPlayer(
          toPlayerId,
          MessageType.INVITATION_RECEIVED.command()
              + " FROM="
              + safe(from.getPlayerName())
              + " FROM_ID="
              + fromPlayerId
              + " EXPIRES="
              + timeoutSec
              + "s");

      return inv;
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Accept the pending invitation for the given player. */
  public Invitation acceptInvitation(String playerId) {
    lock.writeLock().lock();
    try {
      PlayerSession player = playersById.get(playerId);
      if (player == null) {
        throw new IllegalArgumentException("Player not found: " + playerId);
      }
      String invId = player.getPendingInvitationId();
      if (invId == null) {
        throw new IllegalArgumentException("No pending invitation");
      }
      Invitation inv = invitationsById.get(invId);
      if (inv == null || inv.getStatus() != Invitation.Status.PENDING) {
        throw new IllegalArgumentException("No pending invitation");
      }
      if (!inv.getToPlayerId().equals(playerId)) {
        throw new IllegalArgumentException("You are the inviter, not the invitee");
      }
      if (inv.isExpired()) {
        expireInvitation(inv);
        throw new IllegalArgumentException("Invitation has expired");
      }

      inv.setStatus(Invitation.Status.ACCEPTED);

      // Reset both players to IDLE so createGame() can set them to IN_GAME
      PlayerSession from = playersById.get(inv.getFromPlayerId());
      PlayerSession to = playersById.get(inv.getToPlayerId());
      if (from != null) {
        from.setStatus(PlayerStatus.IDLE);
        from.setPendingInvitationId(null);
      }
      if (to != null) {
        to.setStatus(PlayerStatus.IDLE);
        to.setPendingInvitationId(null);
      }

      notifyPlayer(
          inv.getFromPlayerId(), MessageType.INVITATION_ACCEPTED.command() + " STARTING_GAME");
      notifyPlayer(inv.getToPlayerId(), MessageType.GAME_STARTING.command());

      return inv;
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Decline the pending invitation for the given player. */
  public void declineInvitation(String playerId) {
    lock.writeLock().lock();
    try {
      PlayerSession player = playersById.get(playerId);
      if (player == null) {
        throw new IllegalArgumentException("Player not found: " + playerId);
      }
      String invId = player.getPendingInvitationId();
      if (invId == null) {
        throw new IllegalArgumentException("No pending invitation");
      }
      Invitation inv = invitationsById.get(invId);
      if (inv == null || inv.getStatus() != Invitation.Status.PENDING) {
        throw new IllegalArgumentException("No pending invitation");
      }
      if (!inv.getToPlayerId().equals(playerId)) {
        throw new IllegalArgumentException("You are the inviter; use CANCEL instead");
      }

      inv.setStatus(Invitation.Status.DECLINED);
      resetInvitationPlayers(inv);

      notifyPlayer(
          inv.getFromPlayerId(),
          MessageType.INVITATION_DECLINED.command() + " BY=" + safe(player.getPlayerName()));
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Cancel a pending invitation sent by the given player. */
  public void cancelInvitation(String playerId) {
    lock.writeLock().lock();
    try {
      PlayerSession player = playersById.get(playerId);
      if (player == null) {
        throw new IllegalArgumentException("Player not found: " + playerId);
      }
      String invId = player.getPendingInvitationId();
      if (invId == null) {
        throw new IllegalArgumentException("No pending invitation to cancel");
      }
      Invitation inv = invitationsById.get(invId);
      if (inv == null || inv.getStatus() != Invitation.Status.PENDING) {
        throw new IllegalArgumentException("No pending invitation to cancel");
      }
      if (!inv.getFromPlayerId().equals(playerId)) {
        throw new IllegalArgumentException("You are the invitee; use DECLINE instead");
      }

      inv.setStatus(Invitation.Status.CANCELLED);
      resetInvitationPlayers(inv);

      notifyPlayer(
          inv.getToPlayerId(),
          MessageType.INVITATION_CANCELLED.command() + " BY=" + safe(player.getPlayerName()));
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Set player status to AWAY. */
  public void setPlayerAway(String playerId) {
    lock.writeLock().lock();
    try {
      PlayerSession player = playersById.get(playerId);
      if (player == null) {
        throw new IllegalArgumentException("Player not found: " + playerId);
      }
      if (player.getStatus() == PlayerStatus.IN_GAME) {
        throw new IllegalArgumentException("Cannot go away while in a game");
      }
      if (player.getStatus() == PlayerStatus.WAIT_GAME) {
        // Cancel/decline any pending invitation first
        cancelPendingInvitationsFrom(playerId);
        declinePendingInvitationsTo(playerId);
      }
      player.setStatus(PlayerStatus.AWAY);
      player.setPendingInvitationId(null);
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Set player status back to IDLE. */
  public void setPlayerBack(String playerId) {
    lock.writeLock().lock();
    try {
      PlayerSession player = playersById.get(playerId);
      if (player == null) {
        throw new IllegalArgumentException("Player not found: " + playerId);
      }
      if (player.getStatus() != PlayerStatus.AWAY) {
        throw new IllegalArgumentException("You are not away");
      }
      player.setStatus(PlayerStatus.IDLE);
    } finally {
      lock.writeLock().unlock();
    }
  }

  /** Check and expire timed-out invitations. Called periodically. */
  public void expireTimedOutInvitations() {
    lock.writeLock().lock();
    try {
      for (Invitation inv : invitationsById.values()) {
        if (inv.getStatus() == Invitation.Status.PENDING && inv.isExpired()) {
          expireInvitation(inv);
        }
      }
    } finally {
      lock.writeLock().unlock();
    }
  }

  private void expireInvitation(Invitation inv) {
    inv.setStatus(Invitation.Status.EXPIRED);
    resetInvitationPlayers(inv);
    notifyPlayer(inv.getFromPlayerId(), MessageType.INVITATION_EXPIRED.command());
    notifyPlayer(inv.getToPlayerId(), MessageType.INVITATION_EXPIRED.command());
  }

  private void resetInvitationPlayers(Invitation inv) {
    PlayerSession from = playersById.get(inv.getFromPlayerId());
    if (from != null && inv.getInvitationId().equals(from.getPendingInvitationId())) {
      from.setStatus(PlayerStatus.IDLE);
      from.setPendingInvitationId(null);
    }
    PlayerSession to = playersById.get(inv.getToPlayerId());
    if (to != null && inv.getInvitationId().equals(to.getPendingInvitationId())) {
      to.setStatus(PlayerStatus.IDLE);
      to.setPendingInvitationId(null);
    }
  }

  private void cancelPendingInvitationsFrom(String playerId) {
    for (Invitation inv : invitationsById.values()) {
      if (inv.getStatus() == Invitation.Status.PENDING && inv.getFromPlayerId().equals(playerId)) {
        inv.setStatus(Invitation.Status.CANCELLED);
        resetInvitationPlayers(inv);
        notifyPlayer(inv.getToPlayerId(), MessageType.INVITATION_CANCELLED.command());
      }
    }
  }

  private void declinePendingInvitationsTo(String playerId) {
    for (Invitation inv : invitationsById.values()) {
      if (inv.getStatus() == Invitation.Status.PENDING && inv.getToPlayerId().equals(playerId)) {
        inv.setStatus(Invitation.Status.DECLINED);
        resetInvitationPlayers(inv);
        notifyPlayer(inv.getFromPlayerId(), MessageType.INVITATION_DECLINED.command());
      }
    }
  }

  private static String safe(String value) {
    if (value == null) {
      return "";
    }
    return value.replace(" ", "_").replace("\n", "").replace("\r", "");
  }

  public Map<String, GameSession> gamesView() {
    return Collections.unmodifiableMap(gamesById);
  }

  public Map<String, PlayerStats> scoreboardView() {
    return Collections.unmodifiableMap(scoreboardByPlayerId);
  }
}
