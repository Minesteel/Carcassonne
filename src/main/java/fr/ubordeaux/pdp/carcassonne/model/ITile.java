package fr.ubordeaux.pdp.carcassonne.model;

/** Defines the contract for a Carcassonne tile with sides, rotation, and feature attributes. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface ITile {

  SideType getSide(int direction);

  void setRotation(int rotation);

  int getRotation();

  boolean areConnected(int sideA, int sideB);

  boolean hasBanner();

  boolean hasMonastery();

  boolean isStreamTile();

  int getId();

  void setId(int id);

  String getEncoding();
}
