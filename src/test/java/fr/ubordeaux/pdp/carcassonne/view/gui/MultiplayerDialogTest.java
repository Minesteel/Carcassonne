package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class MultiplayerDialogTest {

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

  @Test
  void testConstruction() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            NetworkService ns = new NetworkService();
            MultiplayerDialog dialog = new MultiplayerDialog(null, ns);
            assertNotNull(dialog);
            dialog.close();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testStatusLabelInitialState() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            NetworkService ns = new NetworkService();
            MultiplayerDialog dialog = new MultiplayerDialog(null, ns);
            Field statusField = MultiplayerDialog.class.getDeclaredField("statusLabel");
            statusField.setAccessible(true);
            Label statusLabel = (Label) statusField.get(dialog);
            assertNotNull(statusLabel);
            assertTrue(statusLabel.getText().contains("Offline"));

            Field hostField = MultiplayerDialog.class.getDeclaredField("hostAddressLabel");
            hostField.setAccessible(true);
            Label hostAddressLabel = (Label) hostField.get(dialog);
            assertNotNull(hostAddressLabel);
            // buildHostAddressText() returns "Local address: ..." or "Local address: unavailable"
            // when no server is running. Both start with "Local address".
            assertTrue(
                hostAddressLabel.getText().contains("Local address")
                    || hostAddressLabel.getText().contains("localhost"));
            dialog.close();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleHostViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            NetworkService ns = new NetworkService();
            MultiplayerDialog dialog = new MultiplayerDialog(null, ns);
            Method m = MultiplayerDialog.class.getDeclaredMethod("handleHost");
            m.setAccessible(true);
            try {
              m.invoke(dialog);
            } catch (Exception e) {
              // May fail due to port binding
            }
            // Cleanup
            try {
              ns.stopServer();
            } catch (Exception e) {
              // ignore
            }
            dialog.close();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleStopViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            NetworkService ns = new NetworkService();
            MultiplayerDialog dialog = new MultiplayerDialog(null, ns);
            Method m = MultiplayerDialog.class.getDeclaredMethod("handleStop");
            m.setAccessible(true);
            try {
              m.invoke(dialog);
            } catch (Exception e) {
              // Expected - no server running
            }
            dialog.close();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }

  @Test
  void testHandleDisconnectViaReflection() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            NetworkService ns = new NetworkService();
            MultiplayerDialog dialog = new MultiplayerDialog(null, ns);
            Method m = MultiplayerDialog.class.getDeclaredMethod("handleDisconnect");
            m.setAccessible(true);
            try {
              m.invoke(dialog);
            } catch (Exception e) {
              // Expected - not connected
            }
            dialog.close();
          } catch (Throwable t) {
            err.set(t);
          } finally {
            latch.countDown();
          }
        });
    latch.await(10, TimeUnit.SECONDS);
    if (err.get() != null) {
      throw new RuntimeException(err.get());
    }
  }
}
