package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.util.GameLogger;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

/** Manages customizable keyboard shortcuts and persists them in a user configuration file. */
public class KeyboardShortcutManager {

  private static final String CONFIG_FILE =
      System.getProperty("user.home") + "/.carcassonne/shortcuts.properties";

  private static final Map<String, KeyCodeCombination> DEFAULT_SHORTCUTS = new HashMap<>();

  static {
    DEFAULT_SHORTCUTS.put(
        "newGame", new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put(
        "loadGame", new KeyCodeCombination(KeyCode.L, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put(
        "saveGame", new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put(
        "configuration", new KeyCodeCombination(KeyCode.COMMA, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("info", new KeyCodeCombination(KeyCode.I, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put(
        "keybinds", new KeyCodeCombination(KeyCode.K, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("quit", new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("undo", new KeyCodeCombination(KeyCode.U, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("redo", new KeyCodeCombination(KeyCode.R, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("pause", new KeyCodeCombination(KeyCode.P, KeyCombination.CONTROL_DOWN));
    DEFAULT_SHORTCUTS.put("hint", new KeyCodeCombination(KeyCode.H, KeyCombination.CONTROL_DOWN));
  }

  private Map<String, KeyCodeCombination> shortcuts;

  /** Constructs a new manager and loads shortcuts from the configuration file. */
  public KeyboardShortcutManager() {
    loadShortcuts();
  }

  /**
   * Get the keyboard shortcut for a specific action.
   *
   * @param action The action name (e.g., "newGame", "undo")
   * @return The keyboard shortcut combination
   */
  public KeyCodeCombination getShortcut(String action) {
    return shortcuts.getOrDefault(action, DEFAULT_SHORTCUTS.get(action));
  }

  /**
   * Set a custom keyboard shortcut for an action.
   *
   * @param action The action name
   * @param shortcut The new keyboard shortcut
   */
  public void setShortcut(String action, KeyCodeCombination shortcut) {
    shortcuts.put(action, shortcut);
    saveShortcuts();
  }

  /** Reset all shortcuts to defaults. */
  public void resetToDefaults() {
    shortcuts.clear();
    shortcuts.putAll(DEFAULT_SHORTCUTS);
    saveShortcuts();
  }

  /** Loads shortcuts from the configuration file. */
  private void loadShortcuts() {
    shortcuts = new HashMap<>(DEFAULT_SHORTCUTS);

    File configFile = new File(CONFIG_FILE);
    if (!configFile.exists()) {
      return;
    }

    try (InputStream input = new FileInputStream(configFile)) {
      Properties props = new Properties();
      props.load(input);

      for (String action : DEFAULT_SHORTCUTS.keySet()) {
        String shortcutStr = props.getProperty(action);
        if (shortcutStr != null) {
          try {
            KeyCodeCombination shortcut = parseShortcut(shortcutStr);
            shortcuts.put(action, shortcut);
          } catch (Exception e) {
            GameLogger.warn(
                "KeyboardShortcuts",
                "Failed to parse shortcut for " + action + ": " + e.getMessage());
          }
        }
      }
    } catch (IOException e) {
      GameLogger.warn("KeyboardShortcuts", "Failed to load keyboard shortcuts: " + e.getMessage());
    }
  }

  /** Saves shortcuts to the configuration file. */
  private void saveShortcuts() {
    File configFile = new File(CONFIG_FILE);
    configFile.getParentFile().mkdirs();

    try (OutputStream output = new FileOutputStream(configFile)) {
      Properties props = new Properties();

      for (Map.Entry<String, KeyCodeCombination> entry : shortcuts.entrySet()) {
        props.setProperty(entry.getKey(), formatShortcut(entry.getValue()));
      }

      props.store(output, "Carcassonne Keyboard Shortcuts");
    } catch (IOException e) {
      GameLogger.warn("KeyboardShortcuts", "Failed to save keyboard shortcuts: " + e.getMessage());
    }
  }

  /**
   * Parses a shortcut string into a key combination.
   *
   * @param shortcutStr the shortcut string, such as {@code CTRL+N} or {@code CTRL+SHIFT+S}
   * @return the parsed key combination
   */
  private KeyCodeCombination parseShortcut(String shortcutStr) {
    String[] parts = shortcutStr.split("\\+");
    KeyCode keyCode = KeyCode.valueOf(parts[parts.length - 1]);

    KeyCombination.Modifier[] modifiers = new KeyCombination.Modifier[parts.length - 1];
    for (int i = 0; i < parts.length - 1; i++) {
      modifiers[i] = parseModifier(parts[i]);
    }

    return new KeyCodeCombination(keyCode, modifiers);
  }

  /**
   * Maps a textual modifier name to the corresponding JavaFX modifier.
   *
   * @param modifierName the modifier token to parse
   * @return the JavaFX modifier, or {@code null} when the token is not supported
   */
  private KeyCombination.Modifier parseModifier(String modifierName) {
    return switch (modifierName) {
      case "CTRL" -> KeyCombination.CONTROL_DOWN;
      case "SHIFT" -> KeyCombination.SHIFT_DOWN;
      case "ALT" -> KeyCombination.ALT_DOWN;
      case "META" -> KeyCombination.META_DOWN;
      default -> null;
    };
  }

  /**
   * Format a KeyCodeCombination into a string representation.
   *
   * @param combination The key combination to format
   * @return String representation like "CTRL+N"
   */
  private String formatShortcut(KeyCodeCombination combination) {
    StringBuilder sb = new StringBuilder();

    if (combination.getControl() == KeyCombination.ModifierValue.DOWN) {
      sb.append("CTRL+");
    }
    if (combination.getShift() == KeyCombination.ModifierValue.DOWN) {
      sb.append("SHIFT+");
    }
    if (combination.getAlt() == KeyCombination.ModifierValue.DOWN) {
      sb.append("ALT+");
    }
    if (combination.getMeta() == KeyCombination.ModifierValue.DOWN) {
      sb.append("META+");
    }

    sb.append(combination.getCode());

    return sb.toString();
  }

  /**
   * Get all available shortcuts.
   *
   * @return Map of action names to their keyboard shortcuts
   */
  public Map<String, KeyCodeCombination> getAllShortcuts() {
    return new HashMap<>(shortcuts);
  }
}
