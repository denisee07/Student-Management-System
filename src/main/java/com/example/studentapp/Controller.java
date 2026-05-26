package com.example.studentapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Controller {

    // ===== UI ELEMENTS =====
    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private TextField txtYear;

    @FXML private TableView<Student> table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, Integer> colYear;

    // ===== DB =====
    private Connection conn;
    private int selectedId = -1;

    private final ObservableList<Student> list = FXCollections.observableArrayList();

    // ===== INIT =====
    @FXML
    public void initialize() {

        conn = DBConnection.connect();
        System.out.println("DB Connection: " + conn);

        // Table bindings
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty().asObject());

        loadData();

        // Row select
        table.setOnMouseClicked(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                selectedId = s.getId();
                txtName.setText(s.getName());
                txtCourse.setText(s.getCourse());
                txtYear.setText(String.valueOf(s.getYearLevel()));
            }
        });
    }

    // ===== LOAD DATA =====
    private void loadData() {

        list.clear();

        try {
            String sql = "SELECT * FROM students";
            ResultSet rs = conn.createStatement().executeQuery(sql);

            while (rs.next()) {

                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getInt("year_level")
                ));
            }

            table.setItems(null);
            table.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== ADD =====
    @FXML
    private void addStudent() {

        if (txtName.getText().isEmpty() ||
                txtCourse.getText().isEmpty() ||
                txtYear.getText().isEmpty()) {

            System.out.println("❌ Please fill all fields");
            return;
        }

        try {
            String sql = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";

            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, txtName.getText());
            pst.setString(2, txtCourse.getText());
            pst.setInt(3, Integer.parseInt(txtYear.getText()));

            pst.executeUpdate();

            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== UPDATE =====
    @FXML
    private void updateStudent() {

        if (selectedId == -1) {
            System.out.println("❌ Select a student first");
            return;
        }

        if (txtName.getText().isEmpty() ||
                txtCourse.getText().isEmpty() ||
                txtYear.getText().isEmpty()) {

            System.out.println("❌ Please fill all fields");
            return;
        }

        try {
            String sql = "UPDATE students SET name=?, course=?, year_level=? WHERE id=?";

            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, txtName.getText());
            pst.setString(2, txtCourse.getText());
            pst.setInt(3, Integer.parseInt(txtYear.getText()));
            pst.setInt(4, selectedId);

            pst.executeUpdate();

            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== DELETE =====
    @FXML
    private void deleteStudent() {

        if (selectedId == -1) {
            System.out.println("❌ Select a student first");
            return;
        }

        try {
            String sql = "DELETE FROM students WHERE id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, selectedId);

            pst.executeUpdate();

            loadData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== CLEAR =====
    @FXML
    private void clearFields() {

        txtName.clear();
        txtCourse.clear();
        txtYear.clear();
        selectedId = -1;
    }
}