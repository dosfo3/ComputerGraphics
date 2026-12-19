package com.computergraphics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Model {

    private final List<Vertex> vertices;
    private final List<Polygon> polygons;
    private final List<TextureCoordinate> textureCoordinates;
    private final List<Normal> normals;

    public Model(
            List<Vertex> vertices,
            List<Polygon> polygons,
            List<TextureCoordinate> textureCoordinates,
            List<Normal> normals
    ) {
        if (vertices == null || polygons == null
                || textureCoordinates == null || normals == null) {
            throw new IllegalArgumentException(
                    "Списки данных модели не должны быть null"
            );
        }

        this.vertices = new ArrayList<>(vertices);
        this.polygons = new ArrayList<>(polygons);
        this.textureCoordinates = new ArrayList<>(textureCoordinates);
        this.normals = new ArrayList<>(normals);

        validatePolygons();
    }

    private void validatePolygons() {
        for (Polygon polygon : polygons) {
            if (polygon == null) {
                throw new IllegalArgumentException(
                        "Модель не должна содержать null-полигоны"
                );
            }

            for (int index : polygon.getVertexIndices()) {
                if (index < 0 || index >= vertices.size()) {
                    throw new IllegalArgumentException(
                            "Полигон содержит некорректный индекс вершины: " + index
                    );
                }
            }

            validateOptionalIndices(
                    polygon.getTextureCoordinateIndices(),
                    textureCoordinates.size(),
                    "текстурной координаты"
            );

            validateOptionalIndices(
                    polygon.getNormalIndices(),
                    normals.size(),
                    "нормали"
            );
        }
    }

    private void validateOptionalIndices(
            List<Integer> indices,
            int dataSize,
            String dataName
    ) {
        for (int index : indices) {
            if (index != -1 && (index < 0 || index >= dataSize)) {
                throw new IllegalArgumentException(
                        "Полигон содержит некорректный индекс " + dataName + ": " + index
                );
            }
        }
    }

    public List<Vertex> getVertices() {
        return Collections.unmodifiableList(vertices);
    }

    public List<Polygon> getPolygons() {
        return Collections.unmodifiableList(polygons);
    }

    public List<TextureCoordinate> getTextureCoordinates() {
        return Collections.unmodifiableList(textureCoordinates);
    }

    public List<Normal> getNormals() {
        return Collections.unmodifiableList(normals);
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getPolygonCount() {
        return polygons.size();
    }
}