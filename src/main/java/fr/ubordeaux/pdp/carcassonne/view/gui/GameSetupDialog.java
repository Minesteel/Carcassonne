package fr.ubordeaux.pdp.carcassonne.view.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

/** Dialog for configuring a new game with player setup (human/AI). */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public class GameSetupDialog extends Dialog<GameSetupResult> {

  private final Spinner<Integer> numPlayersSpinner;
  private final List<CheckBox> aiCheckboxes = new ArrayList<>();
  private final List<ComboBox<String>> strategyComboxes = new ArrayList<>();
  private GridPane playerGrid;
  private VBox mainBox;

  /**
   * Creates a game setup dialog.
   *
   * @param initialPlayers the initial number of players
   */
  public GameSetupDialog(int initialPlayers) {
    setTitle("Game Setup");
    setHeaderText("Configure game settings");
    initModality(Modality.APPLICATION_MODAL);

    mainBox = new VBox(15);
    mainBox.setPadding(new Insets(20));

    // Number of players
    GridPane topGrid = new GridPane();
    topGrid.setHgap(10);
    topGrid.setVgap(10);

    final Label numPlayersLabel = new Label("Number of Players:");
    numPlayersSpinner =
        new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 8, initialPlayers));
    numPlayersSpinner.setPrefWidth(80);
    numPlayersSpinner.setEditable(true);

    topGrid.add(numPlayersLabel, 0, 0);
    topGrid.add(numPlayersSpinner, 1, 0);

    mainBox.getChildren().add(topGrid);

    numPlayersSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updatePlayerGrid());

    // Player configuration grid
    playerGrid = new GridPane();
    playerGrid.setHgap(15);
    playerGrid.setVgap(10);
    playerGrid.setPadding(new Insets(10));

    mainBox.getChildren().add(playerGrid);
    getDialogPane().setContent(mainBox);

    // Buttons
    getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

    Button okButton = (Button) getDialogPane().lookupButton(ButtonType.OK);
    okButton.setOnAction(ev -> handleOK());

    setResultConverter(
        buttonType -> {
          if (buttonType == ButtonType.OK) {
            return createResult();
          }
          return null;
        });

    updatePlayerGrid();
  }

  /** Update the player configuration grid based on the number of players. */
  private void updatePlayerGrid() {
    final int numPlayers = numPlayersSpinner.getValue();

    aiCheckboxes.clear();
    strategyComboxes.clear();
    playerGrid.getChildren().clear();

    // Header
    Label playerLabel = new Label("Player");
    playerLabel.setStyle("-fx-font-weight: bold;");
    Label typeLabel = new Label("Type");
    typeLabel.setStyle("-fx-font-weight: bold;");
    Label strategyLabel = new Label("Strategy");
    strategyLabel.setStyle("-fx-font-weight: bold;");

    playerGrid.add(playerLabel, 0, 0);
    playerGrid.add(typeLabel, 1, 0);
    playerGrid.add(strategyLabel, 2, 0);

    for (int i = 0; i < numPlayers; i++) {
      Label playerNum = new Label("Player " + (i + 1));
      playerGrid.add(playerNum, 0, i + 1);

      CheckBox aiCheckbox = new CheckBox("AI");
      aiCheckbox.setSelected(false);
      aiCheckboxes.add(aiCheckbox);
      playerGrid.add(aiCheckbox, 1, i + 1);

      ComboBox<String> strategyBox = new ComboBox<>();
      strategyBox
          .getItems()
          .addAll(
              "Random",
              "MiniMax",
              "MiniMax-3",
              "MiniMax-5",
              "MiniMax-Aggressive",
              "MiniMax-Defensive",
              "MiniMax-Time10",
              "Iterative",
              "Iterative-3",
              "Iterative-Aggressive",
              "Iterative-Defensive",
              "Iterative-Time10",
              "MCTS",
              "MCTS-ML",
              "MCTS-Aggressive",
              "MCTS-Defensive",
              "MCTS-Time10");
      strategyBox.setValue("MiniMax");
      strategyBox.setDisable(true);
      strategyBox.setPrefWidth(100);
      strategyComboxes.add(strategyBox);
      playerGrid.add(strategyBox, 2, i + 1);

      // Enable/disable strategy box based on AI checkbox
      aiCheckbox
          .selectedProperty()
          .addListener(
              (obs, oldVal, newVal) -> {
                strategyBox.setDisable(!newVal);
              });
    }
  }

  /** Handle OK button press. */
  private void handleOK() {
    close();
  }

  /** Create the result from current dialog state. */
  private GameSetupResult createResult() {
    int numPlayers = numPlayersSpinner.getValue();
    List<Boolean> aiPlayers = new ArrayList<>();
    List<String> strategies = new ArrayList<>();

    for (int i = 0; i < numPlayers; i++) {
      boolean isAI = aiCheckboxes.get(i).isSelected();
      aiPlayers.add(isAI);
      strategies.add(isAI ? strategyComboxes.get(i).getValue() : null);
    }

    return new GameSetupResult(numPlayers, aiPlayers, strategies);
  }
}
