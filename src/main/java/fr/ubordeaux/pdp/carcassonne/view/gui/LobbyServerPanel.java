package fr.ubordeaux.pdp.carcassonne.view.gui;

import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_CARD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.DECK_FULL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.DECK_MINI;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.PATH_FULL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.PATH_MINI;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_DANGER;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_CARD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_CB;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_COMBO;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_LABEL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_PLAY_BTN;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_SECTION_HDR;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_CELL;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_TABLE_HDR;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.lbl;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.mkBtn;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.woodSep;

import fr.ubordeaux.pdp.carcassonne.net.NetworkConfig;
import fr.ubordeaux.pdp.carcassonne.net.server.PlayerStats;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStatusState;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Left-column panel: server controls, game options and scoreboard. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class LobbyServerPanel {

  private final Spinner<Integer> portSpinner;
  private final Button startBtn;
  private final Button stopBtn;
  private final Button newGameBtn;
  private final Label serverStatusLabel;
  private final Label clientCountLabel;
  private final Label gameCountLabel;
  private final GridPane scoreboardGrid;
  private final ComboBox<String> deckBox;
  private final CheckBox blitzBox;
  private final Spinner<Integer> blitzMinSpinner;
  private final CheckBox riverBox;
  private final CheckBox contestBox;
  private final TextField pseudoField;
  private final ScrollPane scrollPane;
  private boolean serverRunning;

  LobbyServerPanel() {
    serverStatusLabel = new Label("Offline");
    serverStatusLabel.setStyle("-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#ff8877;");
    clientCountLabel = new Label("0");
    clientCountLabel.setStyle(S_LABEL);
    gameCountLabel = new Label("0");
    gameCountLabel.setStyle(S_LABEL);
    scoreboardGrid = new GridPane();

    portSpinner =
        new Spinner<>(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1024, 65535, NetworkConfig.TCP_SERVER_PORT));
    portSpinner.setPrefWidth(90);
    portSpinner.setEditable(true);

    startBtn = mkBtn("Start Server", S_BTN);
    stopBtn = mkBtn("Stop Server", S_BTN_DANGER);

    deckBox = new ComboBox<>();
    deckBox.getItems().addAll(DECK_FULL, DECK_MINI);
    deckBox.setValue(DECK_FULL);
    deckBox.setMaxWidth(Double.MAX_VALUE);
    deckBox.setStyle(S_COMBO);

    blitzBox = new CheckBox("Blitz mode");
    blitzBox.setStyle(S_CB);

    blitzMinSpinner = new Spinner<>(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 120, 5));
    blitzMinSpinner.setPrefWidth(68);
    blitzMinSpinner.setEditable(true);
    blitzMinSpinner.setDisable(true);
    blitzBox.selectedProperty().addListener((obs, o, n) -> blitzMinSpinner.setDisable(!n));

    riverBox = new CheckBox("River expansion");
    riverBox.setStyle(S_CB);

    contestBox = new CheckBox("Contest mode");
    contestBox.setStyle(S_CB);

    pseudoField = new TextField(System.getProperty("user.name", "Player"));
    pseudoField.setPromptText("Your pseudo");
    pseudoField.setPrefWidth(160);
    pseudoField.setStyle(
        "-fx-background-color:#f5eacb; -fx-text-fill:#2e1a0e;"
            + " -fx-border-radius:3; -fx-background-radius:3;");

    newGameBtn = mkBtn("New Game", S_PLAY_BTN);

    scrollPane = buildColumn();
  }

  private ScrollPane buildColumn() {
    VBox card = new VBox(8);
    card.setPadding(new Insets(14, 12, 14, 12));
    card.setStyle(S_CARD);
    card.setFillWidth(true);

    final Label serverHdr = lbl("Server Controls", S_SECTION_HDR);
    HBox portRow = new HBox(8, lbl("Port:", S_LABEL), portSpinner);
    portRow.setAlignment(Pos.CENTER_LEFT);
    startBtn.setPrefWidth(120);
    stopBtn.setPrefWidth(120);
    HBox btnRow = new HBox(8, startBtn, stopBtn);
    btnRow.setAlignment(Pos.CENTER_LEFT);

    GridPane statusGrid = new GridPane();
    statusGrid.setHgap(8);
    statusGrid.setVgap(2);
    statusGrid.add(lbl("Status:", S_LABEL), 0, 0);
    statusGrid.add(serverStatusLabel, 1, 0);
    statusGrid.add(lbl("Clients:", S_LABEL), 0, 1);
    statusGrid.add(clientCountLabel, 1, 1);
    statusGrid.add(lbl("Games:", S_LABEL), 0, 2);
    statusGrid.add(gameCountLabel, 1, 2);

    final Separator sep1 = woodSep();

    final Label optionsHdr = lbl("Game Options", S_SECTION_HDR);
    Label deckLbl = lbl("Deck", S_LABEL);
    deckBox.setMaxWidth(Double.MAX_VALUE);
    final VBox deckRow = new VBox(3, deckLbl, deckBox);
    HBox blitzRow = new HBox(8, blitzBox, blitzMinSpinner, lbl("min", S_LABEL));
    blitzRow.setAlignment(Pos.CENTER_LEFT);
    Label pseudoLbl = lbl("Pseudo", S_LABEL);
    final VBox pseudoRow = new VBox(3, pseudoLbl, pseudoField);
    final VBox modesSection = new VBox(6, blitzRow, riverBox, contestBox);
    final Separator sep2 = woodSep();

    final Label scoreHdr = lbl("Scoreboard", S_SECTION_HDR);
    scoreboardGrid.setHgap(10);
    scoreboardGrid.setVgap(4);
    scoreboardGrid.setPadding(new Insets(4));

    card.getChildren()
        .addAll(
            serverHdr,
            woodSep(),
            portRow,
            btnRow,
            statusGrid,
            sep1,
            optionsHdr,
            woodSep(),
            pseudoRow,
            deckRow,
            modesSection,
            sep2,
            scoreHdr,
            scoreboardGrid);

    ScrollPane scroll = new ScrollPane(card);
    scroll.setFitToWidth(true);
    scroll.setStyle("-fx-background:" + C_CARD + "; -fx-background-color:" + C_CARD + ";");
    return scroll;
  }

  // ── Accessors ─────────────────────────────────────────────────────────────

  ScrollPane getScrollPane() {
    return scrollPane;
  }

  Button getStartBtn() {
    return startBtn;
  }

  Button getStopBtn() {
    return stopBtn;
  }

  Button getNewGameBtn() {
    return newGameBtn;
  }

  int getPort() {
    return portSpinner.getValue();
  }

  String getPseudoName() {
    return pseudoField.getText();
  }

  boolean isServerRunning() {
    return serverRunning;
  }

  void setServerRunning(boolean running) {
    this.serverRunning = running;
  }

  String getDeckPath() {
    return DECK_MINI.equals(deckBox.getValue()) ? PATH_MINI : PATH_FULL;
  }

  boolean isRiverMode() {
    return riverBox.isSelected();
  }

  boolean isBlitzMode() {
    return blitzBox.isSelected();
  }

  int getBlitzMinutes() {
    return blitzMinSpinner.getValue();
  }

  boolean isContestMode() {
    return contestBox.isSelected();
  }

  // ── Refresh ───────────────────────────────────────────────────────────────

  void refreshStatus(ServerStatusState status, boolean connected) {
    if (status.serverRunning()) {
      serverRunning = true;
      serverStatusLabel.setText("Running (port " + status.listeningPort() + ")");
      serverStatusLabel.setStyle(
          "-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#88ff88;");
    } else if (connected) {
      serverStatusLabel.setText("Connected to remote server");
      serverStatusLabel.setStyle(
          "-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#88cc88;");
    } else {
      serverStatusLabel.setText("Offline");
      serverStatusLabel.setStyle(
          "-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:#ff8877;");
    }
    clientCountLabel.setText(String.valueOf(status.connectedClients()));
    gameCountLabel.setText(String.valueOf(status.activeGames()));
    startBtn.setDisable(serverRunning);
    stopBtn.setDisable(!serverRunning);
    portSpinner.setDisable(serverRunning);
    newGameBtn.setDisable(!serverRunning || !connected);
    boolean optionsEditable = serverRunning;
    deckBox.setDisable(!optionsEditable);
    blitzBox.setDisable(!optionsEditable);
    blitzMinSpinner.setDisable(!optionsEditable || !blitzBox.isSelected());
    riverBox.setDisable(!optionsEditable);
    contestBox.setDisable(!optionsEditable);
  }

  void refreshScoreboard(ServerStateManager state) {
    scoreboardGrid.getChildren().clear();
    scoreboardGrid.add(lbl("Name", S_TABLE_HDR), 0, 0);
    scoreboardGrid.add(lbl("W", S_TABLE_HDR), 1, 0);
    scoreboardGrid.add(lbl("L", S_TABLE_HDR), 2, 0);
    scoreboardGrid.add(lbl("G", S_TABLE_HDR), 3, 0);
    scoreboardGrid.add(lbl("Rate", S_TABLE_HDR), 4, 0);
    if (state == null) {
      return;
    }
    List<PlayerStats> scoreboard = state.listScoreboard();
    if (scoreboard.isEmpty()) {
      scoreboardGrid.add(lbl("No games played yet", S_TABLE_CELL), 0, 1, 5, 1);
      return;
    }
    int row = 1;
    for (PlayerStats s : scoreboard) {
      double rate = s.getGamesPlayed() > 0 ? (100.0 * s.getWins() / s.getGamesPlayed()) : 0.0;
      scoreboardGrid.add(lbl(s.getPlayerName(), S_TABLE_CELL), 0, row);
      scoreboardGrid.add(lbl(String.valueOf(s.getWins()), S_TABLE_CELL), 1, row);
      scoreboardGrid.add(lbl(String.valueOf(s.getLosses()), S_TABLE_CELL), 2, row);
      scoreboardGrid.add(lbl(String.valueOf(s.getGamesPlayed()), S_TABLE_CELL), 3, row);
      scoreboardGrid.add(lbl(String.format("%.0f%%", rate), S_TABLE_CELL), 4, row);
      row++;
    }
  }
}
