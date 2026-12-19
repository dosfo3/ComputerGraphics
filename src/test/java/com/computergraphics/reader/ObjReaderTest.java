package com.computergraphics.reader;

import com.computergraphics.model.Model;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ObjReaderTest {

    @Test
    void shouldReadSimpleTriangle() throws IOException {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f 1 2 3
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(3, model.getVertexCount());
        assertEquals(1, model.getPolygonCount());

        assertEquals(
                Arrays.asList(0, 1, 2),
                model.getPolygons().get(0).getVertexIndices()
        );
    }

    @Test
    void shouldReadTextureCoordinatesAndNormals() throws IOException {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                vt 0 0
                vt 1 0
                vt 0 1
                vn 0 0 1
                f 1/1/1 2/2/1 3/3/1
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(3, model.getTextureCoordinates().size());
        assertEquals(1, model.getNormals().size());

        assertEquals(
                Arrays.asList(0, 1, 2),
                model.getPolygons().get(0).getTextureCoordinateIndices()
        );

        assertEquals(
                Arrays.asList(0, 0, 0),
                model.getPolygons().get(0).getNormalIndices()
        );
    }

    @Test
    void shouldReadNegativeIndices() throws IOException {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f -3 -2 -1
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(
                Arrays.asList(0, 1, 2),
                model.getPolygons().get(0).getVertexIndices()
        );
    }

    @Test
    void shouldReadPolygonWithFourVertices() throws IOException {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 1 1 0
                v 0 1 0
                f 1 2 3 4
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(1, model.getPolygonCount());

        assertEquals(
                Arrays.asList(0, 1, 2, 3),
                model.getPolygons().get(0).getVertexIndices()
        );
    }

    @Test
    void shouldReadPolygonWithoutTextureCoordinates() throws IOException {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                vn 0 0 1
                f 1//1 2//1 3//1
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(
                Arrays.asList(0, 0, 0),
                model.getPolygons().get(0).getNormalIndices()
        );

        assertTrue(
                model.getPolygons().get(0)
                        .getTextureCoordinateIndices().isEmpty()
        );
    }

    @Test
    void shouldIgnoreCommentsAndEmptyLines() throws IOException {
        String obj = """
                # Это комментарий

                v 0 0 0
                v 1 0 0
                v 0 1 0

                # Полигон
                f 1 2 3 # Конец строки
                """;

        Model model = ObjReader.read(new StringReader(obj));

        assertEquals(3, model.getVertexCount());
        assertEquals(1, model.getPolygonCount());
    }

    @Test
    void shouldThrowExceptionForZeroIndex() {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f 0 2 3
                """;

        assertThrows(
                IOException.class,
                () -> ObjReader.read(new StringReader(obj))
        );
    }

    @Test
    void shouldThrowExceptionForIndexOutOfBounds() {
        String obj = """
                v 0 0 0
                v 1 0 0
                v 0 1 0
                f 1 2 10
                """;

        assertThrows(
                IOException.class,
                () -> ObjReader.read(new StringReader(obj))
        );
    }

    @Test
    void shouldThrowExceptionForInvalidCoordinate() {
        String obj = """
                v abc 0 0
                """;

        assertThrows(
                IOException.class,
                () -> ObjReader.read(new StringReader(obj))
        );
    }

    @Test
    void shouldThrowExceptionForPolygonWithLessThanThreeVertices() {
        String obj = """
                v 0 0 0
                v 1 0 0
                f 1 2
                """;

        assertThrows(
                IOException.class,
                () -> ObjReader.read(new StringReader(obj))
        );
    }
}