/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights 
 * reserved. Redistribution of original or derived work requires 
 * permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices, edges) = a directed weighted graph whose vertices are 
     *   exactly the elements of 'vertices', and whose edges are exactly the 
     *   Edge objects in 'edges'. Each Edge(source,target,weight) represents a 
     *   directed edge from source to target with given positive weight.
     *
     * Representation invariant:
     *   - vertices contains no null
     *   - edges contains no null
     *   - every edge’s source and target are in vertices
     *   - no two edges have the same (source, target) pair
     *   - all edge weights > 0
     *
     * Safety from rep exposure:
     *   - vertices() returns an unmodifiable defensive copy
     *   - sources() & targets() return new maps, not the internal structures
     *   - Edge fields are private, final, and immutable
     *   - The internal lists/sets are never exposed directly
     */

    /** Constructor */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Checks the representation invariant */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;

        for (String v : vertices) {
            assert v != null;
        }

        // Check edges validity
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;

            String key = e.getSource() + "->" + e.getTarget();
            assert !seenPairs.contains(key);
            seenPairs.add(key);
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) return false;
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) 
            throw new IllegalArgumentException("Null vertex");

        if (weight < 0)
            throw new IllegalArgumentException("Weight cannot be negative");

        // Ensure vertices exist
        vertices.add(source);
        vertices.add(target);

        // Search for existing edge
        Edge existing = null;
        for (Edge e : edges) {
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                existing = e;
                break;
            }
        }

        int previousWeight = (existing == null) ? 0 : existing.getWeight();

        if (weight == 0) {
            // Remove edge if exists
            if (existing != null) {
                edges.remove(existing);
            }
        } else {
            // Add or replace edge
            if (existing != null) {
                edges.remove(existing);
            }
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.contains(vertex)) return false;

        vertices.remove(vertex);

        // Remove all edges involving this vertex
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Vertices: " + vertices + "\nEdges:\n");
        for (Edge e : edges) {
            sb.append("  ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Immutable edge class used only inside ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    /*
     * Abstraction function:
     *   AF(source, target, weight) = a directed weighted edge from source 
     *   to target with 'weight'.
     *
     * Representation invariant:
     *   - source != null
     *   - target != null
     *   - weight > 0
     *
     * Safety from rep exposure:
     *   - All fields are private and final
     *   - No mutable objects are exposed
     *   - No setters exist
     */

    public Edge(String source, String target, int weight) {
        if (source == null || target == null)
            throw new IllegalArgumentException("Source/target cannot be null");
        if (weight <= 0)
            throw new IllegalArgumentException("Weight must be positive");

        this.source = source;
        this.target = target;
        this.weight = weight;

        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight > 0;
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
