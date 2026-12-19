package com.computergraphics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Polygon {

    private final List<Integer> vertexIndices;
    private final List<Integer> textureCoordinateIndices;
    private final List<Integer> normalIndices;

    public Polygon(
            List<Integer> vertexIndices,
            List<Integer> textureCoordinateIndices,
            List<Integer> normalIndices
    ) {
        if (vertexIndices == null || vertexIndices.size() < 3) {
            throw new IllegalArgumentException(
                    "Полигон должен содержать минимум три вершины"
            );
        }

        checkOptionalIndices(textureCoordinateIndices, vertexIndices.size());
        checkOptionalIndices(normalIndices, vertexIndices.size());

        this.vertexIndices = new ArrayList<>(vertexIndices);
        this.textureCoordinateIndices = new ArrayList<>(textureCoordinateIndices);
        this.normalIndices = new ArrayList<>(normalIndices);
    }

    private void checkOptionalIndices(List<Integer> indices, int expectedSize) {
        if (indices == null) {
            throw new IllegalArgumentException("Список индексов не может быть null");
        }

        if (!indices.isEmpty() && indices.size() != expectedSize) {
            throw new IllegalArgumentException(
                    "Количество индексов должно совпадать с количеством вершин"
            );
        }

        for (Integer index : indices) {
            if (index == null || index < -1) {
                throw new IllegalArgumentException("Некорректный индекс");
            }
        }
    }

    public List<Integer> getVertexIndices() {
        return Collections.unmodifiableList(vertexIndices);
    }

    public List<Integer> getTextureCoordinateIndices() {
        return Collections.unmodifiableList(textureCoordinateIndices);
    }

    public List<Integer> getNormalIndices() {
        return Collections.unmodifiableList(normalIndices);
    }

    public boolean containsVertex(int vertexIndex) {
        return vertexIndices.contains(vertexIndex);
    }

    public Polygon withoutVertex(int vertexIndex) {
        if (containsVertex(vertexIndex)) {
            return null;
        }

        List<Integer> updatedIndices = new ArrayList<>();

        for (int index : vertexIndices) {
            updatedIndices.add(index > vertexIndex ? index - 1 : index);
        }

        return new Polygon(
                updatedIndices,
                textureCoordinateIndices,
                normalIndices
        );
    }
}
