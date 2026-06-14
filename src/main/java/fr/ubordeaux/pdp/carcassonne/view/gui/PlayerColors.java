package fr.ubordeaux.pdp.carcassonne.view.gui;

/** Shared player colour palette used across main menu and in-game side panel. */
final class PlayerColors {

  /** Hex colour codes for up to 8 players. */
  static final String[] HEX = {
    "#e06060", "#6090e0", "#60bb60", "#e0b040",
    "#b060e0", "#40c0c0", "#e08040", "#e060a0"
  };

  /**
   * Returns the hex colour string for player {@code i}, wrapping if {@code i >= 8}.
   *
   * @param i player index (0-based)
   * @return CSS hex colour string, e.g. {@code "#e06060"}
   */
  static String hex(int i) {
    return HEX[i % HEX.length];
  }

  private PlayerColors() {}
}
