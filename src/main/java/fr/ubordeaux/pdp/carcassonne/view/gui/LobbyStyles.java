package fr.ubordeaux.pdp.carcassonne.view.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;

/** Shared style constants and factory methods for the multiplayer lobby UI. */
final class LobbyStyles {

  // ── Colour palette ────────────────────────────────────────────────────────
  static final String C_BG = "#172817";
  static final String C_CARD = "#1e3a1e";
  static final String C_GOLD = "#f0e060";
  static final String C_AMBER = "#d4a843";
  static final String C_WOOD = "#8b4513";
  static final String C_TEXT = "#c8d8c0";
  static final String C_MUTED = "#7a9a7a";

  // ── Reusable styles ───────────────────────────────────────────────────────
  static final String S_SECTION_HDR =
      "-fx-font-size:14px; -fx-font-weight:bold; -fx-text-fill:" + C_AMBER + ";";
  static final String S_LABEL = "-fx-font-size:13px; -fx-text-fill:" + C_TEXT + ";";
  static final String S_CARD =
      "-fx-background-color:"
          + C_CARD
          + ";"
          + " -fx-border-color:"
          + C_WOOD
          + "; -fx-border-width:1;"
          + " -fx-border-radius:6; -fx-background-radius:6;";
  static final String S_BTN =
      "-fx-background-color:#2d5a27; -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:1;"
          + " -fx-border-radius:5; -fx-background-radius:5;";
  static final String S_BTN_DANGER =
      "-fx-background-color:#5a2727; -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:1;"
          + " -fx-border-radius:5; -fx-background-radius:5;";
  static final String S_BTN_BLUE =
      "-fx-background-color:#273d5a; -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:14px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:1;"
          + " -fx-border-radius:5; -fx-background-radius:5;";
  static final String S_PLAY_BTN =
      "-fx-background-color:#2d5a27; -fx-text-fill:"
          + C_GOLD
          + ";"
          + " -fx-font-size:20px; -fx-font-weight:bold; -fx-font-family:Serif;"
          + " -fx-cursor:hand;"
          + " -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:2;"
          + " -fx-border-radius:6; -fx-background-radius:6;";
  static final String S_FOOTER =
      "-fx-background-color:#0e1a0e;"
          + " -fx-border-color:"
          + C_WOOD
          + "; -fx-border-width:1 0 0 0;";
  static final String S_TABLE_HDR =
      "-fx-font-size:12px; -fx-font-weight:bold; -fx-text-fill:" + C_AMBER + ";";
  static final String S_TABLE_CELL = "-fx-font-size:12px; -fx-text-fill:" + C_TEXT + ";";
  static final String S_TABLE_CELL_IDLE =
      "-fx-font-size:12px; -fx-text-fill:#88ff88; -fx-font-weight:bold;";
  static final String S_TABLE_CELL_INGAME =
      "-fx-font-size:12px; -fx-text-fill:#ffaa44; -fx-font-weight:bold;";
  static final String S_TABLE_CELL_AWAY =
      "-fx-font-size:12px; -fx-text-fill:#888888; -fx-font-weight:bold;";
  static final String S_TABLE_CELL_WAITGAME =
      "-fx-font-size:12px; -fx-text-fill:#44aaff; -fx-font-weight:bold;";
  static final String S_BTN_SMALL =
      "-fx-background-color:#2d5a27; -fx-text-fill:"
          + C_GOLD
          + "; -fx-font-size:11px; -fx-cursor:hand; -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:1; -fx-border-radius:3; -fx-background-radius:3;";
  static final String S_BTN_SMALL_DANGER =
      "-fx-background-color:#5a2727; -fx-text-fill:"
          + C_GOLD
          + "; -fx-font-size:11px; -fx-cursor:hand; -fx-border-color:"
          + C_AMBER
          + "; -fx-border-width:1; -fx-border-radius:3; -fx-background-radius:3;";
  static final String S_COMBO = "-fx-background-color:#f5eacb; -fx-text-fill:#2e1a0e;";
  static final String S_CB = "-fx-font-size:13px; -fx-text-fill:" + C_TEXT + ";";

  // ── Game option constants ─────────────────────────────────────────────────
  static final String DECK_FULL = "Full deck";
  static final String DECK_MINI = "Mini deck (test)";
  static final String PATH_FULL = "json/basic_deck.json";
  static final String PATH_MINI = "json/mini_deck.json";

  private LobbyStyles() {}

  static Label lbl(String text, String style) {
    Label l = new Label(text);
    l.setStyle(style);
    return l;
  }

  static Separator woodSep() {
    Separator sep = new Separator();
    sep.setStyle("-fx-background-color:" + C_WOOD + "; -fx-opacity:0.55;");
    return sep;
  }

  static Button mkBtn(String text, String style) {
    Button btn = new Button(text);
    btn.setStyle(style);
    return btn;
  }

  static void showError(String msg) {
    new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
  }
}
