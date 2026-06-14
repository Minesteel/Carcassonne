package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import java.io.File;
import java.util.Locale;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/** Builds and manages the application menu bar and its action handlers. */
class GameMenuBar {

  private final GameWindow window;
  private final TurnController turnController;
  private final KeyboardShortcutManager shortcuts;
  private final Stage stage;

  GameMenuBar(
      GameWindow window,
      TurnController turnController,
      KeyboardShortcutManager shortcuts,
      Stage stage) {
    this.window = window;
    this.turnController = turnController;
    this.shortcuts = shortcuts;
    this.stage = stage;
  }

  /** Builds the menu bar with File, Game menus on the left and Language on the right. */
  HBox build() {
    Menu file = new Menu(I18n.t("gui.menu.file"));
    file.getItems()
        .addAll(
            mkItem(
                I18n.t("gui.menu.new_game"), shortcuts.getShortcut("newGame"), this::handleNewGame),
            mkItem(
                I18n.t("gui.menu.load_game"), shortcuts.getShortcut("loadGame"), this::handleLoad),
            mkItem(
                I18n.t("gui.menu.save_game"), shortcuts.getShortcut("saveGame"), this::handleSave),
            mkItem(
                I18n.t("gui.menu.configuration"),
                shortcuts.getShortcut("configuration"),
                this::handleConfiguration),
            mkItem(
                I18n.t("gui.menu.keybinds"),
                shortcuts.getShortcut("keybinds"),
                this::handleKeybinds),
            mkItem(I18n.t("gui.menu.info"), shortcuts.getShortcut("info"), this::handleInfo),
            new SeparatorMenuItem(),
            mkItem(I18n.t("gui.menu.quit"), shortcuts.getShortcut("quit"), this::handleQuit));

    Menu game = new Menu(I18n.t("gui.menu.game"));
    game.getItems()
        .addAll(
            mkItem(I18n.t("gui.menu.undo"), shortcuts.getShortcut("undo"), this::handleUndo),
            mkItem(I18n.t("gui.menu.redo"), shortcuts.getShortcut("redo"), this::handleRedo),
            mkItem(I18n.t("gui.menu.pause"), shortcuts.getShortcut("pause"), this::handlePause),
            mkItem(I18n.t("gui.menu.hint"), shortcuts.getShortcut("hint"), this::handleHint));

    MenuBar leftBar = new MenuBar(file, game);
    MenuBar rightBar = new MenuBar(buildLanguageMenu());

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    HBox topBar = new HBox(leftBar, spacer, rightBar);
    return topBar;
  }

  /** Builds the Language menu with radio items that reflect and change the active locale. */
  private Menu buildLanguageMenu() {
    final Menu langMenu = new Menu(I18n.t("gui.menu.language"));
    ToggleGroup group = new ToggleGroup();

    String activeLang = I18n.getLocale().getLanguage();

    RadioMenuItem enItem = new RadioMenuItem(I18n.t("gui.menu.lang.en"));
    enItem.setToggleGroup(group);
    enItem.setSelected("en".equals(activeLang));
    enItem.setOnAction(e -> window.switchLanguage(Locale.ENGLISH));

    RadioMenuItem frItem = new RadioMenuItem(I18n.t("gui.menu.lang.fr"));
    frItem.setToggleGroup(group);
    frItem.setSelected("fr".equals(activeLang));
    frItem.setOnAction(e -> window.switchLanguage(Locale.FRENCH));

    langMenu.getItems().addAll(enItem, frItem);
    return langMenu;
  }

  private MenuItem mkItem(String text, KeyCombination accel, Runnable action) {
    MenuItem item = new MenuItem(text);
    if (accel != null) {
      item.setAccelerator(accel);
    }
    item.setOnAction(e -> action.run());
    return item;
  }

  void handleNewGame() {
    window.showMainMenu();
  }

