package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.NetworkGameListener;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerSession;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStatus;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Coverage tests for multiplayer GUI components. Uses Platform.startup() to initialise the JavaFX
 * toolkit and runs all GUI code on the FX Application Thread.
 */
@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MultiplayerGuiCoverageTest {

  @BeforeAll
  @SuppressWarnings("unused")
  static void initToolkit() throws InterruptedException {
    CountDownLatch latch = new CountDownLatch(1);
    try {
      Platform.startup(latch::countDown);
      latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException e) {
      // Toolkit already initialized
    }
  }

  /** Runs the given action on the JavaFX Application Thread and waits for completion. */
  private static void runOnFx(ThrowingRunnable action) throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    Throwable[] error = new Throwable[1];
    Platform.runLater(
        () -> {
          try {
            action.run();
          } catch (Throwable t) {
            error[0] = t;
          } finally {
            latch.countDown();
          }
        });
    assertTrue(latch.await(30, TimeUnit.SECONDS), "FX task timed out");
    if (error[0] != null) {
      throw new RuntimeException(error[0]);
    }
  }

  @FunctionalInterface
  private interface ThrowingRunnable {
    void run() throws Exception;
  }

  // ════════════════════════════════════════════════════════════════════════════
  // LobbyServerPanel
  // ════════════════════════════════════════════════════════════════════════════

  @Test
  void testLobbyServerPanelConstructionAndAccessors() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          assertNotNull(panel.getScrollPane());
          assertNotNull(panel.getStartBtn());
          assertNotNull(panel.getStopBtn());
          assertNotNull(panel.getNewGameBtn());
          assertFalse(panel.isServerRunning());
          assertFalse(panel.isRiverMode());
          assertFalse(panel.isBlitzMode());
          assertFalse(panel.isContestMode());
          assertEquals(5, panel.getBlitzMinutes());
          assertNotNull(panel.getPseudoName());
          assertNotNull(panel.getDeckPath());
          assertTrue(panel.getPort() > 0);

          panel.setServerRunning(true);
          assertTrue(panel.isServerRunning());
          panel.setServerRunning(false);
        });
  }

  @Test
  void testLobbyServerPanelRefreshStatusRunning() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          panel.refreshStatus(new ServerStatusState(true, 12345, 3, 1), true);
          assertTrue(panel.isServerRunning());
        });
  }

  @Test
  void testLobbyServerPanelRefreshStatusConnectedRemote() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          panel.refreshStatus(new ServerStatusState(false, 12345, 0, 0), true);
        });
  }

  @Test
  void testLobbyServerPanelRefreshStatusOffline() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          panel.refreshStatus(new ServerStatusState(false, 12345, 0, 0), false);
        });
  }

  @Test
  void testLobbyServerPanelRefreshStatusBlitzEnabled() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          // Enable blitz mode checkbox so the blitzMinSpinner enable/disable logic is exercised
          Field blitzBox = LobbyServerPanel.class.getDeclaredField("blitzBox");
          blitzBox.setAccessible(true);
          ((javafx.scene.control.CheckBox) blitzBox.get(panel)).setSelected(true);

          panel.refreshStatus(new ServerStatusState(true, 8080, 1, 0), true);
        });
  }

  @Test
  void testLobbyServerPanelRefreshScoreboardNull() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          panel.refreshScoreboard(null);
        });
  }

  @Test
  void testLobbyServerPanelRefreshScoreboardEmpty() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          panel.refreshScoreboard(new ServerStateManager());
        });
  }

  @Test
  void testLobbyServerPanelRefreshScoreboardWithPlayers() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          ServerStateManager state = new ServerStateManager();
          state.registerPlayer("Alice");
          state.registerPlayer("Bob");
          panel.refreshScoreboard(state);
        });
  }

  @Test
  void testLobbyServerPanelGetDeckPathMini() throws Exception {
    runOnFx(
        () -> {
          LobbyServerPanel panel = new LobbyServerPanel();
          Field deckBox = LobbyServerPanel.class.getDeclaredField("deckBox");
          deckBox.setAccessible(true);
          @SuppressWarnings("unchecked")
          javafx.scene.control.ComboBox<String> box =
              (javafx.scene.control.ComboBox<String>) deckBox.get(panel);
          box.setValue("Mini deck (test)");
          assertEquals("json/mini_deck.json", panel.getDeckPath());
        });
  }

  // ════════════════════════════════════════════════════════════════════════════
  // InvitationPane
  // ════════════════════════════════════════════════════════════════════════════

  @Test
  void testInvitationPaneConstruction() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          assertNotNull(pane);
        });
  }

  @Test
  void testInvitationPaneOnInvitationReceived() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          pane.onInvitationReceived("Alice", "p1", 30);
        });
  }

  @Test
  void testInvitationPaneOnInvitationAccepted() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          pane.onInvitationAccepted();
        });
  }

  @Test
  void testInvitationPaneOnInvitationDeclined() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          pane.onInvitationDeclined("Bob");
          pane.onInvitationDeclined(null);
          pane.onInvitationDeclined("");
        });
  }

  @Test
  void testInvitationPaneOnInvitationCancelled() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          pane.onInvitationCancelled("Charlie");
          pane.onInvitationCancelled(null);
        });
  }

  @Test
  void testInvitationPaneOnInvitationExpired() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);
          pane.onInvitationExpired();
        });
  }

  @Test
  void testInvitationPaneResolvePlayerNameFromState() throws Exception {
    runOnFx(
        () -> {
          ServerStateManager state = new ServerStateManager();
          PlayerSession alice = state.registerPlayer("Alice");
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> state, () -> null);

          Method resolve =
              InvitationPane.class.getDeclaredMethod("resolvePlayerName", String.class);
          resolve.setAccessible(true);
          String name = (String) resolve.invoke(pane, alice.getPlayerId());
          assertEquals("Alice", name);
        });
  }

  @Test
  void testInvitationPaneResolvePlayerNameFromCache() throws Exception {
    runOnFx(
        () -> {
          List<String[]> cached = new ArrayList<>();
          cached.add(new String[] {"x1", "Bob", "IDLE"});
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> cached);

          Method resolve =
              InvitationPane.class.getDeclaredMethod("resolvePlayerName", String.class);
          resolve.setAccessible(true);
          String name = (String) resolve.invoke(pane, "x1");
          assertEquals("Bob", name);
        });
  }

  @Test
  void testInvitationPaneResolvePlayerNameFallback() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          InvitationPane pane = new InvitationPane(service, () -> null, () -> null);

          Method resolve =
              InvitationPane.class.getDeclaredMethod("resolvePlayerName", String.class);
          resolve.setAccessible(true);
          String name = (String) resolve.invoke(pane, "unknown-id");
          assertEquals("unknown-id", name);
        });
  }

  // ════════════════════════════════════════════════════════════════════════════
  // MultiplayerDialog
  // ════════════════════════════════════════════════════════════════════════════

  @Test
  void testMultiplayerDialogConstruction() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerDialog dialog = new MultiplayerDialog(null, service);
          assertNotNull(dialog);
        });
  }

  @Test
  void testMultiplayerDialogRefreshStatusServerRunning() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerDialog dialog = new MultiplayerDialog(null, service);

          // Set serverRunning = true via reflection
          Field serverRunningField = MultiplayerDialog.class.getDeclaredField("serverRunning");
          serverRunningField.setAccessible(true);
          serverRunningField.set(dialog, true);

          Method refreshStatus = MultiplayerDialog.class.getDeclaredMethod("refreshStatus");
          refreshStatus.setAccessible(true);
          refreshStatus.invoke(dialog);

          Method buildAddr = MultiplayerDialog.class.getDeclaredMethod("buildHostAddressText");
          buildAddr.setAccessible(true);
          String addr = (String) buildAddr.invoke(dialog);
          assertNotNull(addr);
          assertTrue(addr.contains("localhost"));
        });
  }

  @Test
  void testMultiplayerDialogRefreshStatusOffline() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerDialog dialog = new MultiplayerDialog(null, service);

          Method refreshStatus = MultiplayerDialog.class.getDeclaredMethod("refreshStatus");
          refreshStatus.setAccessible(true);
          refreshStatus.invoke(dialog);

          Method buildAddr = MultiplayerDialog.class.getDeclaredMethod("buildHostAddressText");
          buildAddr.setAccessible(true);
          String addr = (String) buildAddr.invoke(dialog);
          assertNotNull(addr);
        });
  }

  // ════════════════════════════════════════════════════════════════════════════
  // MultiplayerLobbyPane
  // ════════════════════════════════════════════════════════════════════════════

  @Test
  void testMultiplayerLobbyPaneConstruction() throws Exception {
    final MultiplayerLobbyPane[] holder = new MultiplayerLobbyPane[1];
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          holder[0] =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          holder[0].stopRefresh();
        });
    // Let queued Platform.runLater tasks from refreshAll() finish
    runOnFx(() -> assertNotNull(holder[0]));
  }

  @Test
  void testMultiplayerLobbyPaneRefreshAllNotConnected() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();

          // Directly call refreshAll → it queues Platform.runLater
          Method refreshAll = MultiplayerLobbyPane.class.getDeclaredMethod("refreshAll");
          refreshAll.setAccessible(true);
          refreshAll.invoke(pane);
        });
    // Let the queued task run
    runOnFx(() -> {});
  }

  @Test
  void testMultiplayerLobbyPaneBuildHostAddress() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();

          Method build = MultiplayerLobbyPane.class.getDeclaredMethod("buildHostAddressText");
          build.setAccessible(true);
          String addr = (String) build.invoke(pane);
          assertNotNull(addr);
        });
  }

  @Test
  void testMultiplayerLobbyPaneRefreshPlayersServerRunning() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          // Make the server appear as running via reflection on the embedded NetworkServer
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          // Register players in the state manager
          ServerStateManager state = service.serverState();
          PlayerSession p1 = state.registerPlayer("Alice");
          PlayerSession p2 = state.registerPlayer("Bob");

          // Set one player to AWAY for branch coverage
          Field statusField = PlayerSession.class.getDeclaredField("status");
          statusField.setAccessible(true);
          statusField.set(p2, PlayerStatus.AWAY);

          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();
        });
    // Let the queued refreshAll task run
    runOnFx(() -> {});
  }

  @Test
  void testMultiplayerLobbyPaneRefreshPlayersWithGames() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          ServerStateManager state = service.serverState();
          state.registerPlayer("Alice");
          state.registerPlayer("Bob");
          state.createGame(List.of("1", "2"));

          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();
        });
    runOnFx(() -> {});
  }

  @Test
  void testMultiplayerLobbyPaneRefreshGamesTable() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          ServerStateManager state = service.serverState();
          state.registerPlayer("Alice");
          state.registerPlayer("Bob");
          state.createGame(List.of("1", "2"));

          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();

          Method refreshGames = MultiplayerLobbyPane.class.getDeclaredMethod("refreshGamesTable");
          refreshGames.setAccessible(true);
          refreshGames.invoke(pane);
        });
  }

  @Test
  void testMultiplayerLobbyPaneRefreshPlayersTableEmpty() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          // Server running but no players registered
          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();
        });
    runOnFx(() -> {});
  }

  @Test
  void testMultiplayerLobbyPaneRefreshPlayersWithStatuses() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          ServerStateManager state = service.serverState();
          PlayerSession p1 = state.registerPlayer("Idle");
          PlayerSession p2 = state.registerPlayer("Away");
          PlayerSession p3 = state.registerPlayer("WaitGame");
          PlayerSession p4 = state.registerPlayer("InGame");

          Field statusField = PlayerSession.class.getDeclaredField("status");
          statusField.setAccessible(true);
          statusField.set(p2, PlayerStatus.AWAY);
          statusField.set(p3, PlayerStatus.WAIT_GAME);
          statusField.set(p4, PlayerStatus.IN_GAME);

          Field gameIdField = PlayerSession.class.getDeclaredField("currentGameId");
          gameIdField.setAccessible(true);
          gameIdField.set(p4, "game-1");

          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();
        });
    runOnFx(() -> {});
  }

  @Test
  void testMultiplayerLobbyPaneBuildHostAddressServerRunning() throws Exception {
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          Field serverField = NetworkService.class.getDeclaredField("server");
          serverField.setAccessible(true);
          Object server = serverField.get(service);
          Field runningField = server.getClass().getDeclaredField("running");
          runningField.setAccessible(true);
          runningField.set(server, true);

          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();

          Method build = MultiplayerLobbyPane.class.getDeclaredMethod("buildHostAddressText");
          build.setAccessible(true);
          String addr = (String) build.invoke(pane);
          assertTrue(addr.contains("localhost"));
        });
  }

  @Test
  void testRegisterGameStartListenerAndInvokeCallbacks() throws Exception {
    final NetworkGameListener[] listenerHolder = new NetworkGameListener[1];
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(service, () -> {}, (c, s) -> {}, (c, n, i, sv) -> {});
          pane.stopRefresh();

          // Call registerGameStartListener via reflection
          Method register =
              MultiplayerLobbyPane.class.getDeclaredMethod("registerGameStartListener");
          register.setAccessible(true);
          register.invoke(pane);

          // Retrieve the listener from the clientSession
          Field csField = NetworkService.class.getDeclaredField("clientSession");
          csField.setAccessible(true);
          Object cs = csField.get(service);
          Field glField = cs.getClass().getDeclaredField("gameListener");
          glField.setAccessible(true);
          listenerHolder[0] = (NetworkGameListener) glField.get(cs);
        });

    // Invoke listener callbacks on the FX thread (they call Platform.runLater internally)
    runOnFx(
        () -> {
          NetworkGameListener listener = listenerHolder[0];
          assertNotNull(listener);
          listener.onOpponentMove("TILE 1 NEIGHBOR 0 SIDE SOUTH ROTATION 0 SKIP");
          listener.onGameOver();
          listener.onInvitationReceived("Alice", "p1", 30);
          listener.onInvitationAccepted();
          listener.onInvitationDeclined("Bob");
          listener.onInvitationCancelled("Charlie");
          listener.onInvitationExpired();
        });

    // Drain FX event queue so Platform.runLater callbacks execute
    runOnFx(() -> {});
  }

  @Test
  void testRegisterGameStartListenerOnGameStart() throws Exception {
    final boolean[] gameStarted = {false};
    final NetworkGameListener[] listenerHolder = new NetworkGameListener[1];
    runOnFx(
        () -> {
          NetworkService service = new NetworkService();
          MultiplayerLobbyPane pane =
              new MultiplayerLobbyPane(
                  service,
                  () -> {},
                  (c, s) -> {},
                  (config, names, idx, svc) -> gameStarted[0] = true);
          pane.stopRefresh();

          Method register =
              MultiplayerLobbyPane.class.getDeclaredMethod("registerGameStartListener");
          register.setAccessible(true);
          register.invoke(pane);

          Field csField = NetworkService.class.getDeclaredField("clientSession");
          csField.setAccessible(true);
          Object cs = csField.get(service);
          Field glField = cs.getClass().getDeclaredField("gameListener");
          glField.setAccessible(true);
          listenerHolder[0] = (NetworkGameListener) glField.get(cs);
        });

    // Invoke onGameStart
    runOnFx(
        () -> {
          listenerHolder[0].onGameStart(
              "game-1",
              42,
              "json/basic_deck.json",
              "fisher-yates",
              List.of("Player 1", "Player 2"),
              0,
              false,
              false,
              5,
              false);
        });

    // Let the queued Platform.runLater callback (stopRefresh + onNetworkGame.start) execute
    runOnFx(() -> assertTrue(gameStarted[0]));
  }
}
