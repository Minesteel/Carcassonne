package fr.ubordeaux.pdp.carcassonne.view.gui;

import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_GOLD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_MUTED;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_TEXT;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.C_WOOD;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_BLUE;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_BTN_DANGER;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.S_SECTION_HDR;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.lbl;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.mkBtn;
import static fr.ubordeaux.pdp.carcassonne.view.gui.LobbyStyles.showError;

import fr.ubordeaux.pdp.carcassonne.net.NetworkService;
import fr.ubordeaux.pdp.carcassonne.net.server.ServerStateManager;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Self-contained invitation panel for the multiplayer lobby. Handles sending, receiving, accepting,
 * declining and cancelling invitations, as well as the away/back status toggle.
 */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
class InvitationPane extends VBox {

  private final NetworkService networkService;
  private final Supplier<ServerStateManager> stateSupplier;
  private final Supplier<List<String[]>> cachedPlayersSupplier;

  private final VBox card;
  private final Label statusLabel;
  private final Label detailLabel;
  private final Button acceptBtn;
  private final Button declineBtn;
  private final Button cancelBtn;
  private final Button awayBtn;
  private final Button backBtn;

  InvitationPane(
      NetworkService networkService,
      Supplier<ServerStateManager> stateSupplier,
      Supplier<List<String[]>> cachedPlayersSupplier) {
    super(8);
    this.networkService = networkService;
    this.stateSupplier = stateSupplier;
    this.cachedPlayersSupplier = cachedPlayersSupplier;
    setPadding(new Insets(4));

    final Label hdr = lbl("Invitations", S_SECTION_HDR);

    statusLabel = new Label("No pending invitation");
    statusLabel.setStyle(
        "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:" + C_MUTED + ";");
    statusLabel.setWrapText(true);
    detailLabel = new Label("");
    detailLabel.setStyle("-fx-font-size:12px; -fx-text-fill:" + C_TEXT + ";");
    detailLabel.setWrapText(true);
    detailLabel.setVisible(false);

    acceptBtn = mkBtn("✔ Accept", S_BTN);
    acceptBtn.setVisible(false);
    acceptBtn.setOnAction(e -> handleAccept());
    declineBtn = mkBtn("✘ Decline", S_BTN_DANGER);
    declineBtn.setVisible(false);
    declineBtn.setOnAction(e -> handleDecline());
    cancelBtn = mkBtn("✘ Cancel", S_BTN_DANGER);
    cancelBtn.setVisible(false);
    cancelBtn.setOnAction(e -> handleCancel());

    HBox actionRow = new HBox(8, acceptBtn, declineBtn, cancelBtn);
    actionRow.setAlignment(Pos.CENTER_LEFT);

    card = new VBox(6, statusLabel, detailLabel, actionRow);
    card.setPadding(new Insets(10, 12, 10, 12));
    resetCard();

    awayBtn = mkBtn("🌙 Away", S_BTN_BLUE);
    awayBtn.setOnAction(e -> handleAway());
    backBtn = mkBtn("☀ Back (Idle)", S_BTN);
    backBtn.setOnAction(e -> handleBack());
    backBtn.setVisible(false);

    HBox statusBtnRow = new HBox(8, awayBtn, backBtn);
    statusBtnRow.setAlignment(Pos.CENTER_LEFT);

    getChildren().addAll(hdr, card, statusBtnRow);
  }

  // ── Listener callbacks (must be called on the FX Application Thread) ──────

  void onInvitationReceived(String fromName, String fromId, long expiresSec) {
    statusLabel.setText("✉ Invitation received!");
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#44ff44;");
    detailLabel.setText(
        "From: " + fromName + "  (ID: " + fromId + ")\nExpires in " + expiresSec + "s");
    detailLabel.setVisible(true);
    card.setStyle(
        "-fx-background-color:#1a3a1a; -fx-border-color:#44ff44;"
            + " -fx-border-width:2; -fx-border-radius:6; -fx-background-radius:6;");
    acceptBtn.setVisible(true);
    declineBtn.setVisible(true);
    cancelBtn.setVisible(false);
  }

  void onInvitationAccepted() {
    statusLabel.setText("✔ Invitation accepted! Starting game...");
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#44ff44;");
    detailLabel.setVisible(false);
    card.setStyle(
        "-fx-background-color:#1a3a1a; -fx-border-color:#44ff44;"
            + " -fx-border-width:2; -fx-border-radius:6; -fx-background-radius:6;");
    hideAllButtons();
  }

  void onInvitationDeclined(String byName) {
    String who = (byName != null && !byName.isEmpty()) ? " by " + byName : "";
    statusLabel.setText("✘ Invitation declined" + who);
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#ff6644;");
    detailLabel.setVisible(false);
    resetCard();
    hideAllButtons();
  }

  void onInvitationCancelled(String byName) {
    String who = (byName != null && !byName.isEmpty()) ? " by " + byName : "";
    statusLabel.setText("✘ Invitation cancelled" + who);
    statusLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#ff6644;");
    detailLabel.setVisible(false);
    resetCard();
    hideAllButtons();
  }

