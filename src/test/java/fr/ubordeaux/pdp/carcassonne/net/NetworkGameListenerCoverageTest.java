package fr.ubordeaux.pdp.carcassonne.net;

import java.util.List;
import org.junit.jupiter.api.Test;

@SuppressWarnings({ "checkstyle:MissingJavadocType", "checkstyle:MagicNumber" })
class NetworkGameListenerCoverageTest {

  @Test
  void defaultMethodsAreNoOps() {
    // Create a minimal implementation of the required methods only
    NetworkGameListener listener = new NetworkGameListener() {
      @Override
      public void onGameStart(
          String gameId,
          int seed,
          String deckPath,
          String shuffleAlgo,
          List<String> playerNames,
          int myPlayerIndex,
          boolean riverMode,
          boolean blitzMode,
          int blitzTimeMinutes,
          boolean contestMode) {
      }

      @Override
      public void onOpponentMove(String command) {
      }

      @Override
      public void onGameOver() {
      }
    };

    // Call all default methods — they should do nothing and not throw
    listener.onInvitationReceived("Alice", "id1", 60);
    listener.onInvitationAccepted();
    listener.onInvitationDeclined("Bob");
    listener.onInvitationCancelled("Bob");
    listener.onInvitationExpired();
    listener.onPlayerLeft("Charlie");
  }
}
