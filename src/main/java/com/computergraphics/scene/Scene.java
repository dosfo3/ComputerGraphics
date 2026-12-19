package com.computergraphics.scene;

import com.computergraphics.model.Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Сцена, содержащая несколько трёхмерных моделей.
 * Отвечает за добавление, удаление и выбор моделей.
 */
public class Scene {

    private final List<Model> models = new ArrayList<>();
    private final Set<Model> selectedModels = new LinkedHashSet<>();

    /**
     * Добавляет модель в сцену.
     */
    public void addModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Модель не задана");
        }

        models.add(model);
    }

    /**
     * Удаляет модель по её индексу.
     */
    public void removeModel(int index) {
        checkIndex(index);

        Model model = models.remove(index);
        selectedModels.remove(model);
    }

    /**
     * Выбирает или снимает выбор с модели.
     */
    public void setSelected(int index, boolean selected) {
        checkIndex(index);

        Model model = models.get(index);

        if (selected) {
            selectedModels.add(model);
        } else {
            selectedModels.remove(model);
        }
    }

    /**
     * Снимает выбор со всех моделей.
     */
    public void clearSelection() {
        selectedModels.clear();
    }

    /**
     * Удаляет из сцены все выбранные модели.
     */
    public void removeSelectedModels() {
        models.removeIf(selectedModels::contains);
        selectedModels.clear();
    }

    /**
     * Возвращает все модели сцены.
     */
    public List<Model> getModels() {
        return Collections.unmodifiableList(models);
    }

    /**
     * Возвращает выбранные модели.
     */
    public List<Model> getSelectedModels() {
        return Collections.unmodifiableList(
                new ArrayList<>(selectedModels)
        );
    }

    public int getModelCount() {
        return models.size();
    }

    public int getSelectedModelCount() {
        return selectedModels.size();
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= models.size()) {
            throw new IndexOutOfBoundsException(
                    "Некорректный индекс модели: " + index
            );
        }
    }
}