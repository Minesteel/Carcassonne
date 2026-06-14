package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Dialog displaying the current game configuration (read-only). */
class GameConfigurationDialog extends Stage {

  /**
   * Creates a game configuration dialog.
   *
   * @param owner the parent window
   * @param config the current game configuration
   */
  GameConfigurationDialog(Stage owner, GameConfig config) {
    initOwner(owner);
    initModality(Modality.APPLICATION_MODAL);
    setTitle("Game Configuration");
    setResizable(false);

    VBox mainLayout = new VBox(15);
    mainLayout.setPadding(new Insets(20));

    Label titleLabel = new Label("Current Game Configuration");
    titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    GridPane grid = buildGrid(config);

    Button closeButton = new Button("Close");
    closeButton.setOnAction(e -> close());
    HBox buttonBox = new HBox(closeButton);
    buttonBox.setPadding(new Insets(10, 0, 0, 0));

    mainLayout.getChildren().addAll(titleLabel, new Separator(), grid, buttonBox);
    setScene(new Scene(mainLayout));
  }

  private GridPane buildGrid(GameConfig config) {
    GridPane grid = new GridPane();
    grid.setHgap(15);
    grid.setVgap(8);
    grid.setPadding(new Insets(10));

    int row = 0;
    row = addRow(grid, row, "Number of Players", String.valueOf(config.getNumberOfPlayers()));
    row = addRow(grid, row, "Blitz Mode", config.isBlitzMode() ? "Yes" : "No");
    if (config.isBlitzMode()) {
      row = addRow(grid, row, "Blitz Time", config.getBlitzTimeMinutes() + " minutes");
    }
    row = addRow(grid, row, "Contest Mode", config.isContestMode() ? "Yes" : "No");
    row = addRow(grid, row, "River Mode", config.isRiverMode() ? "Yes" : "No");
    row = addRow(grid, row, "Shuffle Algorithm", config.getShuffleAlgorithm());
    row = addRow(grid, row, "Deck", config.getPathOfDeck());
    row =
        addRow(
            grid,
            row,
            "Seed",
            config.getSeed() == -1 ? "Random" : String.valueOf(config.getSeed()));
    row = addRow(grid, row, "Debug Mode", config.isDebug() ? "Yes" : "No");
    row = addRow(grid, row, "Verbose Mode", config.isVerbose() ? "Yes" : "No");
    row = addRow(grid, row, "AI Thinking Time", config.getAiTimeSeconds() + " second(s)");

    return grid;
  }

  private int addRow(GridPane grid, int row, String label, String value) {
    Label keyLabel = new Label(label + ":");
    keyLabel.setMinWidth(140);
    keyLabel.setStyle("-fx-font-weight: bold;");

    Label valueLabel = new Label(value);
    valueLabel.setMinWidth(200);

    grid.add(keyLabel, 0, row);
    grid.add(valueLabel, 1, row);
    return row + 1;
  }
}
