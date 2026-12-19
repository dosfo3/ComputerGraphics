package com.computergraphics.reader;

import com.computergraphics.model.Model;
import com.computergraphics.model.Normal;
import com.computergraphics.model.Polygon;
import com.computergraphics.model.TextureCoordinate;
import com.computergraphics.model.Vertex;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ObjReader {


    public static Model read(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Путь к файлу не задан");
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {
            return read(reader);
        }
    }


    public static Model read(Reader source) throws IOException {
        if (source == null) {
            throw new IllegalArgumentException("Источник данных не задан");
        }

        BufferedReader reader = source instanceof BufferedReader
                ? (BufferedReader) source
                : new BufferedReader(source);

        List<Vertex> vertices = new ArrayList<>();
        List<TextureCoordinate> textureCoordinates = new ArrayList<>();
        List<Normal> normals = new ArrayList<>();
        List<Polygon> polygons = new ArrayList<>();

        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;

            line = line.split("#", 2)[0].trim();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0];

            try {
                switch (command) {
                    case "v":
                        readVertex(parts, vertices);
                        break;

                    case "vt":
                        readTextureCoordinate(parts, textureCoordinates);
                        break;

                    case "vn":
                        readNormal(parts, normals);
                        break;

                    case "f":
                        readPolygon(
                                parts,
                                vertices.size(),
                                textureCoordinates.size(),
                                normals.size(),
                                polygons
                        );
                        break;

                    default:
                        // Остальные команды OBJ пока не используются.
                        break;
                }
            } catch (IllegalArgumentException exception) {
                throw new IOException(
                        "Ошибка в строке " + lineNumber + ": "
                                + exception.getMessage(),
                        exception
                );
            }
        }

        try {
            return new Model(
                    vertices,
                    polygons,
                    textureCoordinates,
                    normals
            );
        } catch (IllegalArgumentException exception) {
            throw new IOException(
                    "Не удалось создать модель: " + exception.getMessage(),
                    exception
            );
        }
    }

    private static void readVertex(
            String[] parts,
            List<Vertex> vertices
    ) {
        if (parts.length < 4) {
            throw new IllegalArgumentException(
                    "Вершина должна содержать три координаты"
            );
        }

        double x = parseNumber(parts[1]);
        double y = parseNumber(parts[2]);
        double z = parseNumber(parts[3]);

        vertices.add(new Vertex(x, y, z));
    }

    private static void readTextureCoordinate(
            String[] parts,
            List<TextureCoordinate> textureCoordinates
    ) {
        if (parts.length < 3) {
            throw new IllegalArgumentException(
                    "Текстурная координата должна содержать минимум два значения"
            );
        }

        double u = parseNumber(parts[1]);
        double v = parseNumber(parts[2]);

        textureCoordinates.add(new TextureCoordinate(u, v));
    }

    private static void readNormal(
            String[] parts,
            List<Normal> normals
    ) {
        if (parts.length < 4) {
            throw new IllegalArgumentException(
                    "Нормаль должна содержать три координаты"
            );
        }

        double x = parseNumber(parts[1]);
        double y = parseNumber(parts[2]);
        double z = parseNumber(parts[3]);

        normals.add(new Normal(x, y, z));
    }

    private static void readPolygon(
            String[] parts,
            int vertexCount,
            int textureCoordinateCount,
            int normalCount,
            List<Polygon> polygons
    ) {
        if (parts.length < 4) {
            throw new IllegalArgumentException(
                    "Полигон должен содержать минимум три вершины"
            );
        }

        List<Integer> vertexIndices = new ArrayList<>();
        List<Integer> textureIndices = new ArrayList<>();
        List<Integer> normalIndices = new ArrayList<>();

        boolean hasTextureCoordinates = false;
        boolean hasNormals = false;

        for (int i = 1; i < parts.length; i++) {
            String[] indices = parts[i].split("/", -1);

            if (indices.length > 3 || indices[0].isEmpty()) {
                throw new IllegalArgumentException(
                        "Некорректная запись вершины полигона: " + parts[i]
                );
            }

            int vertexIndex = parseIndex(
                    indices[0],
                    vertexCount,
                    "вершины"
            );

            vertexIndices.add(vertexIndex);

            if (indices.length > 1 && !indices[1].isEmpty()) {
                textureIndices.add(
                        parseIndex(
                                indices[1],
                                textureCoordinateCount,
                                "текстурной координаты"
                        )
                );
                hasTextureCoordinates = true;
            } else {
                textureIndices.add(-1);
            }

            if (indices.length > 2 && !indices[2].isEmpty()) {
                normalIndices.add(
                        parseIndex(
                                indices[2],
                                normalCount,
                                "нормали"
                        )
                );
                hasNormals = true;
            } else {
                normalIndices.add(-1);
            }
        }

        if (!hasTextureCoordinates) {
            textureIndices.clear();
        }

        if (!hasNormals) {
            normalIndices.clear();
        }

        polygons.add(new Polygon(
                vertexIndices,
                textureIndices,
                normalIndices
        ));
    }

    /**
     * Преобразует индекс OBJ в индекс списка Java.
     * В OBJ индексы начинаются с 1.
     * Отрицательные индексы отсчитываются от конца списка.
     */
    private static int parseIndex(
            String value,
            int currentSize,
            String dataName
    ) {
        int index;

        try {
            index = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Некорректный индекс " + dataName + ": " + value
            );
        }

        if (index == 0) {
            throw new IllegalArgumentException(
                    "Индекс OBJ не может быть равен нулю"
            );
        }

        int result = index > 0
                ? index - 1
                : currentSize + index;

        if (result < 0 || result >= currentSize) {
            throw new IllegalArgumentException(
                    "Индекс " + value + " выходит за границы списка " + dataName
            );
        }

        return result;
    }

    private static double parseNumber(String value) {
        double number;

        try {
            number = Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Некорректное числовое значение: " + value
            );
        }

        if (!Double.isFinite(number)) {
            throw new IllegalArgumentException(
                    "Координата должна быть конечным числом"
            );
        }

        return number;
    }
}