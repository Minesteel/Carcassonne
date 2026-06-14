package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class ConfigurationDialogTest {

  private ConfigurationDialog dialog;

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

  @BeforeEach
  void setUp() throws Exception {
    CountDownLatch latch = new CountDownLatch(1);
    AtomicReference<ConfigurationDialog> ref = new AtomicReference<>();
    AtomicReference<Throwable> err = new AtomicReference<>();
    Platform.runLater(
        () -> {
          try {
            ref.set(new ConfigurationDialog(null, new KeyboardShortcutManager()));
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
    dialog = ref.get();
  }

  private static Method getParseShortcut() throws Exception {
    Method m = ConfigurationDialog.class.getDeclaredMethod("parseShortcut", String.class);
    m.setAccessible(true);
    return m;
  }

  private static Method getFormatShortcut() throws Exception {
    Method m =
        ConfigurationDialog.class.getDeclaredMethod("formatShortcut", KeyCodeCombination.class);
    m.setAccessible(true);
    return m;
  }

  @Test
  void testParseShortcutCtrlN() throws Exception {
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(dialog, "CTRL+N");
    assertNotNull(result);
    assertEquals(KeyCode.N, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getControl());
  }

  @Test
  void testParseShortcutShiftS() throws Exception {
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(dialog, "SHIFT+S");
    assertNotNull(result);
    assertEquals(KeyCode.S, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getShift());
  }

  @Test
  void testParseShortcutAltF4() throws Exception {
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(dialog, "ALT+F4");
    assertNotNull(result);
    assertEquals(KeyCode.F4, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getAlt());
  }

  @Test
  void testParseShortcutMetaQ() throws Exception {
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(dialog, "META+Q");
    assertNotNull(result);
    assertEquals(KeyCode.Q, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getMeta());
  }

  @Test
  void testParseShortcutCtrlShiftS() throws Exception {
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(dialog, "CTRL+SHIFT+S");
    assertNotNull(result);
    assertEquals(KeyCode.S, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getControl());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getShift());
  }

  @Test
  void testFormatShortcutCtrlN() throws Exception {
    Method m = getFormatShortcut();
    KeyCodeCombination combo = new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN);
    String result = (String) m.invoke(dialog, combo);
    assertEquals("Ctrl+N", result);
  }

  @Test
  void testFormatShortcutShiftS() throws Exception {
    Method m = getFormatShortcut();
    KeyCodeCombination combo = new KeyCodeCombination(KeyCode.S, KeyCombination.SHIFT_DOWN);
    String result = (String) m.invoke(dialog, combo);
    assertEquals("Shift+S", result);
  }

  @Test
  void testFormatShortcutAltMeta() throws Exception {
    Method m = getFormatShortcut();
    KeyCodeCombination combo =
        new KeyCodeCombination(KeyCode.X, KeyCombination.ALT_DOWN, KeyCombination.META_DOWN);
    String result = (String) m.invoke(dialog, combo);
    assertTrue(result.contains("Alt+"));
    assertTrue(result.contains("Meta+"));
    assertTrue(result.contains("X"));
  }

  @Test
  void testRoundtripParseFormat() throws Exception {
    Method parse = getParseShortcut();
    Method format = getFormatShortcut();
    String original = "CTRL+N";
    KeyCodeCombination parsed = (KeyCodeCombination) parse.invoke(dialog, original);
    String formatted = (String) format.invoke(dialog, parsed);
    assertEquals("Ctrl+N", formatted);
  }

  @Test
  void testParseShortcutInvalidModifier() throws Exception {
    Method m = getParseShortcut();
    try {
      m.invoke(dialog, "INVALID+N");
      assertTrue(false, "Should have thrown");
    } catch (java.lang.reflect.InvocationTargetException e) {
      assertTrue(e.getCause() instanceof IllegalArgumentException);
    }
  }
}
