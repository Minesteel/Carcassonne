package fr.ubordeaux.pdp.carcassonne.model.graph;

import java.util.Set;

/** Defines the contract for a generic undirected adjacency list graph structure. */
@SuppressWarnings("checkstyle:AbbreviationAsWordInName")
public interface IAdjacencyList<T> {

  /** Adds a node to the graph if it does not already exist. */
  void addNode(T node);

  /** Creates an undirected edge between two nodes. */
  void addEdge(T node1, T node2);

  /** Removes a node from the graph. */
  void removeNode(T node);

  /** Removes an undirected edge between two nodes. */
  void removeEdge(T node1, T node2);

  /** Returns the neighbors of a given node. */
  Set<T> getNeighbors(T node);

  /** Returns all nodes present in the graph. */
  public Set<T> getAllNodes();

  /** Search algorithm to extract a connected component (an entire region). */
  Set<T> getConnectedComponents(T targetNode);

  void clearGraph();
}
