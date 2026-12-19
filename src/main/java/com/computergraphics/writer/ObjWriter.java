package com.computergraphics.writer;

import com.computergraphics.model.Model;
import com.computergraphics.model.Normal;
import com.computergraphics.model.Polygon;
import com.computergraphics.model.TextureCoordinate;
import com.computergraphics.model.Vertex;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Сохраняет трёхмерные модели в файлы формата OBJ.
 */
public class ObjWriter {

    /**
     * Сохраняет модель в указанный файл.
     */
    public static void write(Model model, Path path) throws IOException {
        if (model == null) {
            throw new IllegalArgumentException("Модель не задана");
        }

        if (path == null) {
            throw new IllegalArgumentException("Путь к файлу не задан");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {
            write(model, writer);
        }
    }

    /**
     * Записывает модель в переданный поток символов.
     * Поток принадлежит вызывающему коду и здесь не закрывается.
     */
    public static void write(Model model, Writer destination)
            throws IOException {

        if (model == null) {
            throw new IllegalArgumentException("Модель не задана");
        }

        if (destination == null) {
            throw new IllegalArgumentException("Источник записи не задан");
        }

        BufferedWriter writer = destination instanceof BufferedWriter
                ? (BufferedWriter) destination
                : new BufferedWriter(destination);

        for (Vertex vertex : model.getVertices()) {
            writer.write("v "
                    + vertex.getX() + " "
                    + vertex.getY() + " "
                    + vertex.getZ());
            writer.newLine();
        }

        for (TextureCoordinate coordinate : model.getTextureCoordinates()) {
            writer.write("vt "
                    + coordinate.getU() + " "
                    + coordinate.getV());
            writer.newLine();
        }

        for (Normal normal : model.getNormals()) {
            writer.write("vn "
                    + normal.getX() + " "
                    + normal.getY() + " "
                    + normal.getZ());
            writer.newLine();
        }

        for (Polygon polygon : model.getPolygons()) {
            writePolygon(writer, polygon);
        }

        writer.flush();
    }

    /**
     * Записывает один полигон.
     */
    private static void writePolygon(
            BufferedWriter writer,
            Polygon polygon
    ) throws IOException {

        writer.write("f");

        boolean hasTextureCoordinates =
                !polygon.getTextureCoordinateIndices().isEmpty();

        boolean hasNormals =
                !polygon.getNormalIndices().isEmpty();

        for (int i = 0; i < polygon.getVertexIndices().size(); i++) {
            int vertexIndex = polygon.getVertexIndices().get(i);

            writer.write(" " + (vertexIndex + 1));

            if (hasTextureCoordinates || hasNormals) {
                writer.write("/");
            }

            if (hasTextureCoordinates) {
                int textureIndex =
                        polygon.getTextureCoordinateIndices().get(i);

                if (textureIndex != -1) {
                    writer.write(String.valueOf(textureIndex + 1));
                }
            }

            if (hasNormals) {
                writer.write("/");

                int normalIndex =
                        polygon.getNormalIndices().get(i);

                if (normalIndex != -1) {
                    writer.write(String.valueOf(normalIndex + 1));
                }
            }
        }

        writer.newLine();
    }}