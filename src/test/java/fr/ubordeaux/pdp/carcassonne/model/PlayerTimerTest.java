package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class PlayerTimerTest {

  private PlayerTimer timer;

  @AfterEach
  void tearDown() {
    if (timer != null) {
      timer.shutdown();
    }
  }

  @Test
  void testInitialRemainingTime() {
    timer = new PlayerTimer(10_000, () -> {});
    assertTrue(timer.getRemainingMs() >= 9_900);
  }

  @Test
  void testNotEliminatedInitially() {
    timer = new PlayerTimer(10_000, () -> {});
    assertFalse(timer.isEliminated());
  }

  @Test
  void testStartAndStopReducesTime() throws InterruptedException {
    timer = new PlayerTimer(10_000, () -> {});
    timer.startTurn();
    Thread.sleep(100);
    timer.stopTurn();
    long remaining = timer.getRemainingMs();
    assertTrue(remaining < 10_000, "Time should have decreased after start/stop");
    assertTrue(remaining > 9_000, "Should not have lost more than 1s");
  }

  @Test
  void testStopTurnWithoutStartIsNoOp() {
    timer = new PlayerTimer(5_000, () -> {});
    timer.stopTurn(); // should not throw
    assertTrue(timer.getRemainingMs() >= 4_900);
  }

  @Test
  void testStartTurnWhenAlreadyEliminatedIsNoOp() {
    timer = new PlayerTimer(0, () -> {});
    timer.startTurn(); // should not throw, time is already 0
    assertTrue(timer.isEliminated());
  }

  @Test
  void testGetRemainingMsWhileRunning() throws InterruptedException {
    timer = new PlayerTimer(10_000, () -> {});
    timer.startTurn();
    Thread.sleep(50);
    long live = timer.getRemainingMs();
    assertTrue(live < 10_000 && live >= 0);
    timer.stopTurn();
  }

  @Test
  void testTimeoutCallbackIsCalled() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicBoolean called = new AtomicBoolean(false);
    timer =
        new PlayerTimer(
            100,
            () -> {
              called.set(true);
              latch.countDown();
            });
    timer.startTurn();
    assertTrue(latch.await(2, TimeUnit.SECONDS), "Timeout callback should fire");
    assertTrue(called.get());
  }

  @Test
  void testEliminatedAfterTimeout() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    timer = new PlayerTimer(50, latch::countDown);
    timer.startTurn();
    latch.await(2, TimeUnit.SECONDS);
    assertTrue(timer.isEliminated());
  }
}
