package fr.ubordeaux.pdp.carcassonne.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

@SuppressWarnings({"checkstyle:MissingJavadocType", "checkstyle:MagicNumber"})
class KeyboardShortcutManagerExtendedTest {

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

  private static Method getParseShortcut() throws Exception {
    Method m = KeyboardShortcutManager.class.getDeclaredMethod("parseShortcut", String.class);
    m.setAccessible(true);
    return m;
  }

  private static Method getFormatShortcut() throws Exception {
    Method m =
        KeyboardShortcutManager.class.getDeclaredMethod("formatShortcut", KeyCodeCombination.class);
    m.setAccessible(true);
    return m;
  }

  private static Method getParseModifier() throws Exception {
    Method m = KeyboardShortcutManager.class.getDeclaredMethod("parseModifier", String.class);
    m.setAccessible(true);
    return m;
  }

  @Test
  void testParseShortcutCtrlN() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(mgr, "CTRL+N");
    assertNotNull(result);
    assertEquals(KeyCode.N, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getControl());
  }

  @Test
  void testParseShortcutCtrlShiftS() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseShortcut();
    KeyCodeCombination result = (KeyCodeCombination) m.invoke(mgr, "CTRL+SHIFT+S");
    assertNotNull(result);
    assertEquals(KeyCode.S, result.getCode());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getControl());
    assertEquals(KeyCombination.ModifierValue.DOWN, result.getShift());
  }

  @Test
  void testParseModifierCtrl() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseModifier();
    Object result = m.invoke(mgr, "CTRL");
    assertEquals(KeyCombination.CONTROL_DOWN, result);
  }

  @Test
  void testParseModifierShift() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseModifier();
    assertEquals(KeyCombination.SHIFT_DOWN, m.invoke(mgr, "SHIFT"));
  }

  @Test
  void testParseModifierAlt() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseModifier();
    assertEquals(KeyCombination.ALT_DOWN, m.invoke(mgr, "ALT"));
  }

  @Test
  void testParseModifierMeta() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseModifier();
    assertEquals(KeyCombination.META_DOWN, m.invoke(mgr, "META"));
  }

  @Test
  void testParseModifierUnknown() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getParseModifier();
    assertNull(m.invoke(mgr, "UNKNOWN"));
  }

  @Test
  void testFormatShortcutCtrlN() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getFormatShortcut();
    KeyCodeCombination combo = new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN);
    String result = (String) m.invoke(mgr, combo);
    assertEquals("CTRL+N", result);
  }

  @Test
  void testFormatShortcutCtrlShiftS() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method m = getFormatShortcut();
    KeyCodeCombination combo =
        new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN);
    String result = (String) m.invoke(mgr, combo);
    assertTrue(result.contains("CTRL+"));
    assertTrue(result.contains("SHIFT+"));
    assertTrue(result.contains("S"));
  }

  @Test
  void testRoundtripParseFormat() throws Exception {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Method parse = getParseShortcut();
    Method format = getFormatShortcut();
    String original = "CTRL+N";
    KeyCodeCombination parsed = (KeyCodeCombination) parse.invoke(mgr, original);
    String formatted = (String) format.invoke(mgr, parsed);
    assertEquals(original, formatted);
  }

  @Test
  void testGetShortcutUnknownAction() {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    assertNull(mgr.getShortcut("nonexistentAction"));
  }

  @Test
  void testGetAllShortcutsSize() {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    Map<String, KeyCodeCombination> all = mgr.getAllShortcuts();
    assertTrue(all.size() >= 11);
  }

  @Test
  void testSetAndGetShortcut() {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    KeyCodeCombination custom = new KeyCodeCombination(KeyCode.F1, KeyCombination.ALT_DOWN);
    mgr.setShortcut("newGame", custom);
    assertEquals(custom, mgr.getShortcut("newGame"));
    // Reset
    mgr.resetToDefaults();
  }

  @Test
  void testResetToDefaults() {
    KeyboardShortcutManager mgr = new KeyboardShortcutManager();
    KeyCodeCombination custom = new KeyCodeCombination(KeyCode.F2);
    mgr.setShortcut("quit", custom);
    mgr.resetToDefaults();
    KeyCodeCombination quit = mgr.getShortcut("quit");
    assertEquals(KeyCode.Q, quit.getCode());
  }
}
