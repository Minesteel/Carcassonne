package fr.ubordeaux.pdp.carcassonne.model;

/** Represents a tile placement move, defined by a reference tile ID, a side, and a rotation. */
public record Move(int idTile, int side, int rotation) {}
