package com.computergraphics.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void shouldRemovePolygon() {
        Model model = createModel();

        model.removePolygon(0);

        assertEquals(1, model.getPolygonCount());
        assertEquals(4, model.getVertexCount());
    }

    @Test
    void shouldRemoveVertexAndConnectedPolygons() {
        Model model = createModel();

        model.removeVertex(0);

        assertEquals(3, model.getVertexCount());
        assertEquals(0, model.getPolygonCount());
    }

    @Test
    void shouldUpdateVertexIndicesAfterRemoval() {
        Model model = createModel();

        model.removeVertex(1);

        assertEquals(
                Arrays.asList(0, 1, 2),
                model.getPolygons().get(0).getVertexIndices()
        );
    }

    @Test
    void shouldThrowExceptionForInvalidVertexIndex() {
        Model model = createModel();

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> model.removeVertex(10)
        );
    }

    @Test
    void shouldThrowExceptionForInvalidPolygonIndex() {
        Model model = createModel();

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> model.removePolygon(10)
        );
    }

    private Model createModel() {
        return new Model(
                Arrays.asList(
                        new Vertex(0, 0, 0),
                        new Vertex(1, 0, 0),
                        new Vertex(1, 1, 0),
                        new Vertex(0, 1, 0)
                ),
                Arrays.asList(
                        new Polygon(
                                Arrays.asList(0, 1, 2),
                                Collections.emptyList(),
                                Collections.emptyList()
                        ),
                        new Polygon(
                                Arrays.asList(0, 2, 3),
                                Collections.emptyList(),
                                Collections.emptyList()
                        )
                ),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }
}