package fr.ubordeaux.pdp.carcassonne.net.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.controller.command.CommandException;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameSessionTest {

  private GameSession session;
  private GameConfig config;

  @BeforeEach
  void setUp() throws IOException {
    config = new GameConfig.Builder().seed(42).build();
    session = new GameSession("game-1", List.of("alice", "bob"), config);
  }

  // ── constructor / getters ─────────────────────────────────

  @Test
  void testGameIdIsSet() {
    assertEquals("game-1", session.getGameId());
  }

  @Test
  void testPlayerIdsAreUnmodifiable() {
    List<String> ids = session.getPlayerIds();
    assertEquals(2, ids.size());
    assertTrue(ids.contains("alice"));
    assertTrue(ids.contains("bob"));
    assertThrows(UnsupportedOperationException.class, () -> ids.add("charlie"));
  }

  @Test
  void testCreatedAtMsIsRecent() {
    long now = System.currentTimeMillis();
    assertTrue(session.getCreatedAtMs() <= now);
    assertTrue(session.getCreatedAtMs() > now - 5000);
  }

  @Test
  void testInitialStatusIsWaiting() {
    assertEquals(GameSessionStatus.WAITING, session.getStatus());
  }

  @Test
  void testSetStatus() {
    session.setStatus(GameSessionStatus.IN_PROGRESS);
    assertEquals(GameSessionStatus.IN_PROGRESS, session.getStatus());
  }

  @Test
  void testGetContextNotNull() {
    assertNotNull(session.getContext());
  }

  @Test
  void testGetGameSeed() {
    // seed should match what the engine produced
    assertTrue(session.getGameSeed() != 0 || config.getSeed() == 0);
  }

  @Test
  void testGetDeckPath() {
    assertEquals(config.getPathOfDeck(), session.getDeckPath());
  }

  @Test
  void testGetShuffleAlgo() {
    assertEquals(config.getShuffleAlgorithm(), session.getShuffleAlgo());
  }

  @Test
  void testRiverMode() {
    assertFalse(session.isRiverMode()); // default config has river off
  }

  @Test
  void testBlitzMode() {
    assertFalse(session.isBlitzMode()); // default config has blitz off
  }

  @Test
  void testContestMode() {
    assertFalse(session.isContestMode());
  }

  // ── executeMove validation ────────────────────────────────

  @Test
  void testExecuteMoveThrowsWhenFinished() {
    session.setStatus(GameSessionStatus.FINISHED);
    CommandException ex =
        assertThrows(CommandException.class, () -> session.executeMove("alice", "draw"));
    assertTrue(ex.getMessage().contains("not active"));
  }

  @Test
  void testExecuteMoveThrowsWhenCancelled() {
    session.setStatus(GameSessionStatus.CANCELLED);
    assertThrows(CommandException.class, () -> session.executeMove("alice", "draw"));
  }

  @Test
  void testExecuteMoveThrowsForNullPlayerId() {
    assertThrows(CommandException.class, () -> session.executeMove(null, "draw"));
  }

  @Test
  void testExecuteMoveThrowsForBlankPlayerId() {
    assertThrows(CommandException.class, () -> session.executeMove("  ", "draw"));
  }

  @Test
  void testExecuteMoveThrowsForEmptyCommand() {
    assertThrows(CommandException.class, () -> session.executeMove("alice", ""));
  }

  @Test
  void testExecuteMoveThrowsForNullCommand() {
    assertThrows(CommandException.class, () -> session.executeMove("alice", null));
  }

  @Test
  void testExecuteMoveNotYourTurn() {
    // The first player is "Player-alice" or "Player-bob"
    // Try to play as the other player — should get NOT_YOUR_TURN
    String firstPlayer =
        session.getContext().getEngine().whoseTurn().getUserName().replace("Player-", "");
    String otherPlayer = firstPlayer.equals("alice") ? "bob" : "alice";

    CommandException ex =
        assertThrows(CommandException.class, () -> session.executeMove(otherPlayer, "draw"));
    assertTrue(ex.getMessage().contains("NOT_YOUR_TURN"));
  }

  @Test
  void testExecuteMoveTransitionsFromWaitingToInProgress() throws CommandException {
    // Execute a valid draw command as the current player
    String firstPlayer =
        session.getContext().getEngine().whoseTurn().getUserName().replace("Player-", "");
    assertEquals(GameSessionStatus.WAITING, session.getStatus());
    session.executeMove(firstPlayer, "draw");
    assertEquals(GameSessionStatus.IN_PROGRESS, session.getStatus());
  }

  // ── drainOutputLines ──────────────────────────────────────

  @Test
  void testDrainOutputLinesInitiallyEmpty() {
    List<String> lines = session.drainOutputLines();
    assertTrue(lines.isEmpty());
  }

  @Test
  void testDrainOutputLinesAfterMove() throws CommandException {
    String firstPlayer =
        session.getContext().getEngine().whoseTurn().getUserName().replace("Player-", "");
    session.executeMove(firstPlayer, "draw");
    List<String> lines = session.drainOutputLines();
    assertFalse(lines.isEmpty()); // draw should produce output
  }

  @Test
  void testDrainClearsBuffer() throws CommandException {
    String firstPlayer =
        session.getContext().getEngine().whoseTurn().getUserName().replace("Player-", "");
    session.executeMove(firstPlayer, "draw");
    session.drainOutputLines(); // first drain
    List<String> second = session.drainOutputLines(); // second drain
    assertTrue(second.isEmpty());
  }

  @Test
  void testGetBlitzTimeMinutes() {
    assertEquals(config.getBlitzTimeMinutes(), session.getBlitzTimeMinutes());
  }
}
