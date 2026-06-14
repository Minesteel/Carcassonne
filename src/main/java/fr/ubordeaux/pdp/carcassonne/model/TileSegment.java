package fr.ubordeaux.pdp.carcassonne.model;

/** Identifies a specific segment of a tile by tile ID, side index, and parameter. */
public record TileSegment(int tileId, int side, int param) {}
