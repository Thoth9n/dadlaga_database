package com.library.controllers;

import com.library.database.DBConnection;

import java.time.LocalDate;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;

public class RendDialogController {
    
    @FXML
    private Button btnCancel;

    @FXML
    private ComboBox<RentalOption> cmbBook;
    @FXML
    private ComboBox<RentalOption> cmbMember;
    @FXML
    private DatePicker dpDueDate;

    private boolean isSaved = false;

    @FXML
    public void initialize() {
        loadMembers();
        loadBooks();
        dpDueDate.setValue(LocalDate.now().plusWeeks(2));
    }

    public boolean isSaved() {
        return isSaved;
    }

    private void loadMembers() {
        String query = "SELECT member_id, surname, name FROM member ORDER BY member_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
                int displayId = 1;
                while (rs.next()) {
                    cmbMember.getItems().add(new RentalOption(
                        rs.getInt("member_id"),
                        displayId++,
                        rs.getString("surname") + " " + rs.getString("name")
                    ));
                }
             } catch (SQLException e) {
                e.printStackTrace();
             }
    }
    private void loadBooks() {
        String query = "SELECT book_id, title, available_qty FROM book WHERE available_qty > 0 ORDER BY book_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
                syncBookAvailability(conn);

                try (ResultSet rs = stmt.executeQuery()) {
                int displayId = 1;
                while (rs.next()) {
                    cmbBook.getItems().add(new RentalOption(
                        rs.getInt("book_id"),
                        displayId++,
                        rs.getString("title") + " /" + rs.getInt("available_qty") + " /"
                    ));
                }
                }
             } catch (SQLException e) {
                e.printStackTrace();
             }
    }

    private void syncBookAvailability(Connection conn) throws SQLException {
        String query =
            "UPDATE book b SET available_qty = GREATEST(0, b.quantity - (" +
            "SELECT COUNT(*) FROM borrow_records br " +
            "WHERE br.bookid = b.book_id AND br.return_date IS NULL" +
            "))";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.executeUpdate();
        }
    }

    @FXML
    void onCancelClick(ActionEvent event) {
        closeStage();
    }

    private void closeStage() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void onSaveClick(ActionEvent event) {
        if (cmbMember.getValue() == null || cmbBook.getValue() == null || dpDueDate.getValue() == null) {
            showAlert("Алдаа", "Уншигч, ном, буцаах өдрөө сонгоно уу!");
            return;
        }

        int memberId = cmbMember.getValue().getId();
        int bookId = cmbBook.getValue().getId();

        String insertQuery =
            "INSERT INTO borrow_records (bookid, memberid, borrow_date, due_date, status) " +
            "VALUES (?, ?, CURDATE(), ?, ?)";

        String updateBookQuery =
            "UPDATE book SET available_qty = available_qty - 1 " +
            "WHERE book_id = ? AND available_qty > 0";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {
                updateStmt.setInt(1, bookId);

                int updated = updateStmt.executeUpdate();
                if (updated == 0) {
                    conn.rollback();
                    showAlert("Алдаа", "Энэ ном үлдээгүй байна!");
                    return;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setInt(1, bookId);
                insertStmt.setInt(2, memberId);
                insertStmt.setDate(3, Date.valueOf(dpDueDate.getValue()));
                insertStmt.setString(4, "\u0422\u04af\u0440\u044d\u044d\u0441\u044d\u043b\u0441\u044d\u043d");
                insertStmt.executeUpdate();
            }

            conn.commit();
            isSaved = true;
            closeStage();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Түрээс хадгалах үед алдаа гарлаа!");
        }
    }

    private static class RentalOption {
        private final int id;
        private final int displayId;
        private final String text;

        private RentalOption(int id, int displayId, String text) {
            this.id = id;
            this.displayId = displayId;
            this.text = text;
        }

        private int getId() {
            return id;
        }

        @Override
        public String toString() {
            return displayId + " - " + text;
        }
    }

}
