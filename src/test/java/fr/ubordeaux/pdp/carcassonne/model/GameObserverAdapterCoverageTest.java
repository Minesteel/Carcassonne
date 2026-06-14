package fr.ubordeaux.pdp.carcassonne.model;

import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class GameObserverAdapterCoverageTest {

  @Test
  void allDefaultMethodsAreNoOps() {
    GameObserverAdapter adapter = new GameObserverAdapter() {
    };

    // Call all default methods - they should be no-ops and not throw
    adapter.onGameStarted(null, null);
    adapter.onGameEnded(null);
    adapter.onTileDrawn(null, null);
    adapter.onTilePlaced(null, null, null);
    adapter.onMeeplePlaced(null, null);
    adapter.onMeepleSkipped(null);
    adapter.onScoreUpdated(null, 0);
    adapter.onUndoPerformed();
    adapter.onRedoPerformed();
    adapter.onPlayerTimedOut(null);
    adapter.update(null);
  }
}