  private void handleSave() {
    FileChooser fc = new FileChooser();
    fc.setTitle("Save Game");
    fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Save files", "*.carcassonne"));
    fc.setInitialDirectory(new File(System.getProperty("user.dir") + "/games_save"));
    File f = fc.showSaveDialog(stage);
    if (f != null) {
      Dialog<ButtonType> dialog = new Dialog<>();
      dialog.setTitle("Save Options");
      dialog.setHeaderText("Save Game");
      dialog.setContentText("Do you want to restart the game after saving?");

      CheckBox restartCheckBox = new CheckBox("Restart game");
      restartCheckBox.setSelected(false);

      Label messageLabel = new Label("Comment:");
      TextField messageField = new TextField();
      messageField.setPromptText("Enter a comment (optional)");

      VBox content = new VBox(10);
      content.getChildren().addAll(restartCheckBox, messageLabel, messageField);
      dialog.getDialogPane().setContent(content);

      dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

      Optional<ButtonType> result = dialog.showAndWait();
      if (result.isPresent() && result.get() == ButtonType.OK) {
        boolean isRestart = restartCheckBox.isSelected();
        String comment = messageField.getText();
        turnController.saveGame(f.getAbsolutePath(), isRestart, comment);
        window.setStatus("Game saved.");
      }
    }
  }

  private void handleLoad() {
    FileChooser fc = new FileChooser();
    fc.setTitle("Load Game");
    fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Save files", "*.carcassonne"));
    fc.setInitialDirectory(new File(System.getProperty("user.dir") + "/games_save"));
    File f = fc.showOpenDialog(stage);
    if (f != null) {
      turnController.loadGame(f.getAbsolutePath());
      window.setStatus("Game Loaded");
    }
  }

  private void handleUndo() {
    turnController.handleUndo();
  }

  private void handleRedo() {
    turnController.handleRedo();
  }

  private void handleHint() {
    turnController.handleHint();
  }

  void handleQuit() {
    if (turnController.isGameInProgress()) {
      Alert a =
          new Alert(
              Alert.AlertType.CONFIRMATION,
              I18n.t("gui.dialog.quit.save_msg"),
              new ButtonType(I18n.t("gui.dialog.quit.save")),
              new ButtonType(I18n.t("gui.dialog.quit.dont_save")),
              new ButtonType(I18n.t("gui.dialog.quit.cancel")));
      a.setTitle(I18n.t("gui.dialog.quit.title"));
      a.showAndWait()
          .ifPresent(
              r -> {
                String text = r.getText();
                if (text.equals(I18n.t("gui.dialog.quit.save"))) {
                  handleSave();
                  if (turnController.isNetworkMode()) {
                    turnController.leaveNetworkGame();
                  }
                  stage.close();
                } else if (text.equals(I18n.t("gui.dialog.quit.dont_save"))) {
                  if (turnController.isNetworkMode()) {
                    turnController.leaveNetworkGame();
                  }
                  stage.close();
                }
                // Cancel: do nothing
              });
    } else {
      Alert a =
          new Alert(
              Alert.AlertType.CONFIRMATION,
              I18n.t("gui.dialog.quit.msg"),
              ButtonType.OK,
              ButtonType.CANCEL);
      a.setTitle(I18n.t("gui.dialog.quit.title"));
      a.showAndWait()
          .ifPresent(
              r -> {
                if (r == ButtonType.OK) {
                  if (turnController.isNetworkMode()) {
                    turnController.leaveNetworkGame();
                  }
                  stage.close();
                }
              });
    }
  }

  private void handleConfiguration() {
    new GameConfigurationDialog(stage, window.getConfig()).showAndWait();
  }

  private void handleKeybinds() {
    new ConfigurationDialog(stage, shortcuts).showAndWait();
  }

  private void handleInfo() {
    Alert a = new Alert(Alert.AlertType.INFORMATION);
    a.setTitle(I18n.t("gui.about.title"));
    a.setHeaderText(I18n.t("gui.about.header"));
    a.setContentText(I18n.t("gui.about.content"));
    a.showAndWait();
  }

  private void handlePause() {
    turnController.handlePause();
  }
}
