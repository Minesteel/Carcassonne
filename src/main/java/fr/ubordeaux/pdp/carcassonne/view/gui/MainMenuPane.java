package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.GameConfig;
import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

/**
 * Main menu pane — 3-column board-game layout.
 *
 * <pre>
 *  +--------------------------------------------------+
 *  |           CARCASSONNE  (title / header)          |
 *  +---------------+------------------+---------------+
 *  | Game Setup    | About the Game   | Players       |
 *  |  Deck choice  |  Description     |  # spinner    |
 *  |  Modes        |  (parchment)     |  P1 [AI] Strat|
 *  |   Blitz/River |                  |  P2 [AI] Strat|
 *  |   Contest     |                  |  ...          |
 *  +---------------+------------------+---------------+
 *  |              [  PLAY  ]  Credits                 |
 *  +--------------------------------------------------+
 * </pre>
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class MainMenuPane extends BorderPane {

  // ── Colour palette ────────────────────────────────────────
  private static final String C_BG = "#172817";
  private static final String C_CARD = "#1e3a1e";
  private static final String C_GOLD = "#f0e060";
  private static final String C_AMBER = "#d4a843";
  private static final String C_WOOD = "#8b4513";
  private static final String C_TEXT = "#c8d8c0";
  private static final String C_MUTED = "#7a9a7a";
  private static final String C_PARCHMENT_BG = "#f5eacb";
  private static final String C_PARCHMENT_FG = "#2e1a0e";

  // ── Style strings ─────────────────────────────────────────
  private static final String S_TITLE =
      "-fx-font-size:52px; -fx-font-weight:bold;"
          + " -fx-font-family:Serif; -fx-text-fill:"
          + C_GOLD
          + ";";
  private static final String S_SUBTITLE =
      "-fx-font-size:14px; -fx-font-style:italic;" + " -fx-text-fill:" + C_MUTED + ";";
  private static final String S_SECTION_HDR =
      "-fx-font-size:14px; -fx-font-weight:bold;" + " -fx-text-fill:" + C_AMBER + ";";
  private static final String S_LABEL = "-fx-font-size:13px; -fx-text-fill:" + C_TEXT + ";";
  private static final String S_MUTED_TXT =
      "-fx-font-size:11px; -fx-text-fill:" + C_MUTED + "; -fx-font-style:italic;";
  private static final String S_CARD =
      "-fx-background-color:"
          + C_CARD
          + ";"
          + " -fx-border-color:"
          + C_WOOD
          + "; -fx-border-width:1;"
          + " -fx-border-radius:6; -fx-background-radius:6;";
  private static final String S_COMBO =
      "-fx-background-color:"
          + C_PARCHMENT_BG
          + "; -fx-text-fill:"
          + C_PARCHMENT_FG
          + ";"
          + " -fx-border-color:"
          + C_WOOD
          + ";"
          + " -fx-border-radius:3; -fx-background-radius:3;";
  private static final String S_CB = "-fx-text-fill:" + C_TEXT + ";";
  private static final String S_PLAY_BTN =
      "-fx-background-color:#2d5a27;"
          + " -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:22px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:2;"
          + " -fx-border-radius:6; -fx-background-radius:6;";
  private static final String S_MULTI_BTN =
      "-fx-background-color:#273d5a;"
          + " -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:22px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:2;"
          + " -fx-border-radius:6; -fx-background-radius:6;";
  private static final String S_FOOTER =
      "-fx-background-color:#0e1a0e;"
          + " -fx-border-color:"
          + C_WOOD
          + "; -fx-border-width:1 0 0 0;";

  // ── Deck options ──────────────────────────────────────────
  private static final String PATH_FULL = "json/basic_deck.json";
  private static final String PATH_MINI = "json/mini_deck.json";

  // ── AI strategies (passed verbatim to GameConfig) ─────────
  private static final List<String> AI_STRATEGIES =
      List.of(
          "Random",
          "MiniMax",
          "MiniMax-3",
          "MiniMax-4",
          "MiniMax-5",
          "MiniMax-Aggressive",
          "MiniMax-Defensive",
          "MiniMax-Time10",
          "MiniMax-3-Time10",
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

  // ── Credits (from README.md) ───────────────────────────────
  private static final List<String> TEAM =
      List.of(
          "Maxime Cottavoz", "Enzo Minery", "Loris Pineaud", "Mathis Bensacq", "Theo Cousineau");

  // ── Left column widgets ────────────────────────────────────
  private final ComboBox<String> deckBox;
  private final CheckBox blitzBox;
  private final Spinner<Integer> blitzMinSpinner;
  private final Spinner<Integer> aiTimeSpinner;
  private final CheckBox riverBox;
  private final CheckBox contestBox;

  // ── Right column widgets ───────────────────────────────────
  private final Spinner<Integer> numPlayersSpinner;
  private final GridPane playerGrid = new GridPane();
  private final List<CheckBox> aiCheckboxes = new ArrayList<>();
  private final List<ComboBox<String>> strategyBoxes = new ArrayList<>();
  private final List<TextField> nameFields = new ArrayList<>();

  private final GameConfig baseConfig;
  private final BiConsumer<GameConfig, Integer> onPlay;
  private final Runnable onLobby;
  private final Consumer<Locale> onLanguageChange;

  // ─────────────────────────────────────────────────────────

  MainMenuPane(
      GameConfig baseConfig,
      BiConsumer<GameConfig, Integer> onPlay,
      NetworkService networkService,
      Runnable onLobby,
      Consumer<Locale> onLanguageChange) {
    this.baseConfig = baseConfig;
    this.onPlay = onPlay;
    this.onLobby = onLobby;
    this.onLanguageChange = onLanguageChange;

    setStyle("-fx-background-color:" + C_BG + ";");

    // ── Initialise left-column widgets ──
    deckBox = new ComboBox<>();
    deckBox.getItems().addAll(I18n.t("gui.menu.deck.full"), I18n.t("gui.menu.deck.mini"));
    deckBox.setValue(
        PATH_MINI.equals(baseConfig.getPathOfDeck())
            ? I18n.t("gui.menu.deck.mini")
            : I18n.t("gui.menu.deck.full"));
    deckBox.setMaxWidth(Double.MAX_VALUE);
    deckBox.setStyle(S_COMBO);

    blitzBox = new CheckBox(I18n.t("gui.menu.blitz_mode"));
    blitzBox.setStyle(S_CB);
    blitzBox.setSelected(baseConfig.isBlitzMode());

    blitzMinSpinner =
        new Spinner<>(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, 120, baseConfig.getBlitzTimeMinutes()));
    blitzMinSpinner.setPrefWidth(68);
    blitzMinSpinner.setEditable(true);
    blitzMinSpinner.setDisable(!baseConfig.isBlitzMode());
    blitzBox.selectedProperty().addListener((obs, o, n) -> blitzMinSpinner.setDisable(!n));

    aiTimeSpinner =
        new Spinner<>(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, 300, baseConfig.getAiTimeSeconds()));
    aiTimeSpinner.setPrefWidth(68);
    aiTimeSpinner.setEditable(true);

    riverBox = new CheckBox(I18n.t("gui.menu.river_exp"));
    riverBox.setStyle(S_CB);
    riverBox.setSelected(baseConfig.isRiverMode());

    contestBox = new CheckBox(I18n.t("gui.menu.contest_mode"));
    contestBox.setStyle(S_CB);
    contestBox.setSelected(baseConfig.isContestMode());

    // ── Initialise right-column widgets ──
    int maxPlayers = baseConfig.isRiverMode() ? 8 : 6;
    int initPlayers = Math.max(2, Math.min(maxPlayers, baseConfig.getNumberOfPlayers()));
    numPlayersSpinner =
        new Spinner<>(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(2, maxPlayers, initPlayers));
    numPlayersSpinner.setPrefWidth(72);
    numPlayersSpinner.setEditable(true);

    riverBox
        .selectedProperty()
        .addListener(
            (obs, o, riverOn) -> {
              SpinnerValueFactory.IntegerSpinnerValueFactory f =
                  (SpinnerValueFactory.IntegerSpinnerValueFactory)
                      numPlayersSpinner.getValueFactory();
              int newMax = riverOn ? 8 : 6;
              f.setMax(newMax);
              if (f.getValue() > newMax) {
                f.setValue(newMax);
              }
            });

    setTop(buildHeader());
    setCenter(buildContentGrid());
    setBottom(buildFooter());
  }

  // ──────────────────────────────────────────────────────────
  // Header
  // ──────────────────────────────────────────────────────────

  private BorderPane buildHeader() {
    Label title = lbl("CARCASSONNE", S_TITLE);
    Label subtitle = lbl(I18n.t("gui.header.subtitle"), S_SUBTITLE);

    Separator sep = new Separator();
    sep.setStyle("-fx-background-color:" + C_WOOD + "; -fx-border-color:" + C_WOOD + ";");

    VBox centerBox = new VBox(6, title, subtitle, sep);
    centerBox.setAlignment(Pos.CENTER);
    centerBox.setPadding(new Insets(28, 40, 14, 40));

    BorderPane header = new BorderPane();
    header.setCenter(centerBox);
    header.setRight(buildLanguageBar());
    return header;
  }

  private MenuBar buildLanguageBar() {
    Menu langMenu = new Menu();
    Label menuLabel = new Label("🌐  " + I18n.t("gui.menu.language"));
    menuLabel.setStyle("-fx-text-fill:" + C_AMBER + "; -fx-font-size:13px;");
    langMenu.setGraphic(menuLabel);
    ToggleGroup group = new ToggleGroup();
    String activeLang = I18n.getLocale().getLanguage();

    RadioMenuItem enItem = new RadioMenuItem(I18n.t("gui.menu.lang.en"));
    enItem.setToggleGroup(group);
    enItem.setSelected("en".equals(activeLang));
    enItem.setOnAction(e -> onLanguageChange.accept(Locale.ENGLISH));

    RadioMenuItem frItem = new RadioMenuItem(I18n.t("gui.menu.lang.fr"));
    frItem.setToggleGroup(group);
    frItem.setSelected("fr".equals(activeLang));
    frItem.setOnAction(e -> onLanguageChange.accept(Locale.FRENCH));

    langMenu.getItems().addAll(enItem, frItem);
    MenuBar bar = new MenuBar(langMenu);
    bar.setStyle(
        "-fx-background-color:"
            + C_CARD
            + ";"
            + " -fx-border-color:"
            + C_WOOD
            + ";"
            + " -fx-border-width:1;"
            + " -fx-border-radius:4;"
            + " -fx-background-radius:4;"
            + " -fx-padding:4 8 4 8;");
    bar.setPadding(new Insets(8, 16, 8, 16));
    return bar;
  }

  // ──────────────────────────────────────────────────────────
  // Three-column GridPane
  // ──────────────────────────────────────────────────────────

  private GridPane buildContentGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(14);
    grid.setPadding(new Insets(14, 28, 10, 28));
    grid.setStyle("-fx-background-color:" + C_BG + ";");

    ColumnConstraints c0 = new ColumnConstraints();
    c0.setPercentWidth(27);
    ColumnConstraints c1 = new ColumnConstraints();
    c1.setPercentWidth(46);
    ColumnConstraints c2 = new ColumnConstraints();
    c2.setPercentWidth(27);
    grid.getColumnConstraints().addAll(c0, c1, c2);

    RowConstraints r0 = new RowConstraints();
    r0.setVgrow(Priority.ALWAYS);
    grid.getRowConstraints().add(r0);

    VBox left = buildLeftCard();
    VBox center = buildCenterCard();
    VBox right = buildRightCard();

    GridPane.setVgrow(left, Priority.ALWAYS);
    GridPane.setVgrow(center, Priority.ALWAYS);
    GridPane.setVgrow(right, Priority.ALWAYS);

    grid.add(left, 0, 0);
    grid.add(center, 1, 0);
    grid.add(right, 2, 0);

    return grid;
  }

  // ──────────────────────────────────────────────────────────
  // Left card — Game Setup
  // ──────────────────────────────────────────────────────────

  private VBox buildLeftCard() {
    final Label setupHdr = lbl(I18n.t("gui.setup.header"), S_SECTION_HDR);

    // Deck selection
    Label deckLbl = lbl(I18n.t("gui.setup.deck"), S_LABEL);
    deckBox.setMaxWidth(Double.MAX_VALUE);
    final VBox deckRow = new VBox(5, deckLbl, deckBox);

    // Modes — each is independent; combinations are valid
    final Label modesHdr = lbl(I18n.t("gui.setup.modes"), S_SECTION_HDR);

    HBox blitzRow = new HBox(8, blitzBox, blitzMinSpinner, lbl(I18n.t("gui.setup.min"), S_LABEL));
    blitzRow.setAlignment(Pos.CENTER_LEFT);

    final VBox modesSection = new VBox(10, blitzRow, riverBox, contestBox);

    // AI time — global thinking-time limit for all AI players
    final Label aiHdr = lbl(I18n.t("gui.setup.ai_header"), S_SECTION_HDR);
    HBox aiTimeRow =
        new HBox(
            8,
            lbl(I18n.t("gui.setup.thinking_time"), S_LABEL),
            aiTimeSpinner,
            lbl(I18n.t("gui.setup.sec"), S_LABEL));
    aiTimeRow.setAlignment(Pos.CENTER_LEFT);

    VBox card = new VBox(14);
    card.setPadding(new Insets(18, 16, 18, 16));
    card.setStyle(S_CARD);
    card.setFillWidth(true);
    card.getChildren()
        .addAll(
            setupHdr,
            woodSep(),
            deckRow,
            woodSep(),
            modesHdr,
            modesSection,
            woodSep(),
            aiHdr,
            aiTimeRow);
    return card;
  }

  // ──────────────────────────────────────────────────────────
  // Center card — Game Description
  // ──────────────────────────────────────────────────────────

  private VBox buildCenterCard() {
    final Label descHdr = lbl(I18n.t("gui.center.about"), S_SECTION_HDR);

    TextArea desc = new TextArea(I18n.t("gui.center.description"));
    desc.setEditable(false);
    desc.setWrapText(true);
    desc.setStyle(
        "-fx-control-inner-background:"
            + C_PARCHMENT_BG
            + ";"
            + " -fx-text-fill:"
            + C_PARCHMENT_FG
            + ";"
            + " -fx-font-size:13px; -fx-font-family:Serif;"
            + " -fx-border-color:"
            + C_WOOD
            + ";"
            + " -fx-border-radius:4; -fx-background-radius:4;");
    VBox.setVgrow(desc, Priority.ALWAYS);

    VBox card = new VBox(12, descHdr, woodSep(), desc);
    card.setPadding(new Insets(18, 20, 18, 20));
    card.setStyle(S_CARD);
    card.setFillWidth(true);
    return card;
  }

  // ──────────────────────────────────────────────────────────
  // Right card — Player Configuration
  // ──────────────────────────────────────────────────────────

  private VBox buildRightCard() {
    final Label header = lbl(I18n.t("gui.players.header"), S_SECTION_HDR);

    HBox numRow = new HBox(10, lbl(I18n.t("gui.players.number"), S_LABEL), numPlayersSpinner);
    numRow.setAlignment(Pos.CENTER_LEFT);

    playerGrid.setHgap(12);
    playerGrid.setVgap(8);

    numPlayersSpinner.valueProperty().addListener((obs, o, n) -> rebuildPlayerGrid(n));
    rebuildPlayerGrid(numPlayersSpinner.getValue());

    VBox card = new VBox(14);
    card.setPadding(new Insets(18, 16, 18, 16));
    card.setStyle(S_CARD);
    card.setFillWidth(true);
    card.getChildren().addAll(header, woodSep(), numRow, playerGrid);
    return card;
  }

  /**
   * Rebuilds the player rows inside {@code playerGrid}. Existing row settings are preserved when
   * the spinner value changes.
   */
  private void rebuildPlayerGrid(int numPlayers) {
    // Snapshot current state so spinner adjustments don't reset user choices
    boolean[] prevAI = new boolean[aiCheckboxes.size()];
    String[] prevStrat = new String[strategyBoxes.size()];
    String[] prevNames = new String[nameFields.size()];
    for (int i = 0; i < aiCheckboxes.size(); i++) {
      prevAI[i] = aiCheckboxes.get(i).isSelected();
      prevStrat[i] = strategyBoxes.get(i).getValue();
    }
    for (int i = 0; i < nameFields.size(); i++) {
      prevNames[i] = nameFields.get(i).getText();
    }

    aiCheckboxes.clear();
    strategyBoxes.clear();
    nameFields.clear();
    playerGrid.getChildren().clear();
    playerGrid.getColumnConstraints().clear();

    playerGrid.add(lbl(I18n.t("gui.players.col.player"), S_MUTED_TXT), 0, 0);
    playerGrid.add(lbl(I18n.t("gui.players.col.ai"), S_MUTED_TXT), 1, 0);
    playerGrid.add(lbl(I18n.t("gui.players.col.strategy"), S_MUTED_TXT), 2, 0);

    for (int i = 0; i < numPlayers; i++) {
      String hex = PlayerColors.hex(i);

      // Coloured dot indicator + editable name field
      Label dotLbl = new Label("■");
      dotLbl.setStyle("-fx-text-fill:" + hex + "; -fx-font-size:14px;");

      String defName =
          i < prevNames.length && !prevNames[i].isBlank() ? prevNames[i] : "Player " + (i + 1);
      TextField nameField = new TextField(defName);
      nameField.setStyle(
          "-fx-text-fill:"
              + hex
              + "; -fx-background-color:#1e3a1e;"
              + " -fx-border-color:#8b4513; -fx-border-width:1;"
              + " -fx-border-radius:3; -fx-background-radius:3;"
              + " -fx-font-size:12px; -fx-padding:3 6;");
      nameField.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(nameField, Priority.ALWAYS);
      nameFields.add(nameField);

      HBox playerCell = new HBox(6, dotLbl, nameField);
      playerCell.setAlignment(Pos.CENTER_LEFT);

      boolean wasAI = i < prevAI.length ? prevAI[i] : baseConfig.isAiPlayer(i);
      final String strat =
          i < prevStrat.length
              ? prevStrat[i]
              : (baseConfig.isAiPlayer(i) ? baseConfig.getAiStrategy(i) : "MiniMax");

      CheckBox aiBox = new CheckBox();
      aiBox.setStyle(S_CB);
      aiBox.setSelected(wasAI);

      ComboBox<String> stratBox = new ComboBox<>();
      stratBox.getItems().addAll(AI_STRATEGIES);
      stratBox.setValue(AI_STRATEGIES.contains(strat) ? strat : "MiniMax");
      stratBox.setDisable(!wasAI);
      stratBox.setStyle(S_COMBO);
      stratBox.setPrefWidth(130);
      aiBox.selectedProperty().addListener((obs, o, n) -> stratBox.setDisable(!n));

      aiCheckboxes.add(aiBox);
      strategyBoxes.add(stratBox);

      playerGrid.add(playerCell, 0, i + 1);
      playerGrid.add(aiBox, 1, i + 1);
      playerGrid.add(stratBox, 2, i + 1);
    }

    ColumnConstraints cc0 = new ColumnConstraints();
    cc0.setMinWidth(120);
    cc0.setHgrow(Priority.SOMETIMES);
    ColumnConstraints cc1 = new ColumnConstraints();
    cc1.setMinWidth(36);
    ColumnConstraints cc2 = new ColumnConstraints();
    cc2.setHgrow(Priority.ALWAYS);
    playerGrid.getColumnConstraints().addAll(cc0, cc1, cc2);
  }

  // ──────────────────────────────────────────────────────────
  // Footer — PLAY button + credits
  // ──────────────────────────────────────────────────────────

  private VBox buildFooter() {
    Button playBtn = new Button(I18n.t("gui.footer.play"));
    playBtn.setPrefHeight(56);
    playBtn.setStyle(S_PLAY_BTN);
    playBtn.setOnAction(e -> handlePlay());

    Button multiBtn = new Button(I18n.t("gui.footer.multiplayer"));
    multiBtn.setPrefHeight(56);
    multiBtn.setStyle(S_MULTI_BTN);
    multiBtn.setOnAction(e -> handleMultiplayer());

    HBox btnRow = new HBox(20, playBtn, multiBtn);
    btnRow.setAlignment(Pos.CENTER);

    String names = String.join("  ·  ", TEAM);
    Label creditsLbl = lbl(I18n.t("gui.footer.credits", names), S_MUTED_TXT);
    creditsLbl.setWrapText(true);

    Separator topLine = new Separator();
    topLine.setStyle("-fx-background-color:" + C_WOOD + ";");

    VBox footer = new VBox(10, topLine, btnRow, creditsLbl);
    footer.setAlignment(Pos.CENTER);
    footer.setPadding(new Insets(14, 40, 18, 40));
    footer.setStyle(S_FOOTER);
    return footer;
  }

  private void handleMultiplayer() {
    if (onLobby != null) {
      onLobby.run();
    }
  }

  // ──────────────────────────────────────────────────────────
  // Play handler
  // ──────────────────────────────────────────────────────────

  private void handlePlay() {
    int numPlayers = numPlayersSpinner.getValue();

    Map<Integer, String> aiMap = new HashMap<>();
    for (int i = 0; i < numPlayers; i++) {
      if (aiCheckboxes.get(i).isSelected()) {
        aiMap.put(i, strategyBoxes.get(i).getValue());
      }
    }

    // Collect custom player names (fall back to "Player N" when blank)
    java.util.List<String> names = new ArrayList<>();
    for (int i = 0; i < numPlayers; i++) {
      String raw = nameFields.get(i).getText().trim();
      names.add(raw.isBlank() ? "Player " + (i + 1) : raw);
    }

    // Deck path from selection; shuffle is always applied
    String deckPath =
        I18n.t("gui.menu.deck.mini").equals(deckBox.getValue()) ? PATH_MINI : PATH_FULL;

    GameConfig newConfig =
        new GameConfig.Builder()
            .saveFilePath(baseConfig.getSaveFilePath())
            .seed(baseConfig.getSeed())
            .verbose(baseConfig.isVerbose())
            .debug(baseConfig.isDebug())
            .guiMode(true)
            .blitzMode(blitzBox.isSelected())
            .blitzTimeMinutes(blitzMinSpinner.getValue())
            .contestMode(contestBox.isSelected())
            .shuffleAlgorithm("fisher-yates")
            .numberOfPlayers(numPlayers)
            .riverMode(riverBox.isSelected())
            .pathOfDeck(deckPath)
            .aiStrategies(aiMap)
            .aiTimeSeconds(aiTimeSpinner.getValue())
            .playerNames(names)
            .build();

    onPlay.accept(newConfig, numPlayers);
  }

  // ──────────────────────────────────────────────────────────
  // Helpers
  // ──────────────────────────────────────────────────────────

  private static Label lbl(String text, String style) {
    Label l = new Label(text);
    l.setStyle(style);
    return l;
  }

  private static Separator woodSep() {
    Separator sep = new Separator();
    sep.setStyle("-fx-background-color:" + C_WOOD + "; -fx-opacity:0.55;");
    return sep;
  }
}
