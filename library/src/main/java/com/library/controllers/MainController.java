package com.library.controllers;

import com.library.models.book;
import com.library.database.DBConnection;
import com.library.models.borrowRecord;
import com.library.models.member;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderStroke;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TableColumn;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.io.IOException;
import java.sql.PreparedStatement;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;


public class MainController {

    @FXML private Button btnAddBook;
    @FXML private Button btnDeleteBook;
    @FXML private TextField txtAuthor;
    @FXML private TextField txtBookName;
    @FXML private TextField txtBookSearch;
    @FXML private TextField txtIsbn;
    @FXML private TextField txtQuantity;

    @FXML private Button btnAddMember;
    @FXML private Button btnDeleteMember;
    @FXML private TextField txtMemberSurname;
    @FXML private TextField txtMemberName;
    @FXML private TextField txtMemberPhone;
    @FXML private TextField txtMemberEmail;
    @FXML private TextField txtMemberSearch;

    @FXML private ToggleGroup filterGroup;
    @FXML private RadioButton radioAll;
    @FXML private RadioButton radioOverdue;
    @FXML private Button btnDeleteRent;

    @FXML private TableView<borrowRecord> colRental;
    @FXML private TableColumn<borrowRecord, Integer> colRentalId;
    @FXML private TableColumn<borrowRecord, String> colRentMemberName;
    @FXML private TableColumn<borrowRecord, String> colRentBookTitle;
    @FXML private TableColumn<borrowRecord, String> colRentDate;
    @FXML private TableColumn<borrowRecord, String> colReturnDate;
    @FXML private TableColumn<borrowRecord, String> colReturnDate1;
    @FXML private TableColumn<borrowRecord, String> colRentalStatus;

    @FXML private TableView<book> tableBook;
    @FXML private TableColumn<book, Integer> colId;
    @FXML private TableColumn<book, String> colTitle;
    @FXML private TableColumn<book, String> colAuthor;
    @FXML private TableColumn<book, String> colIsbn;
    @FXML private TableColumn<book, Integer> colQuantity;
    @FXML private TableColumn<book, Integer> colAvailableQty;

    @FXML private TableView<member> tableMember;
    @FXML private TableColumn<member, Integer> colId1;
    @FXML private TableColumn<member, String> colSurname;
    @FXML private TableColumn<member, String> colName;
    @FXML private TableColumn<member, Integer> colPhone;
    @FXML private TableColumn<member, String> colEmail;
    @FXML private TableColumn<member, String> colDate;
    
    private ObservableList<book> bookList = FXCollections.observableArrayList();

    private ObservableList<member> memberList = FXCollections.observableArrayList();

    private ObservableList<borrowRecord> rentalList = FXCollections.observableArrayList();
    private FilteredList<borrowRecord> filteredRentals;
    private SortedList<borrowRecord> sortedRentals;
    
