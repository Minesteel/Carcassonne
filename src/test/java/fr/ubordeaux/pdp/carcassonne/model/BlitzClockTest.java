package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class BlitzClockTest {

  private BlitzClock clock;
  private IPlayer player1;
  private IPlayer player2;

  @BeforeEach
  void setUp() {
    player1 = new Player("Alice", 0);
    player2 = new Player("Bob", 1);
    ArrayList<IPlayer> players = new ArrayList<>(List.of(player1, player2));
    clock = new BlitzClock(players, 10_000, p -> {});
  }

  @AfterEach
  void tearDown() {
    if (clock != null) {
      clock.shutdown();
    }
  }

  @Test
  void testInitialRemainingTime() {
    assertTrue(clock.getRemainingMs(player1) >= 9_900);
    assertTrue(clock.getRemainingMs(player2) >= 9_900);
  }

  @Test
  void testNotEliminatedInitially() {
    assertFalse(clock.isEliminated(player1));
    assertFalse(clock.isEliminated(player2));
  }

  @Test
  void testSwitchToStartsTimer() throws InterruptedException {
    clock.switchTo(player1);
    Thread.sleep(100);
    clock.switchTo(player2);
    assertTrue(clock.getRemainingMs(player1) < 10_000, "Player1 time should decrease");
  }

  @Test
  void testSwitchToSamePlayerIsNoOp() throws InterruptedException {
    clock.switchTo(player1);
    Thread.sleep(50);
    long before = clock.getRemainingMs(player1);
    clock.switchTo(player1); // same player — should not reset
    long after = clock.getRemainingMs(player1);
    // Time should continue decreasing or stay approximately the same
    assertTrue(after <= before + 50);
  }

  @Test
  void testSwitchStopsPreviousPlayer() throws InterruptedException {
    clock.switchTo(player1);
    Thread.sleep(100);
    clock.switchTo(player2);
    long p1TimeAfterSwitch = clock.getRemainingMs(player1);
    Thread.sleep(100);
    long p1TimeLater = clock.getRemainingMs(player1);
    // Player1's timer is stopped, so time should not decrease further
    assertTrue(Math.abs(p1TimeAfterSwitch - p1TimeLater) < 50, "Stopped timer should not decrease");
  }

  @Test
  void testTimeoutEliminatesPlayer() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<IPlayer> eliminated = new AtomicReference<>();
    ArrayList<IPlayer> players = new ArrayList<>(List.of(player1, player2));
    BlitzClock shortClock =
        new BlitzClock(
            players,
            100,
            p -> {
              eliminated.set(p);
              latch.countDown();
            });
    try {
      shortClock.switchTo(player1);
      assertTrue(latch.await(2, TimeUnit.SECONDS));
      assertTrue(shortClock.isEliminated(player1));
      assertFalse(shortClock.isEliminated(player2));
    } finally {
      shortClock.shutdown();
    }
  }

  @Test
  void testShutdownStopsAll() {
    clock.switchTo(player1);
    clock.shutdown();
    // After shutdown, getRemainingMs should still return a value (no exception)
    assertTrue(clock.getRemainingMs(player1) >= 0);
  }
}
