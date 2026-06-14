package fr.ubordeaux.pdp.carcassonne.view.gui;

import fr.ubordeaux.pdp.carcassonne.model.Move;

/** Callback interface for board interaction events from the GameBoardPane. */
public interface BoardInteractionListener {

  /**
   * Called when the user clicks a valid tile placement position.
   *
   * @param move the selected move
   */
  void onTilePlaced(Move move);

  /**
   * Called when the user clicks a meeple zone.
   *
   * @param side the side index (0=N, 1=E, 2=S, 3=W, 4=monastery)
   * @param param the param within the side
   */
  void onMeeplePlaced(int side, int param);
}
