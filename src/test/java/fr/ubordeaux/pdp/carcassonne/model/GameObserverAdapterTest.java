package fr.ubordeaux.pdp.carcassonne.model;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class GameObserverAdapterTest {

  private static class TestObserver extends GameObserverAdapter {
    @Override
    public void update(ISubject subject) {
      // no-op
    }
  }

  @Test
  void testAllCallbacksAreNoOp() {
    TestObserver obs = new TestObserver();
    assertNotNull(obs);

    // All methods are no-op and should not throw
    obs.onGameStarted(null, null);
    obs.onTileDrawn(null, null);
    obs.onTilePlaced(null, null, null);
    obs.onMeeplePlaced(null, null);
    obs.onMeepleSkipped(null);
    obs.onTurnAdvanced(null);
    obs.onScoreUpdated(null, 0);
    obs.onGameEnded(null);
    obs.onUndoPerformed();
    obs.onRedoPerformed();
    obs.onError(null);
  }

  @Test
  void testSubclassOverride() {
    boolean[] called = {false};
    GameObserverAdapter obs =
        new GameObserverAdapter() {
          @Override
          public void update(ISubject subject) {
            // no-op
          }

          @Override
          public void onGameStarted(List<IPlayer> players, ITile tile) {
            called[0] = true;
          }
        };
    obs.onGameStarted(List.of(), null);
    assertTrue(called[0]);
  }
}
