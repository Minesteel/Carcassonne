package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.config.I18n;
import fr.ubordeaux.pdp.carcassonne.model.GameState;
import fr.ubordeaux.pdp.carcassonne.model.IGameEngine;
import fr.ubordeaux.pdp.carcassonne.model.IPlayer;
import fr.ubordeaux.pdp.carcassonne.model.ITile;
import fr.ubordeaux.pdp.carcassonne.model.TurnPhase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/** Left-side panel showing player info, tile preview, and action buttons. */
final class GameSidePanel {

  private static final int PREVIEW_SIZE = 130;

  private boolean dragEnabled;

  private final VBox playerInfoBox;
  private Label noGameLabel;
  private final Label phaseLabel;
  private final Label networkStatusLabel;
  private final Label pingLabel;
  private final Button pingBtn;
  private final Canvas tilePreview;
  private final Button drawBtn;
  private final Button rotateCounterClockwiseButton;
  private final Button rotateClockwiseButton;
  private final Button skipMeepleBtn;
  private final VBox panel;

  @SuppressWarnings("checkstyle:Indentation")
  GameSidePanel(TurnController turnController) {
    panel = new VBox(10);
    panel.setPadding(new Insets(14, 12, 14, 12));
    panel.setPrefWidth(230);
    panel.setStyle("-fx-background-color:#172817;");

    Label title = new Label(I18n.t("gui.side.title"));
    title.setStyle("-fx-font-size:17px; -fx-font-weight:bold;" + " -fx-text-fill:#f0e060;");

    // Per-player info box (rebuilt on each updatePlayerInfo call)
    playerInfoBox = new VBox(4);
    playerInfoBox.setPadding(new Insets(2, 0, 4, 0));
    noGameLabel = new Label(I18n.t("gui.side.no_game"));
    noGameLabel.setWrapText(true);
    noGameLabel.setStyle("-fx-text-fill:#aaffaa; -fx-font-size:12px;");
    playerInfoBox.getChildren().add(noGameLabel);

    phaseLabel = new Label(I18n.t("gui.side.start_game"));
    phaseLabel.setWrapText(true);
    phaseLabel.setStyle("-fx-text-fill:#ffffcc; -fx-font-size:12px;");

    networkStatusLabel = new Label(I18n.t("gui.net.offline"));
    networkStatusLabel.setWrapText(true);
    networkStatusLabel.setStyle("-fx-text-fill:#ff8877; -fx-font-size:11px;");

    pingLabel = new Label("");
    pingLabel.setStyle("-fx-text-fill:#aaaaaa; -fx-font-size:10px;");

    pingBtn = styledBtn(I18n.t("gui.side.ping_btn"), "#3a4a3a");
    pingBtn.setVisible(false);
    HBox netRow = new HBox(8, networkStatusLabel, pingBtn);
    netRow.setAlignment(Pos.CENTER_LEFT);

    Label tileLbl = new Label(I18n.t("gui.side.tile_label"));
    tileLbl.setStyle("-fx-text-fill:#cccccc; -fx-font-size:11px;");

    tilePreview = new Canvas(PREVIEW_SIZE, PREVIEW_SIZE);
    tilePreview.setOnMousePressed(
        e -> {
          if (dragEnabled) {
            turnController.startTileDrag(e);
          }
        });
    clearTilePreview();

    HBox rotBox = new HBox(8);
    rotBox.setAlignment(Pos.CENTER);
    rotateCounterClockwiseButton = styledBtn(I18n.t("gui.side.rotate_ccw"), "#3a5a3a");
    rotateCounterClockwiseButton.setOnAction(e -> turnController.handleRotateCounterClockwise());
    rotateCounterClockwiseButton.setDisable(true);
    rotateClockwiseButton = styledBtn(I18n.t("gui.side.rotate_cw"), "#3a5a3a");
    rotateClockwiseButton.setOnAction(e -> turnController.handleRotateClockwise());
    rotateClockwiseButton.setDisable(true);
    rotBox.getChildren().addAll(rotateCounterClockwiseButton, rotateClockwiseButton);

    drawBtn = styledBtn(I18n.t("gui.side.draw_btn"), "#2a6a2a");
    drawBtn.setMaxWidth(Double.MAX_VALUE);
    drawBtn.setOnAction(e -> turnController.handleDraw());

    skipMeepleBtn = styledBtn(I18n.t("gui.side.skip_btn"), "#6a2a2a");
    skipMeepleBtn.setMaxWidth(Double.MAX_VALUE);
    skipMeepleBtn.setDisable(true);
    skipMeepleBtn.setOnAction(e -> turnController.handleSkipMeeple());

    panel
        .getChildren()
        .addAll(
            title,
            playerInfoBox,
            phaseLabel,
            netRow,
            pingLabel,
            new Separator(),
            tileLbl,
            tilePreview,
            rotBox,
            new Separator(),
            drawBtn,
            skipMeepleBtn);
  }