  void onInvitationExpired() {
    statusLabel.setText("⏰ Invitation expired");
    statusLabel.setStyle(
        "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#ff6644;");
    detailLabel.setVisible(false);
    resetCard();
    hideAllButtons();
  }

  // ── Public: invite a player ───────────────────────────────────────────────

  void handleInvitePlayer(String playerId) {
    if (!networkService.isConnected()) {
      showError("Not connected to a server.");
      return;
    }
    String targetName = resolvePlayerName(playerId);
    final String displayName = targetName;

    asyncSend(
        "send-invitation",
        () -> networkService.sendInvitation(playerId),
        response -> {
          if (response.startsWith("OK")) {
            statusLabel.setText("✉ Invitation sent!");
            statusLabel.setStyle(
                "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:" + C_GOLD + ";");
            detailLabel.setText(
                "To: " + displayName + "  (ID: " + playerId + ")\nWaiting for response...");
            detailLabel.setVisible(true);
            card.setStyle(
                "-fx-background-color:#2a2a1a; -fx-border-color:"
                    + C_GOLD
                    + "; -fx-border-width:2; -fx-border-radius:6; -fx-background-radius:6;");
            cancelBtn.setVisible(true);
            acceptBtn.setVisible(false);
            declineBtn.setVisible(false);
          } else {
            showError("Invitation failed: " + response);
          }
        },
        "Failed to send invitation");
  }

  // ── Private handlers ──────────────────────────────────────────────────────

  private void handleAccept() {
    asyncSend(
        "accept-invitation",
        () -> networkService.sendAccept(),
        response -> {
          if (response.startsWith("OK")) {
            statusLabel.setText("✔ Accepted! Starting game...");
            statusLabel.setStyle(
                "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#44ff44;");
            detailLabel.setVisible(false);
            acceptBtn.setVisible(false);
            declineBtn.setVisible(false);
          } else {
            showError("Accept failed: " + response);
          }
        },
        "Accept failed");
  }

  private void handleDecline() {
    asyncSend(
        "decline-invitation",
        () -> networkService.sendDecline(),
        response -> {
          if (response.startsWith("OK")) {
            statusLabel.setText("✘ Invitation declined.");
            statusLabel.setStyle(
                "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#ff6644;");
            detailLabel.setVisible(false);
            resetCard();
            hideAllButtons();
          } else {
            showError("Decline failed: " + response);
          }
        },
        "Decline failed");
  }

  private void handleCancel() {
    asyncSend(
        "cancel-invitation",
        () -> networkService.sendCancel(),
        response -> {
          if (response.startsWith("OK")) {
            statusLabel.setText("✘ Invitation cancelled.");
            statusLabel.setStyle(
                "-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#ff6644;");
            detailLabel.setVisible(false);
            resetCard();
            cancelBtn.setVisible(false);
          } else {
            showError("Cancel failed: " + response);
          }
        },
        "Cancel failed");
  }

  private void handleAway() {
    asyncSend(
        "send-away",
        () -> networkService.sendAway(),
        response -> {
          if (response.startsWith("OK")) {
            awayBtn.setVisible(false);
            backBtn.setVisible(true);
          } else {
            showError("Away failed: " + response);
          }
        },
        "Away failed");
  }

  private void handleBack() {
    asyncSend(
        "send-back",
        () -> networkService.sendBack(),
        response -> {
          if (response.startsWith("OK")) {
            backBtn.setVisible(false);
            awayBtn.setVisible(true);
          } else {
            showError("Back failed: " + response);
          }
        },
        "Back failed");
  }

  // ── Utilities ─────────────────────────────────────────────────────────────

  private void resetCard() {
    card.setStyle(
        "-fx-background-color:#1a2e1a; -fx-border-color:"
            + C_WOOD
            + "; -fx-border-width:1; -fx-border-radius:6; -fx-background-radius:6;");
  }

  private void hideAllButtons() {
    acceptBtn.setVisible(false);
    declineBtn.setVisible(false);
    cancelBtn.setVisible(false);
  }

  private String resolvePlayerName(String playerId) {
    ServerStateManager state = stateSupplier.get();
    if (state != null) {
      var p = state.findPlayer(playerId);
      if (p.isPresent()) {
        return p.get().getPlayerName();
      }
    }
    List<String[]> cached = cachedPlayersSupplier.get();
    if (cached != null) {
      for (String[] rp : cached) {
        if (rp[0].equals(playerId)) {
          return rp[1];
        }
      }
    }
    return playerId;
  }

  @FunctionalInterface
  private interface IoSupplier {
    String get() throws IOException;
  }

  private void asyncSend(
      String threadName, IoSupplier action, Consumer<String> onSuccess, String errorPrefix) {
    Thread t = new Thread(
        () -> {
          try {
            String response = action.get();
            Platform.runLater(() -> onSuccess.accept(response));
          } catch (IOException e) {
            Platform.runLater(() -> showError(errorPrefix + ": " + e.getMessage()));
          }
        },
        threadName);
    t.setDaemon(true);
    t.start();
  }
}
