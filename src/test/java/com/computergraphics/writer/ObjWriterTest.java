package com.computergraphics.writer;

import com.computergraphics.model.Model;
import com.computergraphics.model.Normal;
import com.computergraphics.model.Polygon;
import com.computergraphics.model.TextureCoordinate;
import com.computergraphics.model.Vertex;
import com.computergraphics.reader.ObjReader;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class ObjWriterTest {

    @Test
    void shouldWriteVerticesAndPolygon() throws IOException {
        Model model = createSimpleModel();
        StringWriter output = new StringWriter();

        ObjWriter.write(model, output);

        String result = output.toString();

        assertTrue(result.contains("v 0.0 0.0 0.0"));
        assertTrue(result.contains("v 1.0 0.0 0.0"));
        assertTrue(result.contains("v 0.0 1.0 0.0"));
        assertTrue(result.contains("f 1 2 3"));
    }

    @Test
    void shouldWriteTextureCoordinatesAndNormals() throws IOException {
        Model model = new Model(
                Arrays.asList(
                        new Vertex(0, 0, 0),
                        new Vertex(1, 0, 0),
                        new Vertex(0, 1, 0)
                ),
                Collections.singletonList(
                        new Polygon(
                                Arrays.asList(0, 1, 2),
                                Arrays.asList(0, 1, 2),
                                Arrays.asList(0, 0, 0)
                        )
                ),
                Arrays.asList(
                        new TextureCoordinate(0, 0),
                        new TextureCoordinate(1, 0),
                        new TextureCoordinate(0, 1)
                ),
                Collections.singletonList(new Normal(0, 0, 1))
        );

        StringWriter output = new StringWriter();

        ObjWriter.write(model, output);

        String result = output.toString();

        assertTrue(result.contains("vt 0.0 0.0"));
        assertTrue(result.contains("vn 0.0 0.0 1.0"));
        assertTrue(result.contains("f 1/1/1 2/2/1 3/3/1"));
    }

    @Test
    void shouldWritePolygonWithoutTextureCoordinates() throws IOException {
        Model model = new Model(
                Arrays.asList(
                        new Vertex(0, 0, 0),
                        new Vertex(1, 0, 0),
                        new Vertex(0, 1, 0)
                ),
                Collections.singletonList(
                        new Polygon(
                                Arrays.asList(0, 1, 2),
                                Collections.emptyList(),
                                Arrays.asList(0, 0, 0)
                        )
                ),
                Collections.emptyList(),
                Collections.singletonList(new Normal(0, 0, 1))
        );

        StringWriter output = new StringWriter();

        ObjWriter.write(model, output);

        assertTrue(output.toString().contains("f 1//1 2//1 3//1"));
    }

    @Test
    void shouldReadModelAfterWriting() throws IOException {
        Model original = createSimpleModel();
        StringWriter output = new StringWriter();

        ObjWriter.write(original, output);

        Model loaded = ObjReader.read(new StringReader(output.toString()));

        assertEquals(original.getVertexCount(), loaded.getVertexCount());
        assertEquals(original.getPolygonCount(), loaded.getPolygonCount());

        for (int i = 0; i < original.getVertexCount(); i++) {
            Vertex first = original.getVertices().get(i);
            Vertex second = loaded.getVertices().get(i);

            assertEquals(first.getX(), second.getX(), 0.000001);
            assertEquals(first.getY(), second.getY(), 0.000001);
            assertEquals(first.getZ(), second.getZ(), 0.000001);
        }

        assertEquals(
                original.getPolygons().get(0).getVertexIndices(),
                loaded.getPolygons().get(0).getVertexIndices()
        );
    }

    @Test
    void shouldThrowExceptionForNullModel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ObjWriter.write(null, new StringWriter())
        );
    }

    private Model createSimpleModel() {
        return new Model(
                Arrays.asList(
                        new Vertex(0, 0, 0),
                        new Vertex(1, 0, 0),
                        new Vertex(0, 1, 0)
                ),
                Collections.singletonList(
                        new Polygon(
                                Arrays.asList(0, 1, 2),
                                Collections.emptyList(),
                                Collections.emptyList()
                        )
                ),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }
}