  /** Set the ping button action (called by TurnController). */
  void setPingAction(Runnable action) {
    pingBtn.setOnAction(e -> action.run());
  }

  /** Returns the built VBox panel. */
  VBox getPanel() {
    return panel;
  }

  /**
   * Refreshes all static button texts and labels after a language change. Dynamic content (player
   * info, phase) is refreshed by the next {@link #updatePlayerInfo} call from the turn controller.
   */
  void refreshLabels() {
    drawBtn.setText(I18n.t("gui.side.draw_btn"));
    skipMeepleBtn.setText(I18n.t("gui.side.skip_btn"));
    rotateCounterClockwiseButton.setText(I18n.t("gui.side.rotate_ccw"));
    rotateClockwiseButton.setText(I18n.t("gui.side.rotate_cw"));
    // If still showing the initial "no game" state, update the label text
    if (playerInfoBox.getChildren().size() == 1
        && playerInfoBox.getChildren().get(0) == noGameLabel) {
      noGameLabel.setText(I18n.t("gui.side.no_game"));
    }
    clearTilePreview();
  }

  /** Updates the player info and phase labels. */
  void updatePlayerInfo(
      IGameEngine engine, GameState gameState, TurnPhase turnPhase, ITile currentTile) {
    playerInfoBox.getChildren().clear();
    if (engine == null) {
      noGameLabel.setText(I18n.t("gui.side.no_game"));
      playerInfoBox.getChildren().add(noGameLabel);
      phaseLabel.setText(I18n.t("gui.side.start_game_menu"));
      return;
    }

    for (int i = 0; i < engine.getPlayerCount(); i++) {
      IPlayer p = engine.getPlayer(i);
      boolean active = gameState == GameState.IN_GAME && p == engine.whoseTurn();
      String hex = PlayerColors.hex(i);

      // ── Active-player arrow ──────────────────────────────────
      Label arrowLbl = new Label(active ? "▶" : "  ");
      arrowLbl.setStyle("-fx-text-fill:#f0e060; -fx-font-size:12px; -fx-min-width:14;");

      // ── Coloured player dot ──────────────────────────────────
      Label dotLbl = new Label("■");
      dotLbl.setStyle("-fx-text-fill:" + hex + "; -fx-font-size:14px;");

      // ── Name ─────────────────────────────────────────────────
      Label nameLbl = new Label(p.getUserName());
      String nameStyle = "-fx-text-fill:" + hex + "; -fx-font-size:12px;";
      if (active) {
        nameStyle += " -fx-font-weight:bold;";
      }
      nameLbl.setStyle(nameStyle);
      HBox.setHgrow(nameLbl, Priority.ALWAYS);
      nameLbl.setMaxWidth(Double.MAX_VALUE);

      // ── Score ────────────────────────────────────────────────
      Label scoreLbl = new Label(p.getScore() + "pt");
      scoreLbl.setStyle("-fx-text-fill:#ccffcc; -fx-font-size:11px; -fx-min-width:32;");

      // ── Meeples ──────────────────────────────────────────────
      Label meepleLbl = new Label("⚑" + p.getMeeples());
      meepleLbl.setStyle("-fx-text-fill:#aaddff; -fx-font-size:11px; -fx-min-width:26;");

      HBox infoRow = new HBox(4, arrowLbl, dotLbl, nameLbl, scoreLbl, meepleLbl);
      infoRow.setAlignment(Pos.CENTER_LEFT);

      VBox playerRow = new VBox(2, infoRow);
      playerRow.setPadding(new Insets(3, 2, 3, 4));
      if (active) {
        playerRow.setStyle("-fx-background-color:rgba(255,255,180,0.08); -fx-background-radius:3;");
      }

      // ── Blitz timer (per-player, colour-coded by urgency) ────
      long remaining = engine.getBlitzRemainingMs(p);
      if (remaining >= 0) {
        long totalSec = remaining / 1000;
        String timerStr = "⏱ " + String.format("%d:%02d", totalSec / 60, totalSec % 60);
        String timerColor = totalSec < 60 ? "#ff5555" : (totalSec < 120 ? "#ffaa44" : "#88ff88");
        Label timerLbl = new Label(timerStr);
        timerLbl.setStyle("-fx-text-fill:" + timerColor + "; -fx-font-size:11px;");
        timerLbl.setPadding(new Insets(0, 0, 0, 20));
        playerRow.getChildren().add(timerLbl);
      }

      playerInfoBox.getChildren().add(playerRow);
      if (i < engine.getPlayerCount() - 1) {
        Separator sep = new Separator();
        sep.setStyle("-fx-opacity:0.2; -fx-padding:0;");
        playerInfoBox.getChildren().add(sep);
      }
    }

    phaseLabel.setText(phaseLabel(gameState, turnPhase));
  }

