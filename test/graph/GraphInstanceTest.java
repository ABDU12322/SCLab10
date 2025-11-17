package graph;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.Map;
import java.util.Set;

public abstract class GraphInstanceTest {

    /** Each concrete subclass must implement this. */
    public abstract Graph<String> emptyInstance();

    @Test
    public void testInitialVerticesEmpty() {
        Graph<String> g = emptyInstance();
        assertTrue("Vertices should be empty initially", g.vertices().isEmpty());
    }

    @Test
    public void testAddVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.vertices().contains("A"));
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testPreventDuplicateVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("A");  // duplicate
        assertEquals("Duplicate vertex should not be added", 1, g.vertices().size());
    }

    @Test
    public void testRemoveVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.remove("A");
        assertFalse(g.vertices().contains("A"));
        assertTrue("Removing a vertex should remove its edges", g.sources("A").isEmpty());
    }

    @Test
    public void testAddEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.set("A", "B", 5);  // add edge
        assertEquals(Integer.valueOf(5), g.targets("A").get("B"));
        assertEquals(Integer.valueOf(5), g.sources("B").get("A"));
    }

    @Test
    public void testUpdateEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.set("A", "B", 5);
        g.set("A", "B", 10);  // update edge
        assertEquals(Integer.valueOf(10), g.targets("A").get("B"));
    }

    @Test
    public void testRemoveEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.set("A", "B", 5);
        g.set("A", "B", 0);  // remove edge
        assertFalse(g.targets("A").containsKey("B"));
        assertFalse(g.sources("B").containsKey("A"));
    }

    @Test
    public void testVerticesList() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        Set<String> vertices = g.vertices();
        assertTrue(vertices.contains("A"));
        assertTrue(vertices.contains("B"));
        assertEquals(2, vertices.size());
    }

    @Test
    public void testEdgeSourcesAndTargets() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        g.set("A", "B", 5);
        g.set("C", "B", 3);

        Map<String, Integer> sourcesB = g.sources("B");
        Map<String, Integer> targetsA = g.targets("A");

        assertEquals(2, sourcesB.size());
        assertTrue(sourcesB.containsKey("A"));
        assertTrue(sourcesB.containsKey("C"));

        assertEquals(1, targetsA.size());
        assertTrue(targetsA.containsKey("B"));
    }

}
