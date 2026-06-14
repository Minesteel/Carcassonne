package fr.ubordeaux.pdp.carcassonne.model;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Per-player countdown timer used in blitz mode. */
public class PlayerTimer {
  private final AtomicLong remainingTimeMs;
  private long turnStartTime;
  private boolean running = false;
  private final Runnable onTimeout;

  private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
  private ScheduledFuture<?> timeoutTask;

  public PlayerTimer(long initialTimeMs, Runnable onTimeout) {
    this.remainingTimeMs = new AtomicLong(initialTimeMs);
    this.onTimeout = onTimeout;
  }

  /** Called when it is this player's turn. */
  public synchronized void startTurn() {
    if (remainingTimeMs.get() <= 0) {
      return;
    }
    running = true;
    turnStartTime = System.currentTimeMillis();

    // Planifie le timeout exactement quand le temps restant expire
    timeoutTask = scheduler.schedule(
        () -> {
          remainingTimeMs.set(0);
          running = false;
          onTimeout.run();
        },
        remainingTimeMs.get(),
        TimeUnit.MILLISECONDS);
  }

  /** Called when the player ends their turn. */
  public synchronized void stopTurn() {
    if (!running) {
      return;
    }
    running = false;

    if (timeoutTask != null) {
      timeoutTask.cancel(false);
    }

    long elapsed = System.currentTimeMillis() - turnStartTime;
    remainingTimeMs.addAndGet(-elapsed);
  }

  /** Returns the remaining time in milliseconds. */
  public long getRemainingMs() {
    if (running) {
      long elapsed = System.currentTimeMillis() - turnStartTime;
      return Math.max(0, remainingTimeMs.get() - elapsed);
    }
    return remainingTimeMs.get();
  }

  public boolean isEliminated() {
    return remainingTimeMs.get() <= 0;
  }

  public void shutdown() {
    scheduler.shutdownNow();
  }
}
