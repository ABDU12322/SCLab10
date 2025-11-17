package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * Vertices have distinct labels of an immutable type {@code L}.
 * Edges are directed and have non-negative integer weights.
 *
 * <p>PS2 instructions: this is a required ADT interface.
 * You MUST NOT change the specifications or add additional methods.
 *
 * @param <L> type of vertex labels in this graph, must be immutable
 */
public interface Graph<L> {

    /**
     * Create an empty graph.
     *
     * @param <L> type of vertex labels in the graph
     * @return a new empty weighted directed graph
     */
    public static  Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Add a vertex to this graph.
     *
     * @param vertex label for the new vertex
     * @return true if this graph did not already include a vertex
     *         with the given label; otherwise false
     */
    public boolean add(L vertex);

    /**
     * Add, change, or remove a weighted directed edge.
     * If weight > 0 → add or update edge.
     * If weight = 0 → remove edge.
     *
     * @param source label of the source vertex
     * @param target label of the target vertex
     * @param weight non-negative weight
     * @return previous weight of the edge, or 0 if none
     */
    public int set(L source, L target, int weight);

    /**
     * Remove a vertex and all edges touching it.
     *
     * @param vertex label of the vertex to remove
     * @return true if the vertex was present; otherwise false
     */
    public boolean remove(L vertex);

    /**
     * Return all vertices.
     *
     * @return an unmodifiable set of vertex labels
     */
    public Set<L> vertices();

    /**
     * Return source vertices with edges to target.
     *
     * @param target a vertex label
     * @return a map: key = source vertex, value = weight of edge
     */
    public Map<L, Integer> sources(L target);

    /**
     * Return target vertices with edges from source.
     *
     * @param source a vertex label
     * @return a map: key = target vertex, value = weight of edge
     */
    public Map<L, Integer> targets(L source);
}
