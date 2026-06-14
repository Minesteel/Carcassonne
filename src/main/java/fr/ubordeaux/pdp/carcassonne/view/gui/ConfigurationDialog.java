package fr.ubordeaux.pdp.carcassonne.view.gui;

import java.util.HashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Dialog for configuring keyboard shortcuts. */
public class ConfigurationDialog extends Stage {

  private final KeyboardShortcutManager shortcutManager;
  private final Map<String, TextField> shortcutFields;

  /**
   * Creates a configuration dialog for keyboard shortcuts.
   *
   * @param owner The parent window
   * @param shortcutManager The keyboard shortcut manager
   */
  public ConfigurationDialog(Stage owner, KeyboardShortcutManager shortcutManager) {
    this.shortcutManager = shortcutManager;
    this.shortcutFields = new HashMap<>();

    initOwner(owner);
    initModality(Modality.APPLICATION_MODAL);
    setTitle("Configuration");
    setResizable(false);

    VBox mainLayout = new VBox(15);
    mainLayout.setPadding(new Insets(20));

    Label titleLabel = new Label("Keyboard Shortcuts Configuration");
    titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    GridPane grid = createShortcutGrid();

    HBox buttonBox = createButtons();

    mainLayout.getChildren().addAll(titleLabel, new Separator(), grid, buttonBox);

    Scene scene = new Scene(mainLayout);
    setScene(scene);
  }

  /** Creates the grid of shortcut fields. */
  private GridPane createShortcutGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(10);
    grid.setVgap(10);
    grid.setPadding(new Insets(10));

    String[][] actions = {
      {"newGame", "New Game"},
      {"loadGame", "Load Game"},
      {"saveGame", "Save Game"},
      {"configuration", "Configuration"},
      {"info", "Info"},
      {"quit", "Quit"},
      {"undo", "Undo"},
      {"redo", "Redo"},
      {"pause", "Pause"},
      {"hint", "Hint"}
    };

    int row = 0;
    for (String[] action : actions) {
      String key = action[0];
      String label = action[1];

      Label actionLabel = new Label(label + ":");
      actionLabel.setMinWidth(120);
      grid.add(actionLabel, 0, row);

      TextField shortcutField = new TextField();
      KeyCodeCombination currentShortcut = shortcutManager.getShortcut(key);
      shortcutField.setText(formatShortcut(currentShortcut));
      shortcutField.setEditable(false);
      shortcutField.setMinWidth(150);
      shortcutFields.put(key, shortcutField);
      grid.add(shortcutField, 1, row);

      Button changeButton = new Button("Change");
      changeButton.setOnAction(e -> changeShortcut(key, shortcutField));
      grid.add(changeButton, 2, row);

      row++;
    }

    return grid;
  }

  /** Creates the button bar. */
  private HBox createButtons() {
    HBox buttonBox = new HBox(10);
    buttonBox.setPadding(new Insets(10, 0, 0, 0));

    Button resetButton = new Button("Reset to Defaults");
    resetButton.setOnAction(e -> resetToDefaults());

    Button closeButton = new Button("Close");
    closeButton.setOnAction(e -> close());

    buttonBox.getChildren().addAll(resetButton, closeButton);
    return buttonBox;
  }

  /**
   * Change a keyboard shortcut for an action.
   *
   * @param actionKey The action key to configure
   * @param field The text field displaying the current shortcut
   */
  private void changeShortcut(String actionKey, TextField field) {
    TextInputDialog dialog = new TextInputDialog(field.getText());
    dialog.setTitle("Change Shortcut");
    dialog.setHeaderText("Enter new shortcut for " + actionKey);
    dialog.setContentText("Format: Ctrl+N, Ctrl+Shift+S, etc.");

    dialog
        .showAndWait()
        .ifPresent(
            result -> {
              try {
                KeyCodeCombination combo = parseShortcut(result.trim().toUpperCase());
                shortcutManager.setShortcut(actionKey, combo);
                field.setText(formatShortcut(combo));
              } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Shortcut");
                alert.setHeaderText("Failed to parse shortcut");
                alert.setContentText("Please use format: Ctrl+N, Ctrl+Shift+S, etc.");
                alert.showAndWait();
              }
            });
  }

  /**
   * Parses a shortcut string like "CTRL+N" into a KeyCodeCombination.
   *
   * @param shortcutStr the shortcut string
   * @return the parsed key combination
   */
  @SuppressWarnings("checkstyle:Indentation")
  private KeyCodeCombination parseShortcut(String shortcutStr) {
    String[] parts = shortcutStr.split("\\+");
    KeyCode keyCode = KeyCode.valueOf(parts[parts.length - 1]);

    KeyCombination.Modifier[] modifiers = new KeyCombination.Modifier[parts.length - 1];
    for (int i = 0; i < parts.length - 1; i++) {
      modifiers[i] =
          switch (parts[i]) {
            case "CTRL" -> KeyCombination.CONTROL_DOWN;
            case "SHIFT" -> KeyCombination.SHIFT_DOWN;
            case "ALT" -> KeyCombination.ALT_DOWN;
            case "META" -> KeyCombination.META_DOWN;
            default -> throw new IllegalArgumentException("Unknown modifier: " + parts[i]);
          };
    }
    return new KeyCodeCombination(keyCode, modifiers);
  }

  /** Reset all shortcuts to defaults. */
  private void resetToDefaults() {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Reset Shortcuts");
    alert.setHeaderText("Reset all shortcuts to defaults?");
    alert.setContentText("This will restore all keyboard shortcuts to their default values.");

    alert
        .showAndWait()
        .ifPresent(
            response -> {
              if (response == ButtonType.OK) {
                shortcutManager.resetToDefaults();

                for (Map.Entry<String, TextField> entry : shortcutFields.entrySet()) {
                  KeyCodeCombination shortcut = shortcutManager.getShortcut(entry.getKey());
                  entry.getValue().setText(formatShortcut(shortcut));
                }

                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Shortcuts Reset");
                info.setHeaderText(null);
                info.setContentText("All shortcuts have been reset to defaults.");
                info.showAndWait();
              }
            });
  }

  /**
   * Format a KeyCodeCombination for display to the user.
   *
   * @param combination The key combination to format
   * @return A human-readable string representation
   */
  private String formatShortcut(KeyCodeCombination combination) {
    StringBuilder sb = new StringBuilder();

    if (combination.getControl() == KeyCodeCombination.ModifierValue.DOWN) {
      sb.append("Ctrl+");
    }
    if (combination.getShift() == KeyCodeCombination.ModifierValue.DOWN) {
      sb.append("Shift+");
    }
    if (combination.getAlt() == KeyCodeCombination.ModifierValue.DOWN) {
      sb.append("Alt+");
    }
    if (combination.getMeta() == KeyCodeCombination.ModifierValue.DOWN) {
      sb.append("Meta+");
    }

    sb.append(combination.getCode().toString());

    return sb.toString();
  }
}
