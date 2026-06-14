package fr.ubordeaux.pdp.carcassonne.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Manages per-player countdown timers for blitz mode. */
public class BlitzClock {
  private final Map<IPlayer, PlayerTimer> timers = new LinkedHashMap<>();
  private IPlayer activePlayer;

  /** Creates a blitz clock with the given time per player. */
  public BlitzClock(
      ArrayList<IPlayer> players, long timePerPlayerMs, Consumer<IPlayer> onPlayerTimeout) {
    for (IPlayer player : players) {
      timers.put(player, new PlayerTimer(timePerPlayerMs, () -> onPlayerTimeout.accept(player)));
    }
  }

  /** Switches the active timer to the given player. */
  public void switchTo(IPlayer next) {
    if (activePlayer != null) {
      if (activePlayer.equals(next)) {
        return;
      }
      timers.get(activePlayer).stopTurn();
    }
    activePlayer = next;
    timers.get(next).startTurn();
  }

  public long getRemainingMs(IPlayer player) {
    return timers.get(player).getRemainingMs();
  }

  public boolean isEliminated(IPlayer player) {
    return timers.get(player).isEliminated();
  }

  public void shutdown() {
    timers.values().forEach(PlayerTimer::shutdown);
  }
}
