package com.computergraphics.ui;

import com.computergraphics.model.Model;
import com.computergraphics.reader.ObjReader;
import com.computergraphics.scene.Scene;
import com.computergraphics.writer.ObjWriter;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Главное окно приложения.
 */
public class MainFrame extends JFrame {

    private final Scene scene = new Scene();

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> modelList = new JList<>(listModel);

    private final JLabel statusLabel =
            new JLabel("Откройте OBJ-файл, чтобы добавить модель.");

    public MainFrame() {
        setTitle("Computer Graphics");
        setSize(1000, 650);
        setMinimumSize(new Dimension(750, 450));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createMenu();
        createInterface();
    }

    /**
     * Создаёт верхнее меню приложения.
     */
    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem openItem = new JMenuItem("Открыть OBJ...");
        openItem.addActionListener(event -> openModel());

        JMenuItem saveItem = new JMenuItem("Сохранить OBJ...");
        saveItem.addActionListener(event -> saveSelectedModel());

        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(event -> dispose());

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Правка");

        JMenuItem removeVertexItem = new JMenuItem("Удалить вершину...");
        removeVertexItem.addActionListener(event -> removeVertexFromSelectedModel());

        JMenuItem removePolygonItem = new JMenuItem("Удалить полигон...");
        removePolygonItem.addActionListener(event -> removePolygonFromSelectedModel());

