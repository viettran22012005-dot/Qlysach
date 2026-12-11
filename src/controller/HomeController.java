package controller;

import dao.BookDAO;
import dao.InvoiceDAO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import model.Book;
import model.User;
import util.UserSession;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.time.Year;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class HomeController {
    private static final String ALL_GENRES = "Tất cả thể loại";

    @FXML private BorderPane homeRoot;
    @FXML private HBox mainContent;
    @FXML private VBox tablePanel;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Number> idColumn;
    @FXML private TableColumn<Book, Book> coverColumn;
    @FXML private TableColumn<Book, Book> favoriteColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, String> isbnColumn;
    @FXML private TableColumn<Book, String> genreColumn;
    @FXML private TableColumn<Book, Number> yearColumn;
    @FXML private TableColumn<Book, Number> quantityColumn;
    @FXML private TableColumn<Book, Number> priceColumn;
    @FXML private Label statusLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label avatarLabel;
    @FXML private Label totalTitlesLabel;
    @FXML private Label totalQuantityLabel;
    @FXML private Label totalValueLabel;
    @FXML private VBox totalValueCard;
    @FXML private Label lowStockLabel;
    @FXML private Label outOfStockLabel;
    @FXML private Label emptyMessageLabel;
    @FXML private Label emptyHintLabel;
    @FXML private VBox tablePlaceholder;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;
    @FXML private ComboBox<String> quickSortFilter;
    @FXML private CheckBox inStockFilter;
    @FXML private CheckBox favoritesFilter;
    @FXML private Button clearSearchButton;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button sellButton;
    @FXML private Button invoiceHistoryButton;
    @FXML private Button logoutButton;
    @FXML private Button detailFavoriteButton;
    @FXML private ScrollPane detailsPanel;
    @FXML private StackPane detailCoverContainer;
    @FXML private Label detailEmptyLabel;
    @FXML private VBox detailInfoBox;
    @FXML private Label detailTitleLabel;
    @FXML private Label detailAuthorLabel;
    @FXML private Label detailGenreLabel;
    @FXML private Label detailYearLabel;
    @FXML private Label detailQuantityLabel;
    @FXML private Label detailPriceLabel;
    @FXML private Label detailIsbnLabel;
    @FXML private TextArea detailDescriptionArea;

    private final ObservableList<Book> allBooks = FXCollections.observableArrayList();
    private final Set<Integer> favoriteBookIds = new HashSet<>();
    private FilteredList<Book> filteredBooks;
    private SortedList<Book> sortedBooks;
    private CoverDisplay detailCoverDisplay;
    private UserPreferences userPreferences;

    @FXML
    private void initialize() {
        homeRoot.setMinWidth(0);
        mainContent.setMinWidth(0);
        tablePanel.setMinWidth(0);
        bookTable.setMinWidth(0);
        configureColumns();
        detailCoverDisplay = new CoverDisplay(detailCoverContainer, 180, 270, "cover-large");
        filteredBooks = new FilteredList<>(allBooks, book -> true);
        sortedBooks = new SortedList<>(filteredBooks);
        bookTable.setItems(sortedBooks);
        bookTable.setPlaceholder(tablePlaceholder);
        editButton.disableProperty().bind(bookTable.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(bookTable.getSelectionModel().selectedItemProperty().isNull());
        clearSearchButton.disableProperty().bind(searchField.textProperty().isEmpty());
        genreFilter.setItems(FXCollections.observableArrayList(ALL_GENRES));
        genreFilter.getSelectionModel().selectFirst();
        quickSortFilter.setItems(FXCollections.observableArrayList(
                "Sắp xếp theo cột", "Mới xuất bản", "Giá tăng dần", "Giá giảm dần"));
        quickSortFilter.getSelectionModel().selectFirst();
        quickSortFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyQuickSort());
        bookTable.comparatorProperty().addListener((observable, oldValue, newValue) -> {
            if (quickSortFilter.getSelectionModel().getSelectedIndex() > 0) {
                quickSortFilter.getSelectionModel().selectFirst();
            } else if (sortedBooks != null) {
                sortedBooks.setComparator(newValue);
            }
        });
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        genreFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        inStockFilter.selectedProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        favoritesFilter.selectedProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        configureRowActions();
        bookTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldBook, selectedBook) -> updateBookDetails(selectedBook));
        homeRoot.widthProperty().addListener((observable, oldWidth, newWidth) -> updateResponsiveLayout(newWidth.doubleValue()));
        // Theo dõi cả cửa sổ để panel chi tiết có thể ẩn trước khi nội dung bị ép quá rộng.
        homeRoot.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener((sceneObservable, oldWidth, newWidth) ->
                        updateResponsiveLayout(newWidth.doubleValue()));
                newScene.windowProperty().addListener((windowObservable, oldWindow, newWindow) ->
                        watchWindowWidth(newWindow));
                watchWindowWidth(newScene.getWindow());
            }
        });
        updateResponsiveLayout(homeRoot.getWidth());
        bookTable.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                if (resolveRole() == AccessRole.ADMIN && !bookTable.getSelectionModel().isEmpty()) {
                    handleDelete();
                }
                event.consume();
            }
        });
        loadUserPreferences();
        applyRolePermissions();
        updateUserName();
        refreshBooks();
    }

    private void configureColumns() {
        idColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("maSach"));
        coverColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        titleColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tenSach"));
        authorColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("tacGia"));
        isbnColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("maISBN"));
        genreColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("theLoai"));
        yearColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("namXuatBan"));
        quantityColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("soLuong"));
        priceColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("gia"));
        bookTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        setHeader(idColumn, "Mã", Pos.CENTER);
        setHeader(yearColumn, "Năm", Pos.CENTER_RIGHT);
        setHeader(quantityColumn, "SL", Pos.CENTER_RIGHT);
        setHeader(priceColumn, "Giá", Pos.CENTER_RIGHT);
        coverColumn.setCellFactory(column -> new CoverTableCell());
        favoriteColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue()));
        favoriteColumn.setCellFactory(column -> new FavoriteTableCell());
        setTextCellFactory(titleColumn, true);
        setTextCellFactory(authorColumn, true);
        setTextCellFactory(isbnColumn, false);
        setNumberCellFactory(idColumn, Pos.CENTER, null);
        setNumberCellFactory(yearColumn, Pos.CENTER_RIGHT, null);
        setNumberCellFactory(quantityColumn, Pos.CENTER_RIGHT, "stock");
        setNumberCellFactory(priceColumn, Pos.CENTER_RIGHT, "price");
        genreColumn.setCellFactory(column -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(String genre, boolean empty) {
                super.updateItem(genre, empty);
                if (empty || genre == null || genre.isBlank()) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label chip = new Label(genre);
                chip.getStyleClass().setAll("genre-chip", "genre-tone-" + genreColorIndex(genre));
                chip.setTooltip(new Tooltip(genre));
                setText(null);
                setGraphic(chip);
            }
        });
    }

    private void setHeader(TableColumn<Book, ?> column, String text, Pos alignment) {
        column.setText("");
        Label header = new Label(text);
        header.setMaxWidth(Double.MAX_VALUE);
        header.setAlignment(alignment);
        header.getStyleClass().add("numeric-header");
        column.setGraphic(header);
    }

    private void setTextCellFactory(TableColumn<Book, String> column, boolean tooltip) {
        column.setCellFactory(tableColumn -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER_LEFT);
                setWrapText(tooltip);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value);
                setTooltip(tooltip && !empty && value != null && !value.isBlank()
                        ? new Tooltip(value) : null);
            }
        });
    }

    private void setNumberCellFactory(TableColumn<Book, Number> column, Pos alignment, String kind) {
        column.setCellFactory(tableColumn -> new TableCell<>() {
            {
                setAlignment(alignment);
                getStyleClass().add("numeric-cell");
                if (column == idColumn) getStyleClass().add("id-cell");
            }

            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().removeAll("stock-low", "stock-zero");
                if (empty || value == null) {
                    setText(null);
                    return;
                }
                if ("price".equals(kind)) {
                    setText(formatMoney(BigDecimal.valueOf(value.doubleValue())));
                } else {
                    setText(String.valueOf(value.intValue()));
                    if ("stock".equals(kind)) {
                        if (value.intValue() == 0) getStyleClass().add("stock-zero");
                        else if (value.intValue() < 10) getStyleClass().add("stock-low");
                    }
                }
            }
        });
    }

    private void configureRowActions() {
        boolean admin = resolveRole() == AccessRole.ADMIN;
        bookTable.setRowFactory(table -> {
            TableRow<Book> row = new TableRow<>();
            MenuItem editItem = new MenuItem("Sửa");
            MenuItem deleteItem = new MenuItem("Xóa");
            ContextMenu menu = new ContextMenu(editItem, deleteItem);
            editItem.setVisible(admin);
            deleteItem.setVisible(admin);
            editItem.setOnAction(event -> {
                if (resolveRole() != AccessRole.ADMIN || row.getItem() == null) return;
                bookTable.getSelectionModel().select(row.getItem());
                handleEdit();
            });
            deleteItem.setOnAction(event -> {
                if (resolveRole() != AccessRole.ADMIN || row.getItem() == null) return;
                bookTable.getSelectionModel().select(row.getItem());
                handleDelete();
            });
            row.emptyProperty().addListener((observable, wasEmpty, isEmpty) ->
                    row.setContextMenu(isEmpty || !admin ? null : menu));
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    bookTable.getSelectionModel().select(row.getItem());
                    if (resolveRole() == AccessRole.ADMIN) handleEdit();
                }
            });
            return row;
        });
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.F) {
            searchField.requestFocus();
            searchField.selectAll();
            event.consume();
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        searchField.requestFocus();
    }

    @FXML
    private void handleRefresh() {
        refreshBooks();
    }

    @FXML
    private void handleLogout() {
        if (resolveRole() == AccessRole.GUEST) {
            UserSession.clearInstance();
            openLoginScreen();
            return;
        }
        Alert confirmation = createAlert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn đăng xuất không?");
        confirmation.setTitle("Xác nhận đăng xuất");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isEmpty()) return;

        UserSession.clearInstance();
        openLoginScreen();
    }

    private void openLoginScreen() {
        URL loginForm = HomeController.class.getResource("/view/LoginForm.fxml");
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        if (loginForm == null) {
            showError("Không tìm thấy màn hình đăng nhập.");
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
        AccessRole role = resolveRole();
        UserSession session = UserSession.getInstance();
        User user = session == null ? null : session.getCurrentUser();
        String name = user == null ? null : user.getHoTen();
        String accountName = user == null || user.getEmail() == null || user.getEmail().isBlank()
                ? "Độc giả" : user.getEmail().trim();
        String displayName = role == AccessRole.GUEST ? "Khách"
                : name == null || name.isBlank() ? accountName : name.trim();
        userNameLabel.setText(displayName);
        avatarLabel.setText(displayName.substring(0, 1).toUpperCase(Locale.forLanguageTag("vi-VN")));
        userRoleLabel.setText(switch (role) {
            case ADMIN -> "Quản trị viên";
            case READER -> "Độc giả";
            case GUEST -> "Khách";
        });
        logoutButton.setText(role == AccessRole.GUEST ? "Đăng nhập" : "Đăng xuất");
    }

    private AccessRole resolveRole() {
        UserSession session = UserSession.getInstance();
        User user = session == null ? null : session.getCurrentUser();
        if (user == null) return AccessRole.GUEST;
        // tblUser trên bản sao lưu email admin@gmail.com cho tài khoản quản trị hiện có.
        return "admin@gmail.com".equalsIgnoreCase(user.getEmail() == null ? "" : user.getEmail().trim())
                ? AccessRole.ADMIN : AccessRole.READER;
    }

    private void applyRolePermissions() {
        boolean admin = resolveRole() == AccessRole.ADMIN;
        setVisibleManaged(addButton, admin);
        setVisibleManaged(editButton, admin);
        setVisibleManaged(deleteButton, admin);
        setVisibleManaged(sellButton, admin);
        setVisibleManaged(invoiceHistoryButton, admin);
        setVisibleManaged(totalValueCard, admin);
    }

    private void setVisibleManaged(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private void loadUserPreferences() {
        UserSession session = UserSession.getInstance();
        User user = session == null ? null : session.getCurrentUser();
        userPreferences = new UserPreferences(user == null ? null : user.getEmail());
        try {
            favoriteBookIds.addAll(userPreferences.loadFavoriteBookIds());
        } catch (IOException | SecurityException exception) {
            Platform.runLater(() -> showError("Không thể đọc danh sách yêu thích: " + exception.getMessage()));
        }
    }

    @FXML
    private void handleToggleSelectedFavorite() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected != null) toggleFavorite(selected);
    }

    private void toggleFavorite(Book book) {
        Set<Integer> updatedFavorites = new HashSet<>(favoriteBookIds);
        if (!updatedFavorites.add(book.getMaSach())) updatedFavorites.remove(book.getMaSach());
        try {
            userPreferences.saveFavoriteBookIds(updatedFavorites);
            favoriteBookIds.clear();
            favoriteBookIds.addAll(updatedFavorites);
            bookTable.refresh();
            applyFilters();
            if (bookTable.getSelectionModel().getSelectedItem() == book) updateBookDetails(book);
        } catch (IOException | SecurityException exception) {
            showError("Không thể lưu danh sách yêu thích: " + exception.getMessage());
        }
    }

    private void updateFavoriteButton(Book book) {
        boolean favorite = book != null && favoriteBookIds.contains(book.getMaSach());
        detailFavoriteButton.setDisable(book == null);
        detailFavoriteButton.setText(favorite ? "★ Bỏ yêu thích" : "☆ Yêu thích");
    }

    @FXML
    private void handleSuggest() {
        if (bookTable.getItems().isEmpty()) {
            showInfo("Không có sách nào trong danh sách đang hiển thị.");
            return;
        }
        int index = ThreadLocalRandom.current().nextInt(bookTable.getItems().size());
        bookTable.getSelectionModel().select(index);
        bookTable.scrollTo(index);
    }

    private void applyQuickSort() {
        if (sortedBooks == null || quickSortFilter == null) return;
        Comparator<Book> comparator = switch (quickSortFilter.getSelectionModel().getSelectedIndex()) {
            case 1 -> Comparator.comparingInt(Book::getNamXuatBan).reversed()
                    .thenComparingInt(Book::getMaSach);
            case 2 -> Comparator.comparingDouble(Book::getGia).thenComparingInt(Book::getMaSach);
            case 3 -> Comparator.comparingDouble(Book::getGia).reversed().thenComparingInt(Book::getMaSach);
            default -> bookTable.getComparator();
        };
        sortedBooks.setComparator(comparator);
    }

    private void updateResponsiveLayout(double width) {
        if (detailsPanel == null) return;
        if (homeRoot.getScene() != null && homeRoot.getScene().getWindow() != null) {
            width = Math.min(width, homeRoot.getScene().getWindow().getWidth());
        }
        boolean showDetails = width >= 990;
        detailsPanel.setVisible(showDetails);
        detailsPanel.setManaged(showDetails);
    }

    private void watchWindowWidth(Window window) {
        if (window == null) return;
        window.widthProperty().addListener((observable, oldWidth, newWidth) ->
                updateResponsiveLayout(newWidth.doubleValue()));
        updateResponsiveLayout(window.getWidth());
    }

    private void updateBookDetails(Book book) {
        boolean hasSelection = book != null;
        detailEmptyLabel.setVisible(!hasSelection);
        detailEmptyLabel.setManaged(!hasSelection);
        detailCoverContainer.setVisible(hasSelection);
        detailCoverContainer.setManaged(hasSelection);
        detailInfoBox.setVisible(hasSelection);
        detailInfoBox.setManaged(hasSelection);
        if (!hasSelection) {
            detailCoverDisplay.clear();
            updateFavoriteButton(null);
            return;
        }

        detailCoverDisplay.showBook(book);
        detailTitleLabel.setText(book.getTenSach());
        detailAuthorLabel.setText("Tác giả: " + book.getTacGia());
        detailGenreLabel.setText(book.getTheLoai());
        detailGenreLabel.getStyleClass().setAll("genre-chip", "genre-tone-" + genreColorIndex(book.getTheLoai()));
        detailYearLabel.setText("Năm xuất bản: " + book.getNamXuatBan());
        detailQuantityLabel.setText(book.getSoLuong() > 0
                ? "Còn " + book.getSoLuong() + " cuốn" : "Hết hàng");
        detailQuantityLabel.getStyleClass().setAll("detail-quantity");
        if (book.getSoLuong() == 0) detailQuantityLabel.getStyleClass().add("stock-zero");
        else if (book.getSoLuong() < 10) detailQuantityLabel.getStyleClass().add("stock-low");
        detailPriceLabel.setText("Giá: " + formatMoney(BigDecimal.valueOf(book.getGia())));
        detailIsbnLabel.setText("ISBN: " + book.getMaISBN());
        detailDescriptionArea.setText(book.getMoTa() == null || book.getMoTa().isBlank()
                ? "Chưa có mô tả." : book.getMoTa());
        detailDescriptionArea.positionCaret(0);
        updateFavoriteButton(book);
    }

    @FXML
    private void handleAdd() {
        if (resolveRole() != AccessRole.ADMIN) return;
        showBookDialog(null).ifPresent(result -> {
            if (!canApplyCoverChange(result)) return;
            runDatabaseAction(() -> {
            Book book = result.book();
            if (hasDuplicateIsbn(book.getMaISBN(), 0)) {
                showError("ISBN này đã tồn tại. Vui lòng nhập ISBN khác.");
                return;
            }
            if (BookDAO.addBook(book)) {
                saveCoverChange(result);
                CoverImages.clearCache(book.getMaISBN());
                refreshBooks();
                selectSavedBook(book.getMaISBN());
            } else {
                showError("Không thêm được sách.");
            }
            });
        });
    }

    @FXML
    private void handleEdit() {
        if (resolveRole() != AccessRole.ADMIN) return;
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Vui lòng chọn sách cần sửa.");
            return;
        }
        showBookDialog(selected).ifPresent(result -> {
            Book updated = result.book();
            if (!canApplyCoverChange(result)) return;
            runDatabaseAction(() -> {
            if (hasDuplicateIsbn(updated.getMaISBN(), selected.getMaSach())) {
                showError("ISBN này đã được dùng cho sách khác.");
                return;
            }
            updated.setMaSach(selected.getMaSach());
            if (BookDAO.updateBook(updated)) {
                saveCoverChange(result);
                CoverImages.clearCache(selected.getMaISBN());
                CoverImages.clearCache(updated.getMaISBN());
                refreshBooks();
                selectSavedBook(updated.getMaISBN());
            } else {
                showError("Không tìm thấy sách để cập nhật.");
            }
            });
        });
    }

    @FXML
    private void handleDelete() {
        if (resolveRole() != AccessRole.ADMIN) return;
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Vui lòng chọn sách cần xóa.");
            return;
        }
        Alert confirmation = createAlert(Alert.AlertType.CONFIRMATION,
                "Bạn có chắc muốn xóa sách ‘" + selected.getTenSach() + "’?");
        confirmation.setTitle("Xác nhận xóa");
        confirmation.setHeaderText(null);
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isPresent()) {
            runDatabaseAction(() -> {
                if (BookDAO.deleteBook(selected.getMaSach())) {
                    CoverImages.clearCache(selected.getMaISBN());
                    refreshBooks();
                }
                else showError("Không tìm thấy sách để xóa.");
            });
        }
    }

    @FXML
    private void handleSell() {
        if (resolveRole() != AccessRole.ADMIN) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Bán sách - tạo hóa đơn");
        ButtonType createType = new ButtonType("Tạo hóa đơn", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createType, ButtonType.CANCEL);
        styleDialogPane(dialog.getDialogPane());
        dialog.getDialogPane().setPrefWidth(760);
        dialog.getDialogPane().setPrefHeight(560);

        TextField customerField = new TextField();
        customerField.setPromptText("Tên khách hàng (để trống nếu là khách lẻ)");
        ComboBox<Book> bookPicker = new ComboBox<>(FXCollections.observableArrayList(allBooks));
        bookPicker.setMaxWidth(Double.MAX_VALUE);
        bookPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(Book book) {
                return book == null ? "" : book.getTenSach() + " — ISBN " + book.getMaISBN()
                        + " (còn " + book.getSoLuong() + ")";
            }

            @Override
            public Book fromString(String value) {
                return null;
            }
        });
        if (!bookPicker.getItems().isEmpty()) bookPicker.getSelectionModel().selectFirst();
        TextField quantityField = new TextField("1");
        quantityField.setPromptText("Số lượng");
        quantityField.setPrefWidth(82);

        ObservableList<SaleCartItem> cart = FXCollections.observableArrayList();
        TableView<SaleCartItem> cartTable = new TableView<>(cart);
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        cartTable.setPrefHeight(250);
        cartTable.setPlaceholder(new Label("Chưa có sách trong hóa đơn."));
        TableColumn<SaleCartItem, String> cartTitleColumn = new TableColumn<>("Sách");
        cartTitleColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().book().getTenSach()));
        TableColumn<SaleCartItem, Number> cartQuantityColumn = new TableColumn<>("Số lượng");
        cartQuantityColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().quantity()));
        TableColumn<SaleCartItem, String> cartPriceColumn = new TableColumn<>("Đơn giá");
        cartPriceColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                formatMoney(data.getValue().unitPrice())));
        TableColumn<SaleCartItem, String> cartTotalColumn = new TableColumn<>("Thành tiền");
        cartTotalColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                formatMoney(data.getValue().lineTotal())));
        cartTable.getColumns().add(cartTitleColumn);
        cartTable.getColumns().add(cartQuantityColumn);
        cartTable.getColumns().add(cartPriceColumn);
        cartTable.getColumns().add(cartTotalColumn);

        Label totalLabel = new Label("Tổng hóa đơn: 0 đ");
        totalLabel.getStyleClass().add("stat-value");
        Button addLineButton = new Button("Thêm vào hóa đơn");
        addLineButton.getStyleClass().add("button-neutral");
        addLineButton.setOnAction(event -> {
            Book book = bookPicker.getValue();
            if (book == null) {
                showError("Kho chưa có sách để bán.");
                return;
            }
            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
            } catch (NumberFormatException exception) {
                showError("Số lượng phải là số nguyên dương.");
                return;
            }
            if (quantity <= 0) {
                showError("Số lượng bán phải lớn hơn 0.");
                return;
            }
            if (quantity > book.getSoLuong()) {
                showError("Số lượng bán vượt tồn kho hiện tại (" + book.getSoLuong() + ").");
                return;
            }
            if (cart.stream().anyMatch(item -> item.book().getMaSach() == book.getMaSach())) {
                showInfo("Sách đã có trong hóa đơn. Hãy xóa dòng cũ nếu muốn đổi số lượng.");
                return;
            }
            cart.add(new SaleCartItem(book, quantity, BigDecimal.valueOf(book.getGia())));
            totalLabel.setText("Tổng hóa đơn: " + formatMoney(cart.stream()
                    .map(SaleCartItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add)));
            quantityField.setText("1");
        });

        Button removeLineButton = new Button("Xóa dòng");
        removeLineButton.getStyleClass().add("button-quiet");
        removeLineButton.disableProperty().bind(cartTable.getSelectionModel().selectedItemProperty().isNull());
        removeLineButton.setOnAction(event -> {
            SaleCartItem selected = cartTable.getSelectionModel().getSelectedItem();
            if (selected != null) cart.remove(selected);
            totalLabel.setText("Tổng hóa đơn: " + formatMoney(cart.stream()
                    .map(SaleCartItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add)));
        });

        HBox bookRow = new HBox(8, bookPicker, quantityField, addLineButton);
        bookRow.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(10,
                new Label("Khách hàng"), customerField,
                new Label("Chọn sách và số lượng"), bookRow,
                cartTable, new HBox(10, removeLineButton, totalLabel));
        content.setPadding(new Insets(8));
        dialog.getDialogPane().setContent(content);
        Button createButton = (Button) dialog.getDialogPane().lookupButton(createType);
        createButton.disableProperty().bind(javafx.beans.binding.Bindings.isEmpty(cart));
        dialog.setResultConverter(button -> button == createType ? button : null);

        if (dialog.showAndWait().filter(createType::equals).isPresent()) {
            List<InvoiceDAO.SaleLine> saleLines = cart.stream()
                    .map(item -> new InvoiceDAO.SaleLine(item.book().getMaSach(), item.quantity()))
                    .toList();
            try {
                InvoiceDAO.InvoiceSummary invoice = InvoiceDAO.createInvoice(customerField.getText(), saleLines);
                refreshBooks();
                showInfo("Đã tạo hóa đơn " + invoice.invoiceCode() + ". Tổng tiền: "
                        + formatMoney(BigDecimal.valueOf(invoice.totalAmount())));
            } catch (SQLException exception) {
                showError("Không thể tạo hóa đơn: " + exception.getMessage());
            }
        }
    }

    @FXML
    private void handleInvoiceHistory() {
        if (resolveRole() != AccessRole.ADMIN) return;

        try {
            List<InvoiceDAO.InvoiceSummary> invoices = InvoiceDAO.getAllInvoices();
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Quản lý hóa đơn - lịch sử mua hàng");
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            styleDialogPane(dialog.getDialogPane());
            dialog.getDialogPane().setPrefWidth(900);
            dialog.getDialogPane().setPrefHeight(660);

            TextField search = new TextField();
            search.setPromptText("Tìm theo mã hóa đơn hoặc tên khách hàng...");
            ObservableList<InvoiceDAO.InvoiceSummary> invoiceItems =
                    FXCollections.observableArrayList(invoices);
            FilteredList<InvoiceDAO.InvoiceSummary> filteredInvoices = new FilteredList<>(invoiceItems, item -> true);
            search.textProperty().addListener((observable, oldValue, newValue) -> {
                String query = normalize(newValue);
                filteredInvoices.setPredicate(invoice -> query.isEmpty()
                        || normalize(invoice.invoiceCode()).contains(query)
                        || normalize(invoice.customerName()).contains(query));
            });

            TableView<InvoiceDAO.InvoiceSummary> invoiceTable = new TableView<>(filteredInvoices);
            invoiceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            invoiceTable.setPrefHeight(260);
            invoiceTable.setPlaceholder(new Label("Chưa có hóa đơn bán sách."));
            TableColumn<InvoiceDAO.InvoiceSummary, String> invoiceCodeColumn = new TableColumn<>("Mã hóa đơn");
            invoiceCodeColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().invoiceCode()));
            TableColumn<InvoiceDAO.InvoiceSummary, String> invoiceDateColumn = new TableColumn<>("Thời gian");
            invoiceDateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    formatInvoiceDate(data.getValue().createdAt())));
            TableColumn<InvoiceDAO.InvoiceSummary, String> customerColumn = new TableColumn<>("Khách hàng");
            customerColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().customerName()));
            TableColumn<InvoiceDAO.InvoiceSummary, String> invoiceTotalColumn = new TableColumn<>("Tổng tiền");
            invoiceTotalColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    formatMoney(BigDecimal.valueOf(data.getValue().totalAmount()))));
            invoiceTable.getColumns().add(invoiceCodeColumn);
            invoiceTable.getColumns().add(invoiceDateColumn);
            invoiceTable.getColumns().add(customerColumn);
            invoiceTable.getColumns().add(invoiceTotalColumn);

            Label selectedInvoiceLabel = new Label("Chọn hóa đơn để xem các sách đã bán.");
            TableView<InvoiceDAO.InvoiceLine> lineTable = new TableView<>();
            lineTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            lineTable.setPrefHeight(240);
            TableColumn<InvoiceDAO.InvoiceLine, String> lineTitleColumn = new TableColumn<>("Sách");
            lineTitleColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().title()));
            TableColumn<InvoiceDAO.InvoiceLine, String> lineIsbnColumn = new TableColumn<>("ISBN");
            lineIsbnColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().isbn()));
            TableColumn<InvoiceDAO.InvoiceLine, Number> lineQuantityColumn = new TableColumn<>("SL");
            lineQuantityColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().quantity()));
            TableColumn<InvoiceDAO.InvoiceLine, String> linePriceColumn = new TableColumn<>("Đơn giá");
            linePriceColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    formatMoney(BigDecimal.valueOf(data.getValue().unitPrice()))));
            TableColumn<InvoiceDAO.InvoiceLine, String> lineTotalColumn = new TableColumn<>("Thành tiền");
            lineTotalColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    formatMoney(BigDecimal.valueOf(data.getValue().lineTotal()))));
            lineTable.getColumns().add(lineTitleColumn);
            lineTable.getColumns().add(lineIsbnColumn);
            lineTable.getColumns().add(lineQuantityColumn);
            lineTable.getColumns().add(linePriceColumn);
            lineTable.getColumns().add(lineTotalColumn);
            invoiceTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selected) -> {
                if (selected == null) {
                    lineTable.getItems().clear();
                    selectedInvoiceLabel.setText("Chọn hóa đơn để xem các sách đã bán.");
                    return;
                }
                selectedInvoiceLabel.setText("Chi tiết " + selected.invoiceCode() + " — "
                        + selected.customerName() + " — "
                        + formatMoney(BigDecimal.valueOf(selected.totalAmount())));
                try {
                    lineTable.getItems().setAll(InvoiceDAO.getInvoiceLines(selected.invoiceCode()));
                } catch (SQLException exception) {
                    showError("Không thể tải chi tiết hóa đơn: " + exception.getMessage());
                }
            });

            VBox content = new VBox(9, new Label("Lịch sử hóa đơn"), search, invoiceTable,
                    new Separator(), selectedInvoiceLabel, lineTable);
            content.setPadding(new Insets(8));
            dialog.getDialogPane().setContent(content);
            dialog.setResultConverter(button -> null);
            if (!invoiceTable.getItems().isEmpty()) invoiceTable.getSelectionModel().selectFirst();
            dialog.showAndWait();
        } catch (SQLException exception) {
            showError("Không thể tải lịch sử hóa đơn: " + exception.getMessage());
        }
    }

    private String formatInvoiceDate(LocalDateTime dateTime) {
        return dateTime == null ? "" : DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").format(dateTime);
    }

    private void refreshBooks() {
        runDatabaseAction(() -> {
            allBooks.setAll(BookDAO.getAllBooks());
            updateGenreOptions();
            updateStatistics();
            applyFilters();
            bookTable.getSelectionModel().clearSelection();
        });
    }

    private void updateGenreOptions() {
        String selected = genreFilter.getValue();
        List<String> genres = allBooks.stream()
                .map(Book::getTheLoai)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted(Comparator.comparing(this::normalize))
                .toList();
        genreFilter.setItems(FXCollections.observableArrayList(ALL_GENRES));
        genreFilter.getItems().addAll(genres);
        genreFilter.getSelectionModel().select(genres.contains(selected) ? selected : ALL_GENRES);
    }

    private void updateStatistics() {
        long quantity = 0;
        long lowStock = 0;
        long outOfStock = 0;
        BigDecimal inventoryValue = BigDecimal.ZERO;
        for (Book book : allBooks) {
            quantity += book.getSoLuong();
            if (book.getSoLuong() < 10) lowStock++;
            if (book.getSoLuong() == 0) outOfStock++;
            inventoryValue = inventoryValue.add(BigDecimal.valueOf(book.getGia())
                    .multiply(BigDecimal.valueOf(book.getSoLuong())));
        }
        totalTitlesLabel.setText(String.valueOf(allBooks.size()));
        totalQuantityLabel.setText(String.valueOf(quantity));
        totalValueLabel.setText(formatMoney(inventoryValue));
        lowStockLabel.setText(String.valueOf(lowStock));
        outOfStockLabel.setText(String.valueOf(outOfStock));
    }

    private void applyFilters() {
        if (filteredBooks == null) return;
        String query = normalize(searchField.getText());
        String selectedGenre = genreFilter.getValue();
        filteredBooks.setPredicate(book -> {
            boolean matchesGenre = selectedGenre == null || ALL_GENRES.equals(selectedGenre)
                    || selectedGenre.equals(book.getTheLoai());
            boolean matchesAvailability = !inStockFilter.isSelected() || book.getSoLuong() > 0;
            boolean matchesFavorite = !favoritesFilter.isSelected()
                    || favoriteBookIds.contains(book.getMaSach());
            boolean matchesQuery = query.isEmpty()
                    || normalize(book.getTenSach()).contains(query)
                    || normalize(book.getTacGia()).contains(query)
                    || normalize(book.getMaISBN()).contains(query);
            return matchesGenre && matchesAvailability && matchesFavorite && matchesQuery;
        });
        updateStatusAndPlaceholder(query, selectedGenre);
    }

    private void updateStatusAndPlaceholder(String query, String selectedGenre) {
        int total = allBooks.size();
        int visible = filteredBooks.size();
        boolean filtering = !query.isEmpty() || (selectedGenre != null && !ALL_GENRES.equals(selectedGenre))
                || inStockFilter.isSelected() || favoritesFilter.isSelected();
        statusLabel.setText(filtering
                ? "Hiển thị " + visible + " / Tổng " + total + " sách"
                : "Tổng số sách: " + total);
        if (total == 0) {
            emptyMessageLabel.setText("Chưa có sách nào, bấm Thêm sách để bắt đầu");
            emptyHintLabel.setText("");
        } else if (visible == 0) {
            emptyMessageLabel.setText("Không tìm thấy sách phù hợp");
            emptyHintLabel.setText("Thử xóa nội dung tìm kiếm hoặc chọn Tất cả thể loại.");
        } else {
            emptyMessageLabel.setText("");
            emptyHintLabel.setText("");
        }
    }

    private String normalize(String value) {
        if (value == null) return "";
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return decomposed.toLowerCase(Locale.ROOT).trim();
    }

    private int genreColorIndex(String genre) {
        return CoverImages.genrePaletteIndex(genre);
    }

    private boolean canApplyCoverChange(BookDialogResult result) {
        try {
            if (result.selectedCover() != null) {
                CoverImages.validateImageFile(result.selectedCover());
                if (CoverImages.sanitizeIsbn(result.book().getMaISBN()).isEmpty()) {
                    showError("ISBN cần có chữ cái, số hoặc dấu gạch ngang để lưu ảnh bìa.");
                    return false;
                }
            }
            if (result.originalIsbn() != null && result.selectedCover() == null && !result.removeCover()
                    && !CoverImages.sanitizeIsbn(result.originalIsbn())
                    .equalsIgnoreCase(CoverImages.sanitizeIsbn(result.book().getMaISBN()))) {
                Optional<Path> oldCover = CoverImages.findCoverFile(result.originalIsbn());
                Optional<Path> newCover = CoverImages.findCoverFile(result.book().getMaISBN());
                if (oldCover.isPresent() && newCover.isPresent()) {
                    showError("ISBN mới đã có ảnh bìa. Không thể chuyển ảnh để tránh ghi đè.");
                    return false;
                }
            }
            return true;
        } catch (IOException | SecurityException exception) {
            showError("Không thể kiểm tra ảnh bìa: " + exception.getMessage());
            return false;
        }
    }

    private void saveCoverChange(BookDialogResult result) {
        try {
            if (result.selectedCover() != null) {
                CoverImages.copySelectedCover(result.selectedCover(), result.book().getMaISBN());
            } else if (result.removeCover() && result.originalIsbn() != null) {
                CoverImages.removeCover(result.originalIsbn());
            } else if (result.originalIsbn() != null
                    && !CoverImages.sanitizeIsbn(result.originalIsbn())
                    .equalsIgnoreCase(CoverImages.sanitizeIsbn(result.book().getMaISBN()))) {
                CoverImages.moveCover(result.originalIsbn(), result.book().getMaISBN());
            }
        } catch (IOException | SecurityException exception) {
            showError("Đã lưu thông tin sách nhưng không thể cập nhật ảnh bìa: " + exception.getMessage());
        }
    }

    private void selectSavedBook(String isbn) {
        for (int index = 0; index < bookTable.getItems().size(); index++) {
            if (isbn.equals(bookTable.getItems().get(index).getMaISBN())) {
                bookTable.getSelectionModel().select(index);
                bookTable.scrollTo(index);
                return;
            }
        }
    }

    private boolean hasDuplicateIsbn(String isbn, int exceptBookId) throws SQLException {
        if (isbn == null || isbn.isBlank()) return false;
        if (!BookDAO.existsByISBN(isbn.trim())) return false;
        Book found = BookDAO.getBookByISBN(isbn.trim());
        return found != null && found.getMaSach() != exceptBookId;
    }

    private Optional<BookDialogResult> showBookDialog(Book original) {
        Dialog<BookDialogResult> dialog = new Dialog<>();
        boolean adding = original == null;
        dialog.setTitle(adding ? "Thêm sách" : "Sửa sách");
        dialog.setHeaderText("Nhập thông tin sách");
        ButtonType saveType = new ButtonType(adding ? "Thêm" : "Lưu", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        styleDialogPane(dialog.getDialogPane());

        TextField title = textField(adding ? "" : original.getTenSach());
        TextField author = textField(adding ? "" : original.getTacGia());
        TextField isbn = textField(adding ? "" : original.getMaISBN());
        TextField genre = textField(adding ? "" : original.getTheLoai());
        TextField year = textField(adding ? "" : String.valueOf(original.getNamXuatBan()));
        TextField quantity = textField(adding ? "" : String.valueOf(original.getSoLuong()));
        TextField price = textField(adding ? "" : String.valueOf(original.getGia()));
        TextField description = textField(adding ? "" : original.getMoTa());
        Path existingCover = adding ? null : CoverImages.findCoverFile(original.getMaISBN()).orElse(null);
        Path[] selectedCover = {null};
        boolean[] removeCover = {false};

        GridPane form = new GridPane();
        form.getStyleClass().add("book-form");
        form.setHgap(12);
        form.setVgap(8);
        form.setPadding(new Insets(12));
        String[] labels = {"Tên sách *", "Tác giả *", "ISBN *", "Thể loại *", "Năm xuất bản *", "Số lượng *", "Giá *", "Mô tả"};
        TextField[] fields = {title, author, isbn, genre, year, quantity, price, description};
        for (int row = 0; row < labels.length; row++) {
            Label fieldLabel = new Label(labels[row]);
            fieldLabel.getStyleClass().add("field-label");
            form.add(fieldLabel, 0, row);
            form.add(fields[row], 1, row);
            fields[row].setPrefColumnCount(25);
            fields[row].getStyleClass().add("dialog-input");
        }

        CoverDisplay coverPreview = new CoverDisplay(new StackPane(), 120, 180, "cover-dialog-preview");
        Runnable updatePreview = () -> {
            if (selectedCover[0] != null) {
                coverPreview.showPath(selectedCover[0], title.getText(), genre.getText());
            } else if (!removeCover[0] && existingCover != null) {
                coverPreview.showPath(existingCover, title.getText(), genre.getText());
            } else {
                coverPreview.showDefault(title.getText(), genre.getText());
            }
        };
        title.textProperty().addListener((observable, oldValue, newValue) -> {
            if (selectedCover[0] == null && (removeCover[0] || existingCover == null)) updatePreview.run();
        });
        genre.textProperty().addListener((observable, oldValue, newValue) -> {
            if (selectedCover[0] == null && (removeCover[0] || existingCover == null)) updatePreview.run();
        });
        updatePreview.run();

        Button chooseCoverButton = new Button("Chọn ảnh bìa");
        chooseCoverButton.getStyleClass().add("button-neutral");
        chooseCoverButton.setOnAction(event -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Chọn ảnh bìa sách");
            FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter(
                    "Ảnh bìa (*.jpg, *.jpeg, *.png)", "*.jpg", "*.JPG", "*.jpeg", "*.JPEG", "*.png", "*.PNG");
            chooser.getExtensionFilters().add(imageFilter);
            File file = chooser.showOpenDialog((Stage) bookTable.getScene().getWindow());
            if (file == null) return;
            try {
                CoverImages.validateImageFile(file.toPath());
                selectedCover[0] = file.toPath();
                removeCover[0] = false;
                updatePreview.run();
            } catch (IOException | SecurityException exception) {
                showError("Không thể chọn ảnh bìa: " + exception.getMessage());
            }
        });
        Button removeCoverButton = new Button("Bỏ ảnh");
        removeCoverButton.getStyleClass().add("button-quiet");
        removeCoverButton.setOnAction(event -> {
            selectedCover[0] = null;
            removeCover[0] = true;
            updatePreview.run();
        });
        VBox coverControls = new VBox(8, coverPreview.frame, chooseCoverButton, removeCoverButton);
        coverControls.getStyleClass().add("cover-picker");
        coverControls.setAlignment(Pos.TOP_CENTER);
        HBox dialogContent = new HBox(16, form, coverControls);
        dialogContent.getStyleClass().add("book-dialog-content");
        dialog.getDialogPane().setContent(dialogContent);

        Label validationMessage = new Label();
        validationMessage.getStyleClass().add("dialog-error");
        validationMessage.setWrapText(true);
        form.add(validationMessage, 0, labels.length, 2, 1);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                parseBook(title, author, isbn, genre, year, quantity, price, description);
                validationMessage.setText("");
            } catch (IllegalArgumentException ex) {
                event.consume();
                validationMessage.setText(ex.getMessage());
            }
        });
        dialog.setResultConverter(button -> button == saveType
                ? new BookDialogResult(parseBook(title, author, isbn, genre, year, quantity, price, description),
                        selectedCover[0], removeCover[0], adding ? null : original.getMaISBN())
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
                throw new IllegalArgumentException("Số lượng và giá phải là số không âm hợp lệ.");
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

    private Alert createAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        styleDialogPane(alert.getDialogPane());
        return alert;
    }

    private void styleDialogPane(DialogPane pane) {
        pane.getStyleClass().add("home-dialog");
        URL stylesheet = HomeController.class.getResource("home.css");
        if (stylesheet != null && !pane.getStylesheets().contains(stylesheet.toExternalForm())) {
            pane.getStylesheets().add(stylesheet.toExternalForm());
        }
    }

    private void showInfo(String message) {
        createAlert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showError(String message) {
        createAlert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private String formatMoney(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0 'đ'",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
        return format.format(amount);
    }

    private static void drawDefaultCover(Canvas canvas, String title, String genre) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        int paletteIndex = CoverImages.genrePaletteIndex(genre);
        Color base = CoverImages.genrePaletteBackground(paletteIndex);
        Color accent = CoverImages.genrePaletteAccent(paletteIndex);
        graphics.clearRect(0, 0, width, height);
        graphics.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, base.brighter()), new Stop(1, base)));
        graphics.fillRoundRect(0, 0, width, height, 10, 10);
        graphics.setFill(Color.color(1, 1, 1, 0.32));
        graphics.fillRoundRect(width * 0.13, height * 0.11, width * 0.74, height * 0.78, 7, 7);
        graphics.setStroke(Color.color(1, 1, 1, 0.78));
        graphics.setLineWidth(Math.max(1, width * 0.018));
        graphics.strokeLine(width * 0.25, height * 0.2, width * 0.75, height * 0.2);
        graphics.strokeLine(width * 0.25, height * 0.8, width * 0.75, height * 0.8);

        String initial = title == null || title.isBlank()
                ? "S" : title.trim().substring(0, 1).toUpperCase(Locale.forLanguageTag("vi-VN"));
        double fontSize = Math.max(14, Math.min(width * 0.46, height * 0.2));
        Font font = Font.font("Segoe UI", FontWeight.BOLD, fontSize);
        Text measured = new Text(initial);
        measured.setFont(font);
        graphics.setFont(font);
        graphics.setFill(accent);
        graphics.fillText(initial, (width - measured.getLayoutBounds().getWidth()) / 2,
                (height - measured.getLayoutBounds().getHeight()) / 2 - measured.getLayoutBounds().getMinY());
    }

    private final class FavoriteTableCell extends TableCell<Book, Book> {
        private final Button favoriteButton = new Button();

        private FavoriteTableCell() {
            setAlignment(Pos.CENTER);
            getStyleClass().add("favorite-cell");
            favoriteButton.getStyleClass().add("favorite-button");
            favoriteButton.setFocusTraversable(false);
            favoriteButton.setOnAction(event -> {
                Book book = getItem();
                if (book != null) {
                    bookTable.getSelectionModel().select(book);
                    toggleFavorite(book);
                }
            });
        }

        @Override
        protected void updateItem(Book book, boolean empty) {
            super.updateItem(book, empty);
            if (empty || book == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            boolean favorite = favoriteBookIds.contains(book.getMaSach());
            favoriteButton.setText(favorite ? "★" : "☆");
            favoriteButton.setTooltip(new Tooltip(favorite ? "Bỏ yêu thích" : "Thêm yêu thích"));
            setText(null);
            setGraphic(favoriteButton);
        }
    }

    private final class CoverTableCell extends TableCell<Book, Book> {
        private final CoverDisplay coverDisplay = new CoverDisplay(new StackPane(), 42.67, 64, "cover-thumbnail");

        private CoverTableCell() {
            setAlignment(Pos.CENTER);
            getStyleClass().add("cover-cell");
        }

        @Override
        protected void updateItem(Book book, boolean empty) {
            super.updateItem(book, empty);
            if (empty || book == null) {
                coverDisplay.clear();
                setGraphic(null);
                return;
            }
            coverDisplay.showBook(book);
            setGraphic(coverDisplay.frame);
        }
    }

    private final class CoverDisplay {
        private final StackPane frame;
        private final StackPane placeholder;
        private final Canvas placeholderCanvas;
        private final ImageView imageView;
        private final double width;
        private final double height;
        private Image observedImage;
        private ChangeListener<Boolean> errorListener;
        private ChangeListener<Number> progressListener;

        private CoverDisplay(StackPane frame, double width, double height, String styleClass) {
            this.frame = frame;
            this.width = width;
            this.height = height;
            if (!this.frame.getStyleClass().contains("cover-frame")) this.frame.getStyleClass().add("cover-frame");
            if (!this.frame.getStyleClass().contains(styleClass)) this.frame.getStyleClass().add(styleClass);
            this.frame.setMinSize(width, height);
            this.frame.setPrefSize(width, height);
            this.frame.setMaxSize(width, height);
            this.placeholderCanvas = new Canvas(width, height);
            this.placeholder = new StackPane(placeholderCanvas);
            this.placeholder.getStyleClass().add("cover-fallback");
            this.imageView = new ImageView();
            this.imageView.setFitWidth(width);
            this.imageView.setFitHeight(height);
            this.imageView.setPreserveRatio(true);
            this.imageView.setSmooth(true);
            Rectangle clip = new Rectangle(width, height);
            clip.setArcWidth(8);
            clip.setArcHeight(8);
            this.imageView.setClip(clip);
            this.frame.getChildren().setAll(placeholder, imageView);
            showDefault("Sách", "");
        }

        private void showBook(Book book) {
            if (book == null) {
                clear();
                return;
            }
            drawDefaultCover(placeholderCanvas, book.getTenSach(), book.getTheLoai());
            setImage(CoverImages.load(book.getMaISBN(), width, height));
        }

        private void showPath(Path path, String title, String genre) {
            drawDefaultCover(placeholderCanvas, title, genre);
            setImage(CoverImages.loadFromPath(path, width, height));
        }

        private void showDefault(String title, String genre) {
            detachImageListeners();
            imageView.setImage(null);
            imageView.setVisible(false);
            placeholder.setVisible(true);
            drawDefaultCover(placeholderCanvas, title, genre);
        }

        private void clear() {
            detachImageListeners();
            imageView.setImage(null);
            imageView.setVisible(false);
            placeholder.setVisible(false);
        }

        private void setImage(Image image) {
            detachImageListeners();
            imageView.setImage(image);
            if (image == null || image.isError()) {
                imageView.setVisible(false);
                placeholder.setVisible(true);
                return;
            }

            observedImage = image;
            imageView.setVisible(false);
            placeholder.setVisible(true);
            errorListener = (observable, oldValue, hasError) -> {
                if (hasError && observedImage == image) {
                    imageView.setVisible(false);
                    placeholder.setVisible(true);
                }
            };
            progressListener = (observable, oldValue, progress) -> {
                if (observedImage == image && progress.doubleValue() >= 1 && !image.isError()) {
                    placeholder.setVisible(false);
                    imageView.setVisible(true);
                }
            };
            image.errorProperty().addListener(errorListener);
            image.progressProperty().addListener(progressListener);
            if (image.getProgress() >= 1 && !image.isError()) {
                placeholder.setVisible(false);
                imageView.setVisible(true);
            }
        }

        private void detachImageListeners() {
            if (observedImage != null) {
                if (errorListener != null) observedImage.errorProperty().removeListener(errorListener);
                if (progressListener != null) observedImage.progressProperty().removeListener(progressListener);
            }
            observedImage = null;
            errorListener = null;
            progressListener = null;
        }
    }

    private record BookDialogResult(Book book, Path selectedCover, boolean removeCover, String originalIsbn) {
    }

    private record SaleCartItem(Book book, int quantity, BigDecimal unitPrice) {
        private BigDecimal lineTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    private enum AccessRole {
        ADMIN,
        READER,
        GUEST
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }
}
