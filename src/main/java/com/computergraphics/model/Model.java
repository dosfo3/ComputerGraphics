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
                            "Некорректный индекс вершины: " + index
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
                        "Некорректный индекс " + dataName + ": " + index
                );
            }
        }
    }

    /**
     * Удаляет полигон по его индексу в списке.
     */
    public void removePolygon(int polygonIndex) {
        if (polygonIndex < 0 || polygonIndex >= polygons.size()) {
            throw new IndexOutOfBoundsException(
                    "Некорректный индекс полигона: " + polygonIndex
            );
        }

        polygons.remove(polygonIndex);
    }

    /**
     * Удаляет вершину и все полигоны, которые её используют.
     * Индексы оставшихся вершин автоматически пересчитываются.
     */
    public void removeVertex(int vertexIndex) {
        if (vertexIndex < 0 || vertexIndex >= vertices.size()) {
            throw new IndexOutOfBoundsException(
                    "Некорректный индекс вершины: " + vertexIndex
            );
        }

        List<Polygon> updatedPolygons = new ArrayList<>();

        for (Polygon polygon : polygons) {
            Polygon updatedPolygon = polygon.withoutVertex(vertexIndex);

            if (updatedPolygon != null) {
                updatedPolygons.add(updatedPolygon);
            }
        }

        vertices.remove(vertexIndex);

        polygons.clear();
        polygons.addAll(updatedPolygons);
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