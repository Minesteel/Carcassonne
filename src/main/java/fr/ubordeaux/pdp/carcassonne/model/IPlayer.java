package fr.ubordeaux.pdp.carcassonne.model;

/** Defines the contract for a player participating in the Carcassonne game. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IPlayer {

  int getScore();

  void addScore(int score);

  void removeScore(int score);

  boolean useMeeple();

  void retrieveMeeple();

  int getMeeples();

  boolean hasMeeples();

  String getUserName();
}
