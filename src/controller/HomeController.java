package controller;

import dao.BookDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Book;
import model.User;
import util.UserSession;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Year;
import java.util.Locale;
import java.util.Optional;

public class HomeController {
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Number> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> isbnColumn;
    @FXML private TableColumn<Book, String> genreColumn;
    @FXML private TableColumn<Book, Number> yearColumn;
    @FXML private TableColumn<Book, Number> quantityColumn;
    @FXML private TableColumn<Book, Number> priceColumn;
    @FXML private Label statusLabel;
    @FXML private Label userNameLabel;
    @FXML private Button logoutButton;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("maSach"));
        titleColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tenSach"));
        authorColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tacGia"));
        isbnColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("maISBN"));
        genreColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("theLoai"));
        yearColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namXuatBan"));
        quantityColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("soLuong"));
        priceColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("gia"));
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        idColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        yearColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        quantityColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        priceColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        DecimalFormat priceFormat = new DecimalFormat("#,##0 'đ'",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
        priceColumn.setCellFactory(column -> new javafx.scene.control.TableCell<Book, Number>() {
            @Override protected void updateItem(Number price, boolean empty) {
                super.updateItem(price, empty);
                setText(empty || price == null ? null : priceFormat.format(price.doubleValue()));
            }
        });
        updateUserName();
        refreshBooks();
    }

    @FXML
    private void handleRefresh() {
        refreshBooks();
    }

    @FXML
    private void handleLogout() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn đăng xuất không?");
        confirmation.setTitle("Xác nhận đăng xuất");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isEmpty()) return;

        UserSession.clearInstance();
        // Màn hình này sẽ tự chuyển về đăng nhập sau khi Người 3 thêm LoginForm.fxml.
        URL loginForm = HomeController.class.getResource("/controller/LoginForm.fxml");
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        if (loginForm == null) {
            showInfo("Chưa có màn hình đăng nhập, sẽ đóng ứng dụng");
            stage.close();
            return;
        }

        try {
            Parent loginRoot = FXMLLoader.load(loginForm);
            stage.setScene(new Scene(loginRoot));
            stage.setTitle("Đăng nhập");
            stage.show();
        } catch (IOException | RuntimeException ex) {
            showError("Không thể mở màn hình đăng nhập: " + ex.getMessage());
            stage.close();
        }
    }

    private void updateUserName() {
        UserSession session = UserSession.getInstance();
        User user = session == null ? null : session.getCurrentUser();
        String name = user == null ? null : user.getHoTen();
        userNameLabel.setText(name == null || name.isBlank() ? "Khách" : name.trim());
    }

    @FXML
    private void handleAdd() {
        showBookDialog(null).ifPresent(book -> runDatabaseAction(() -> {
            if (hasDuplicateIsbn(book.getMaISBN(), 0)) {
                showError("ISBN này đã tồn tại. Vui lòng nhập ISBN khác.");
                return;
            }
            if (BookDAO.addBook(book)) refreshBooks();
            else showError("Không thêm được sách.");
        }));
    }

    @FXML
    private void handleEdit() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Vui lòng chọn sách cần sửa.");
            return;
        }
        showBookDialog(selected).ifPresent(updated -> runDatabaseAction(() -> {
            if (hasDuplicateIsbn(updated.getMaISBN(), selected.getMaSach())) {
                showError("ISBN này đã được dùng cho sách khác.");
                return;
            }
            updated.setMaSach(selected.getMaSach());
            if (BookDAO.updateBook(updated)) refreshBooks();
            else showError("Không tìm thấy sách để cập nhật.");
        }));
    }

    @FXML
    private void handleDelete() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Vui lòng chọn sách cần xóa.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa sách ‘" + selected.getTenSach() + "’?");
        confirmation.setTitle("Xác nhận xóa");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isPresent()) {
            runDatabaseAction(() -> {
                if (BookDAO.deleteBook(selected.getMaSach())) refreshBooks();
                else showError("Không tìm thấy sách để xóa.");
            });
        }
    }

    private void refreshBooks() {
        runDatabaseAction(() -> {
            var books = BookDAO.getAllBooks();
            bookTable.setItems(FXCollections.observableArrayList(books));
            statusLabel.setText("Tổng số sách: " + books.size());
        });
    }

    private boolean hasDuplicateIsbn(String isbn, int exceptBookId) throws SQLException {
        if (isbn == null || isbn.isBlank()) return false;
        if (!BookDAO.existsByISBN(isbn.trim())) return false;
        Book found = BookDAO.getBookByISBN(isbn.trim());
        return found != null && found.getMaSach() != exceptBookId;
    }

    private Optional<Book> showBookDialog(Book original) {
        Dialog<Book> dialog = new Dialog<>();
        boolean adding = original == null;
        dialog.setTitle(adding ? "Thêm sách" : "Sửa sách");
        dialog.setHeaderText("Nhập thông tin sách");
        ButtonType saveType = new ButtonType(adding ? "Thêm" : "Lưu", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField title = textField(adding ? "" : original.getTenSach());
        TextField author = textField(adding ? "" : original.getTacGia());
        TextField isbn = textField(adding ? "" : original.getMaISBN());
        TextField genre = textField(adding ? "" : original.getTheLoai());
        TextField year = textField(adding ? "" : String.valueOf(original.getNamXuatBan()));
        TextField quantity = textField(adding ? "" : String.valueOf(original.getSoLuong()));
        TextField price = textField(adding ? "" : String.valueOf(original.getGia()));
        TextField description = textField(adding ? "" : original.getMoTa());

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(9);
        form.setPadding(new Insets(14));
        String[] labels = {"Tên sách *", "Tác giả *", "ISBN *", "Thể loại *", "Năm xuất bản *", "Số lượng *", "Giá *", "Mô tả"};
        TextField[] fields = {title, author, isbn, genre, year, quantity, price, description};
        for (int row = 0; row < labels.length; row++) {
            form.add(new Label(labels[row]), 0, row);
            form.add(fields[row], 1, row);
            fields[row].setPrefColumnCount(28);
        }
        Label validationMessage = new Label();
        validationMessage.getStyleClass().add("dialog-error");
        validationMessage.setWrapText(true);
        form.add(validationMessage, 0, labels.length, 2, 1);
        dialog.getDialogPane().setContent(form);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                parseBook(title, author, isbn, genre, year, quantity, price, description);
                validationMessage.setText("");
            } catch (IllegalArgumentException ex) {
                event.consume();
                validationMessage.setText(ex.getMessage());
            }
        });
        dialog.setResultConverter(button -> button == saveType
                ? parseBook(title, author, isbn, genre, year, quantity, price, description)
                : null);
        return dialog.showAndWait();
    }

    private static Book parseBook(TextField title, TextField author, TextField isbn, TextField genre,
                                  TextField year, TextField quantity, TextField price, TextField description) {
        String bookTitle = title.getText().trim();
        String bookAuthor = author.getText().trim();
        String bookIsbn = isbn.getText().trim();
        String bookGenre = genre.getText().trim();
        if (bookTitle.isEmpty() || bookAuthor.isEmpty() || bookIsbn.isEmpty() || bookGenre.isEmpty()) {
            throw new IllegalArgumentException("Tên sách, tác giả, ISBN và thể loại không được để trống.");
        }
        try {
            int publishYear = Integer.parseInt(year.getText().trim());
            int bookQuantity = Integer.parseInt(quantity.getText().trim());
            double bookPrice = Double.parseDouble(price.getText().trim().replace(',', '.'));
            if (publishYear < 1 || publishYear > Year.now().getValue()) {
                throw new IllegalArgumentException("Năm xuất bản phải từ 1 đến năm hiện tại.");
            }
            if (bookQuantity < 0 || bookPrice < 0 || !Double.isFinite(bookPrice)) {
                throw new IllegalArgumentException("Năm, số lượng và giá phải là số không âm hợp lệ.");
            }
            return new Book(bookTitle, bookAuthor, bookIsbn, bookGenre,
                    publishYear, bookQuantity, bookPrice, description.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Năm và số lượng phải là số nguyên; giá phải là số hợp lệ.");
        }
    }

    private static TextField textField(String value) {
        return new TextField(value == null ? "" : value);
    }

    private void runDatabaseAction(SqlAction action) {
        try {
            action.run();
        } catch (SQLException ex) {
            showError("Không thể thao tác với cơ sở dữ liệu sách: " + ex.getMessage());
        }
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }
}