    @FXML
    public void initialize() {
        colId1.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(
                tableMember.getItems().indexOf(cellData.getValue()) + 1
            )
        );
        colSurname.setCellValueFactory(new PropertyValueFactory<>("surname"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        colId.setCellValueFactory(cellData ->
            new ReadOnlyObjectWrapper<>(
                tableBook.getItems().indexOf(cellData.getValue()) + 1
            )
        );
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colAvailableQty.setCellValueFactory(new PropertyValueFactory<>("availableQty"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        colRentalId.setCellValueFactory(new PropertyValueFactory<>("displayId"));
        colRentMemberName.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        colRentBookTitle.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        colRentDate.setCellValueFactory(new PropertyValueFactory<>("rentDate"));
        colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        colReturnDate1.setCellValueFactory(new PropertyValueFactory<>("actualReturnDate"));
        colRentalStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        loadMembersFromDatabase();
        loadBooksFromDatabase();
        loadRentalsFromDatabase();

        FilteredList<book> filteredBooks = new FilteredList<>(bookList, b -> true);

        txtBookSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredBooks.setPredicate(book -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (book.getTitle().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (book.getAuthor().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (book.getIsbn().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });   

        SortedList<book> sortedBooks = new SortedList<>(filteredBooks);
        sortedBooks.comparatorProperty().bind(tableBook.comparatorProperty());
        tableBook.setItems(sortedBooks);

        FilteredList<member> filteredMembers = new FilteredList<>(memberList, m -> true);

        txtMemberSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredMembers.setPredicate(member -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (member.getSurname().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (member.getName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (member.getEmail().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (String.valueOf(member.getPhone()).contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });   

        SortedList<member> sortedMembers = new SortedList<>(filteredMembers);
        sortedMembers.comparatorProperty().bind(tableMember.comparatorProperty());
        tableMember.setItems(sortedMembers);

        filteredRentals = new FilteredList<>(rentalList, r -> true);
        filterGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> applyRentalFilter());

        sortedRentals = new SortedList<>(filteredRentals);
        sortedRentals.comparatorProperty().bind(colRental.comparatorProperty());
        colRental.setItems(sortedRentals);
        radioAll.setSelected(true);
    }

    private void applyRentalFilter() {
        if (filteredRentals == null) {
            return;
        }

        filteredRentals.setPredicate(record -> {
            if (radioOverdue.isSelected()) {
                if (record.getReturnDate() == null || record.getReturnDate().isEmpty()) {
                    return false;
                }

                if (record.getActualReturnDate() != null && !record.getActualReturnDate().isEmpty()) {
                    return false;
                }

                return java.time.LocalDate.parse(record.getReturnDate())
                        .isBefore(java.time.LocalDate.now());
            }

            return true;
        });
    }

    public void loadRentalsFromDatabase() {
        rentalList.clear();

        String query = "SELECT br.record_id, m.name AS member_name, b.title AS book_title," +
                        "br.borrow_date, br.due_date, br.return_date, br.status " +
                        "FROM borrow_records br " +
                        "INNER JOIN member m ON br.memberid = m.member_id " +
                        "INNER JOIN book b ON br.bookid = b.book_id " +
                        "ORDER BY br.record_id";

        try (Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {

            int displayId = 1;

            while (rs.next()) {
                String dueDate = rs.getDate("due_date") == null ? "" : rs.getDate("due_date").toString();
                String actualReturnDate = rs.getDate("return_date") == null ? "" : rs.getDate("return_date").toString();
                String status = rs.getString("status");

                if (actualReturnDate.isEmpty() && !dueDate.isEmpty()
                        && java.time.LocalDate.parse(dueDate).isBefore(java.time.LocalDate.now())) {
                    status = "Хэтэрсэн";
                } else if ("Butsaasan".equals(status)) {
                    status = "Буцаасан";
                }

                rentalList.add(new borrowRecord(
                    rs.getInt("record_id"),
                    displayId++,
                    rs.getString("member_name"),
                    rs.getString("book_title"),
                    rs.getDate("borrow_date") == null ? "" : rs.getDate("borrow_date").toString(),
                    dueDate,
                    actualReturnDate,
                    status
                ));
            }

            applyRentalFilter();

        } catch (SQLException e) {
        e.printStackTrace();
        }
    }
    
    public void loadMembersFromDatabase() {
        memberList.clear();
        String query = "SELECT * FROM member ORDER BY member_id ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    java.sql.Timestamp regTimestamp = rs.getTimestamp("reg_date");
                    String regDate = regTimestamp == null ? "" : regTimestamp.toString();

                    memberList.add(new member(
                        rs.getInt("member_id"),
                        rs.getString("surname"),
                        rs.getString("name"),
                        rs.getInt("phone"),
                        rs.getString("email"),
                        regDate
                    ));
                }
                 
            
             if (tableMember != null) {
                tableMember.setItems(memberList);
                System.out.println("TableView-d amjilttai holboloo. Nomiin too: " + memberList.size());
            } else {
                System.err.println("Aldaa 'TableMember' java codetoi holbogdohgui baina. (null)!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadBooksFromDatabase() {
        bookList.clear();
        String query = "SELECT * FROM book ORDER BY book_id ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
                syncBookAvailability(conn);

                try (ResultSet rs = stmt.executeQuery(query)) {
                    while (rs.next()) {
                        bookList.add(new book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getInt("available_qty"),
                            rs.getInt("quantity"),
                            rs.getString("isbn")
                        ));
                    }
                }
            

             if (tableBook != null) {
                tableBook.setItems(bookList);
                System.out.println("TableView-d amjilttai holboloo. Nomiin too: " + bookList.size());
             } else {
                System.err.println("Aldaa 'TableBook' java codetoi holbogdohgui baina. (null)!");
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

    private void syncBookAvailability(Connection conn, int bookId) throws SQLException {
        String query =
            "UPDATE book b SET available_qty = GREATEST(0, b.quantity - (" +
            "SELECT COUNT(*) FROM borrow_records br " +
            "WHERE br.bookid = b.book_id AND br.return_date IS NULL" +
            ")) WHERE b.book_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, bookId);
            stmt.executeUpdate();
        }
    }

    
    @FXML
    void onAddMemberClick(ActionEvent event) {
        String surname = txtMemberSurname.getText();
        String name = txtMemberName.getText();
        String phoneStr = txtMemberPhone.getText();
        String email = txtMemberEmail.getText();
        
        if (surname.isEmpty() || name.isEmpty() || phoneStr.isEmpty() || email.isEmpty()) {
            showAlert("Алдаа", "Бүх талбарыг бөглөнө үү!", Alert.AlertType.ERROR);
            return;
        }
        
        String insertQuery = "INSERT INTO member (surname, name, phone, email) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            
            pstmt.setString(1, surname);
            pstmt.setString(2, name);
            pstmt.setInt(3, Integer.parseInt(phoneStr));
            pstmt.setString(4, email);
            
            pstmt.executeUpdate();
            
            txtMemberSurname.clear();
            txtMemberName.clear();
            txtMemberPhone.clear();
            txtMemberEmail.clear();
            
            loadMembersFromDatabase();
            
            showAlert("Амжилттай", "Уншигч амжилттай бүртгэлээ!", Alert.AlertType.INFORMATION);
            
        } catch (NumberFormatException e) {
            showAlert("Aldaa", "Утасны дугаар тоо байх ёстой!", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Өгөгдлийн санд хадгалахад алдаа гарлаа!", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    void onAddBookClick(ActionEvent event) {
        String title = txtBookName.getText();
        String author = txtAuthor.getText();
        String isbn = txtIsbn.getText();
        String qtyStr = txtQuantity.getText();
        
        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || qtyStr.isEmpty()) {
            showAlert("Алдаа", "Бүх талбарыг бөглөнө үү!", Alert.AlertType.ERROR);
            return;
        }
        
        String insertQuery = "INSERT INTO book (title, author, isbn, quantity, available_qty) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, isbn);
            pstmt.setInt(4, Integer.parseInt(qtyStr));
            pstmt.setInt(5, Integer.parseInt(qtyStr));
            
            pstmt.executeUpdate();
            
            txtBookName.clear();
            txtAuthor.clear();
            txtIsbn.clear();
            txtQuantity.clear();
            
            loadBooksFromDatabase();
            showAlert("Амжилттай", "Ном амжилттай бүртгэлээ!", Alert.AlertType.INFORMATION);
            
            
        } catch (NumberFormatException e) {
            showAlert("Алдаа", "Тоо ширхэг заавал оруулна уу!", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Өгөгдлийн санд алдаа гарлаа!", Alert.AlertType.ERROR);
        }
        
        
    }

    @FXML
    void onDeleteBookClick(ActionEvent event) {
        book selectedBook = tableBook.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            showAlert("Алдаа", "Устгах номын мөрийг сонгоно уу!", Alert.AlertType.ERROR);
            return;
        }

        String deleteQuery = "DELETE FROM book WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
            stmt.setInt(1, selectedBook.getId());
            stmt.executeUpdate();

            loadBooksFromDatabase();
            loadRentalsFromDatabase();
            showAlert("Амжилттай", "Ном устгагдлаа!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1451) {
                showAlert("Алдаа", "Энэ ном түрээсийн бүртгэлтэй холбоотой тул устгах боломжгүй!", Alert.AlertType.ERROR);
            } else {
                showAlert("Алдаа", "Ном устгах үед алдаа гарлаа!", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void onDeleteMemberClick(ActionEvent event) {
        member selectedMember = tableMember.getSelectionModel().getSelectedItem();

        if (selectedMember == null) {
            showAlert("Алдаа", "Устгах уншигчийн мөрийг сонгоно уу!", Alert.AlertType.ERROR);
            return;
        }

        String deleteQuery = "DELETE FROM member WHERE member_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
            stmt.setInt(1, selectedMember.getId1());
            stmt.executeUpdate();

            loadMembersFromDatabase();
            loadRentalsFromDatabase();
            showAlert("Амжилттай", "Уншигч устгагдлаа!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1451) {
                showAlert("Алдаа", "Энэ уншигч түрээсийн бүртгэлтэй холбоотой тул устгах боломжгүй!", Alert.AlertType.ERROR);
            } else {
                showAlert("Алдаа", "Уншигч устгах үед алдаа гарлаа!", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void onDeleteRentClick(ActionEvent event) {
        borrowRecord selectedRental = colRental.getSelectionModel().getSelectedItem();

        if (selectedRental == null) {
            showAlert("Алдаа", "Устгах түрээсийн мөрийг сонгоно уу!", Alert.AlertType.ERROR);
            return;
        }

        String findBookQuery = "SELECT bookid FROM borrow_records WHERE record_id = ?";
        String deleteQuery = "DELETE FROM borrow_records WHERE record_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int bookId = 0;
            try (PreparedStatement findStmt = conn.prepareStatement(findBookQuery)) {
                findStmt.setInt(1, selectedRental.getRentalId());
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        bookId = rs.getInt("bookid");
                    }
                }
            }

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
                deleteStmt.setInt(1, selectedRental.getRentalId());
                deleteStmt.executeUpdate();
            }

            if (bookId > 0) {
                syncBookAvailability(conn, bookId);
            }

            conn.commit();

            loadRentalsFromDatabase();
            loadBooksFromDatabase();
            showAlert("Амжилттай", "Түрээсийн бүртгэл устгагдлаа!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Түрээсийн бүртгэл устгах үед алдаа гарлаа!", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    void onRentBookClick(ActionEvent event) {
        if (System.currentTimeMillis() >= 0) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/library/rent_dialog.fxml"));
                Parent root = loader.load();

                RendDialogController dialogController = loader.getController();

                Stage stage = new Stage();
                stage.setTitle("Nomiin shine turees burtgeh");
                stage.initModality(Modality.APPLICATION_MODAL);
                Scene dialogScene = new Scene(root);
                dialogScene.getStylesheets().add(getClass().getResource("/com/library/styles.css").toExternalForm());
                stage.setScene(dialogScene);
                stage.showAndWait();

                if (dialogController.isSaved()) {
                    loadRentalsFromDatabase();
                    loadBooksFromDatabase();
                }
            } catch (IOException e) {
                System.err.println("Түрээсийн цонх нээхэд алдаа гарлаа: " + e.getMessage());
                e.printStackTrace();
            }
            return;
        }

        book selectedBook = tableBook.getSelectionModel().getSelectedItem();
        member selectedMember = tableMember.getSelectionModel().getSelectedItem();

        if (selectedBook == null || selectedMember == null) {
            showAlert("Алдаа", "Ном болон уншигч сонгоно уу!", Alert.AlertType.ERROR);
            return;
        }

        String insertQuery =
            "INSERT INTO borrow_records (bookid, memberid, borrow_date, due_date, status) " +
            "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Түрээсэлсэн')";

        String updateBookQuery =
            "UPDATE book SET available_qty = available_qty - 1 " +
            "WHERE book_id = ? AND available_qty > 0";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {
                updateStmt.setInt(1, selectedBook.getId());

                int updated = updateStmt.executeUpdate();

                if (updated == 0) {
                    conn.rollback();
                    showAlert("Алдаа", "Энэ ном үлдээгүй байна!", Alert.AlertType.ERROR);
                    return;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setInt(1, selectedBook.getId());
                insertStmt.setInt(2, selectedMember.getId1());
                insertStmt.executeUpdate();
            }

            conn.commit();

            loadBooksFromDatabase();
            loadRentalsFromDatabase();

            showAlert("Амжилттай", "Ном түрээсэлсэн!", Alert.AlertType.INFORMATION);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Түрээс хийх үед алдаа гарлаа!", Alert.AlertType.ERROR);
        }
    }
    @FXML
    void onReturnBookClick(ActionEvent event) {
        borrowRecord selectedRental = colRental.getSelectionModel().getSelectedItem();

        if (selectedRental == null) {
            showAlert("Алдаа", "Буцаах түрээсийн мөрийг сонгоно уу!", Alert.AlertType.ERROR);
            return;
        }

        if (selectedRental.getActualReturnDate() != null && !selectedRental.getActualReturnDate().isEmpty()) {
            showAlert("Алдаа", "Энэ ном аль хэдийн буцаагдсан байна!", Alert.AlertType.ERROR);
            return;
        }

        String findBookQuery =
            "SELECT bookid FROM borrow_records WHERE record_id = ?";

        String updateRentalQuery =
            "UPDATE borrow_records SET return_date = CURDATE(), status = 'Буцаасан' " +
            "WHERE record_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int bookId = 0;

            try (PreparedStatement findStmt = conn.prepareStatement(findBookQuery)) {
                findStmt.setInt(1, selectedRental.getRentalId());

                ResultSet rs = findStmt.executeQuery();

                if (rs.next()) {
                    bookId = rs.getInt("bookid");
                } else {
                    conn.rollback();
                    showAlert("Алдаа", "Түрээсийн мэдээлэл олдсонгүй!", Alert.AlertType.ERROR);
                    return;
                }
            }

            try (PreparedStatement rentalStmt = conn.prepareStatement(updateRentalQuery)) {
                rentalStmt.setInt(1, selectedRental.getRentalId());
                rentalStmt.executeUpdate();
            }

            syncBookAvailability(conn, bookId);

            conn.commit();

            loadBooksFromDatabase();
            loadRentalsFromDatabase();

            showAlert("Амжилттай", "Ном буцаагдлаа!", Alert.AlertType.INFORMATION);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Алдаа", "Буцаах үед алдаа гарлаа!", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
