package com.computergraphics.scene;

import com.computergraphics.model.Model;
import com.computergraphics.model.Vertex;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class SceneTest {

    @Test
    void shouldAddModel() {
        Scene scene = new Scene();
        Model model = createModel();

        scene.addModel(model);

        assertEquals(1, scene.getModelCount());
        assertSame(model, scene.getModels().get(0));
    }

    @Test
    void shouldSelectMultipleModels() {
        Scene scene = new Scene();

        Model first = createModel();
        Model second = createModel();

        scene.addModel(first);
        scene.addModel(second);

        scene.setSelected(0, true);
        scene.setSelected(1, true);

        assertEquals(2, scene.getSelectedModelCount());
        assertTrue(scene.getSelectedModels().contains(first));
        assertTrue(scene.getSelectedModels().contains(second));
    }

    @Test
    void shouldRemoveModel() {
        Scene scene = new Scene();

        scene.addModel(createModel());
        scene.addModel(createModel());

        scene.removeModel(0);

        assertEquals(1, scene.getModelCount());
    }

    @Test
    void shouldRemoveSelectionWhenModelIsRemoved() {
        Scene scene = new Scene();
        Model model = createModel();

        scene.addModel(model);
        scene.setSelected(0, true);
        scene.removeModel(0);

        assertEquals(0, scene.getSelectedModelCount());
    }

    @Test
    void shouldRemoveAllSelectedModels() {
        Scene scene = new Scene();

        scene.addModel(createModel());
        scene.addModel(createModel());
        scene.addModel(createModel());

        scene.setSelected(0, true);
        scene.setSelected(2, true);

        scene.removeSelectedModels();

        assertEquals(1, scene.getModelCount());
        assertEquals(0, scene.getSelectedModelCount());
    }

    @Test
    void shouldClearSelection() {
        Scene scene = new Scene();

        scene.addModel(createModel());
        scene.addModel(createModel());

        scene.setSelected(0, true);
        scene.setSelected(1, true);
        scene.clearSelection();

        assertEquals(0, scene.getSelectedModelCount());
        assertEquals(2, scene.getModelCount());
    }

    @Test
    void shouldNotAddNullModel() {
        Scene scene = new Scene();

        assertThrows(
                IllegalArgumentException.class,
                () -> scene.addModel(null)
        );
    }

    @Test
    void shouldThrowExceptionForInvalidIndex() {
        Scene scene = new Scene();

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> scene.removeModel(0)
        );
    }

    private Model createModel() {
        return new Model(
                Collections.singletonList(new Vertex(0, 0, 0)),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }
}