        editMenu.add(removeVertexItem);
        editMenu.add(removePolygonItem);
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        setJMenuBar(menuBar);
    }

    /**
     * Создаёт основные элементы интерфейса.
     */
    private void createInterface() {
        setLayout(new BorderLayout(10, 10));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton openButton = new JButton("Открыть модель");
        openButton.addActionListener(event -> openModel());

        JButton saveButton = new JButton("Сохранить модель");
        saveButton.addActionListener(event -> saveSelectedModel());

        JButton deleteButton = new JButton("Удалить выбранные");
        deleteButton.addActionListener(event -> deleteSelectedModels());

        toolbar.add(openButton);
        toolbar.add(saveButton);
        toolbar.add(deleteButton);

        add(toolbar, BorderLayout.NORTH);

        modelList.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );

        modelList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSceneSelection();
            }
        });

        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 5)
        );

        JLabel listTitle = new JLabel("Модели сцены");

        listPanel.add(listTitle, BorderLayout.NORTH);
        listPanel.add(new JScrollPane(modelList), BorderLayout.CENTER);
        listPanel.setPreferredSize(new Dimension(260, 400));

        add(listPanel, BorderLayout.WEST);

        JPanel viewPanel = new JPanel(new BorderLayout());
        viewPanel.setBackground(new Color(35, 38, 45));
        viewPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JLabel placeholder = new JLabel(
                "Область просмотра 3D-моделей",
                SwingConstants.CENTER
        );
        placeholder.setForeground(Color.WHITE);
        placeholder.setFont(new Font("SansSerif", Font.PLAIN, 20));

        viewPanel.add(placeholder, BorderLayout.CENTER);

        add(viewPanel, BorderLayout.CENTER);

        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 8, 10)
        );

        add(statusLabel, BorderLayout.SOUTH);
    }

    /**
     * Открывает OBJ-файл и добавляет модель в сцену.
     */
    private void openModel() {
        JFileChooser chooser = createObjFileChooser();

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            Model model = ObjReader.read(file.toPath());

            scene.addModel(model);
            listModel.addElement(file.getName());

            statusLabel.setText(
                    "Загружена модель: " + file.getName()
                            + ". Вершин: " + model.getVertexCount()
                            + ", полигонов: " + model.getPolygonCount()
            );

        } catch (IOException | IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось открыть модель:\n" + exception.getMessage(),
                    "Ошибка загрузки",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Сохраняет выбранную модель в OBJ-файл.
     */
    private void saveSelectedModel() {
        int[] selectedIndices = modelList.getSelectedIndices();

        if (selectedIndices.length != 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Для сохранения выберите ровно одну модель.",
                    "Сохранение модели",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int index = selectedIndices[0];
        Model model = scene.getModels().get(index);

        JFileChooser chooser = createObjFileChooser();
        chooser.setSelectedFile(
                new File(listModel.get(index))
        );

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = addObjExtension(chooser.getSelectedFile());

        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Файл уже существует. Перезаписать его?",
                    "Подтверждение",
                    JOptionPane.YES_NO_OPTION
            );

            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            ObjWriter.write(model, file.toPath());

            statusLabel.setText("Модель сохранена: " + file.getName());

        } catch (IOException | IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Не удалось сохранить модель:\n" + exception.getMessage(),
                    "Ошибка сохранения",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Удаляет выбранные модели из сцены.
     */
    private void deleteSelectedModels() {
        int[] selectedIndices = modelList.getSelectedIndices();

        if (selectedIndices.length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Сначала выберите модели для удаления.",
                    "Удаление моделей",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Удалить выбранные модели?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        // Удаляем с конца, чтобы индексы оставшихся элементов не смещались.
        for (int i = selectedIndices.length - 1; i >= 0; i--) {
            int index = selectedIndices[i];

            scene.removeModel(index);
            listModel.remove(index);
        }

        statusLabel.setText("Выбранные модели удалены.");
    }

    /**
     * Передаёт выбор из списка в сцену.
     */
    private void updateSceneSelection() {
        scene.clearSelection();

        for (int index : modelList.getSelectedIndices()) {
            scene.setSelected(index, true);
        }

        statusLabel.setText(
                "Выбрано моделей: " + scene.getSelectedModelCount()
        );
    }

    /**
     * Удаляет вершину из выбранной модели.
     */
    private void removeVertexFromSelectedModel() {
        Model model = getSingleSelectedModel();

        if (model == null) {
            return;
        }

        String value = JOptionPane.showInputDialog(
                this,
                "Введите номер вершины (от 1 до "
                        + model.getVertexCount() + "):",
                "Удаление вершины",
                JOptionPane.QUESTION_MESSAGE
        );

        if (value == null) {
            return;
        }

        try {
            int number = Integer.parseInt(value.trim());

            if (number < 1 || number > model.getVertexCount()) {
                throw new NumberFormatException();
            }

            model.removeVertex(number - 1);

            statusLabel.setText(
                    "Вершина удалена. Осталось вершин: "
                            + model.getVertexCount()
            );

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Введите целое число от 1 до "
                            + model.getVertexCount() + ".",
                    "Некорректный номер",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Удаляет полигон из выбранной модели.
     */
    private void removePolygonFromSelectedModel() {
        Model model = getSingleSelectedModel();

        if (model == null) {
            return;
        }

        String value = JOptionPane.showInputDialog(
                this,
                "Введите номер полигона (от 1 до "
                        + model.getPolygonCount() + "):",
                "Удаление полигона",
                JOptionPane.QUESTION_MESSAGE
        );

        if (value == null) {
            return;
        }

        try {
            int number = Integer.parseInt(value.trim());

            if (number < 1 || number > model.getPolygonCount()) {
                throw new NumberFormatException();
            }

            model.removePolygon(number - 1);

            statusLabel.setText(
                    "Полигон удалён. Осталось полигонов: "
                            + model.getPolygonCount()
            );

        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Введите целое число от 1 до "
                            + model.getPolygonCount() + ".",
                    "Некорректный номер",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Возвращает единственную выбранную модель.
     */
    private Model getSingleSelectedModel() {
        int[] selectedIndices = modelList.getSelectedIndices();

        if (selectedIndices.length != 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Для редактирования выберите ровно одну модель.",
                    "Редактирование модели",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }

        return scene.getModels().get(selectedIndices[0]);
    }
    private JFileChooser createObjFileChooser() {
        JFileChooser chooser = new JFileChooser();

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "OBJ-файлы (*.obj)",
                        "obj"
                )
        );

        return chooser;
    }

    private File addObjExtension(File file) {
        if (!file.getName().toLowerCase().endsWith(".obj")) {
            return new File(file.getParentFile(), file.getName() + ".obj");
        }

        return file;
    }
}