  @SuppressWarnings("checkstyle:Indentation")
  private String phaseLabel(GameState gameState, TurnPhase turnPhase) {
    return switch (gameState) {
      case GAME_OVER -> I18n.t("gui.phase.game_over");
      case INIT -> I18n.t("gui.phase.init");
      case IN_GAME -> turnPhaseLabel(turnPhase);
    };
  }

  @SuppressWarnings("checkstyle:Indentation")
  private String turnPhaseLabel(TurnPhase turnPhase) {
    return switch (turnPhase) {
      case AWAIT_DRAW -> I18n.t("gui.phase.draw");
      case AWAIT_PLACE -> I18n.t("gui.phase.place");
      case AWAIT_MEEPLE -> I18n.t("gui.phase.meeple");
    };
  }

  /** Redraws the tile preview canvas. */
  void updateTilePreview(ITile currentTile) {
    GraphicsContext gc = tilePreview.getGraphicsContext2D();
    gc.clearRect(0, 0, PREVIEW_SIZE, PREVIEW_SIZE);
    if (currentTile == null) {
      clearTilePreview();
      return;
    }
    TileRenderer.drawTile(gc, currentTile, 0, 0, PREVIEW_SIZE);
    gc.setFill(Color.rgb(0, 0, 0, 0.55));
    gc.fillRoundRect(3, 3, 70, 20, 6, 6);
    gc.setFill(Color.WHITE);
    gc.setFont(Font.font(11));
    gc.fillText("Rot: " + (currentTile.getRotation() * 90) + "°", 8, 17);
  }

  /** Draws the empty-tile placeholder on the preview canvas. */
  void clearTilePreview() {
    GraphicsContext gc = tilePreview.getGraphicsContext2D();
    gc.setFill(Color.rgb(25, 45, 25));
    gc.fillRoundRect(0, 0, PREVIEW_SIZE, PREVIEW_SIZE, 8, 8);
    gc.setFill(Color.rgb(80, 110, 80));
    gc.setFont(Font.font(12));
    gc.fillText(I18n.t("gui.side.no_tile"), PREVIEW_SIZE / 2.0 - 22, PREVIEW_SIZE / 2.0 + 5);
  }

  /** Enables or disables buttons based on game and turn phase. */
  void updateButtons(GameState gameState, TurnPhase turnPhase) {
    boolean inGame = gameState == GameState.IN_GAME;
    drawBtn.setDisable(!inGame || turnPhase != TurnPhase.AWAIT_DRAW);
    rotateCounterClockwiseButton.setDisable(!inGame || turnPhase != TurnPhase.AWAIT_PLACE);
    rotateClockwiseButton.setDisable(!inGame || turnPhase != TurnPhase.AWAIT_PLACE);
    skipMeepleBtn.setDisable(!inGame || turnPhase != TurnPhase.AWAIT_MEEPLE);
    dragEnabled = inGame && turnPhase == TurnPhase.AWAIT_PLACE;
  }

  private Button styledBtn(String text, String bg) {
    Button b = new Button(text);
    b.setStyle(
        "-fx-background-color:"
            + bg
            + "; -fx-text-fill:white; -fx-font-size:12px;"
            + " -fx-padding:6 10;");
    return b;
  }

  /**
   * Updates the network status label.
   *
   * @param serverRunning true if the local server is running
   * @param clientConnected true if connected to a remote server
   */
  void updateNetworkStatus(boolean serverRunning, boolean clientConnected) {
    updateNetworkStatus(serverRunning, clientConnected, null, null);
  }

  /** Updates the network status label with connection details. */
  void updateNetworkStatus(
      boolean serverRunning, boolean clientConnected, String endpoint, String pingMs) {
    String status;
    String color;
    if (serverRunning && clientConnected) {
      status = I18n.t("gui.net.online_host");
      color = "#88ff88";
    } else if (clientConnected) {
      status = I18n.t("gui.net.online");
      color = "#88ff88";
    } else {
      status = I18n.t("gui.net.offline");
      color = "#ff8877";
    }
    networkStatusLabel.setText(status);
    networkStatusLabel.setStyle("-fx-text-fill:" + color + "; -fx-font-size:11px;");
    pingBtn.setVisible(clientConnected);

    if (clientConnected && endpoint != null) {
      String pingText = endpoint;
      if (pingMs != null) {
        pingText += "  |  ping: " + pingMs;
      }
      pingLabel.setText(pingText);
      pingLabel.setStyle("-fx-text-fill:#88cc88; -fx-font-size:10px;");
    } else if (!clientConnected) {
      pingLabel.setText("");
    }
  }
}
