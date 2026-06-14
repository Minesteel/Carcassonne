package fr.ubordeaux.pdp.carcassonne.model.graph;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("checkstyle:MissingJavadocType")
public class AdjacencyListTest {

  private IAdjacencyList<Integer> graph;

  @BeforeEach
  public void setup() {
    graph = new AdjacencyList<>();
  }

  @AfterEach
  public void tearDown() {
    graph.clearGraph();
  }

  @Test
  public void testAdjacencyList() {

    graph.addEdge(0, 1);
    graph.addEdge(0, 2);
    graph.addEdge(1, 3);
    graph.addEdge(2, 3);
    graph.addEdge(3, 4);
    graph.addEdge(5, 6);

    assert graph.getNeighbors(0).contains(1);
    assert graph.getNeighbors(0).contains(2);
    assert graph.getNeighbors(1).contains(0);
    assert graph.getNeighbors(1).contains(3);
    assert graph.getNeighbors(2).contains(0);
    assert graph.getNeighbors(2).contains(3);
    assert graph.getNeighbors(3).contains(1);
    assert graph.getNeighbors(3).contains(2);
    assert graph.getNeighbors(3).contains(4);
    assert graph.getNeighbors(4).contains(3);

    assert graph.getConnectedComponents(0).contains(0);
    assert graph.getConnectedComponents(0).contains(1);
    assert graph.getConnectedComponents(0).contains(2);
    assert graph.getConnectedComponents(0).contains(3);
    assert graph.getConnectedComponents(0).contains(4);
    assert graph.getConnectedComponents(5).contains(5);
    assert graph.getConnectedComponents(5).contains(6);
  }
}
