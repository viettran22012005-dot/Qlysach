package dao;

import model.Book;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * DAO truy cập dữ liệu sách trong Access.
 * Các phương thức công khai là static, gọi trực tiếp bằng {@code BookDAO.xxx()}, không cần tạo đối tượng.
 * Cơ sở dữ liệu được đọc từ {@code lib/QLSach.accdb} tính theo thư mục chạy chương trình; cần UCanAccess trên classpath.
 *
 * <p>Ví dụ:
 * <pre>{@code
 * try { List<Book> books = BookDAO.getAllBooks(); }
 * catch (SQLException e) { e.printStackTrace(); }
 * }</pre>
 */
public class BookDAO {
    private static final String TABLE = "[tblBook]";

    private static Connection getConnection() throws SQLException {
        Path databaseFile = Paths.get(System.getProperty("user.dir"), "lib", "QLSach.accdb")
                .toAbsolutePath()
                .normalize();
        // Report the resolved database path when the Access file is missing.
        if (!Files.isRegularFile(databaseFile)) {
            throw new SQLException("Không tìm thấy cơ sở dữ liệu: " + databaseFile);
        }
        String databasePath = databaseFile.toString().replace('\\', '/');
        return DriverManager.getConnection("jdbc:ucanaccess://" + databasePath);
    }

    /**
     * Lấy toàn bộ sách.
     *
     * @return danh sách sách; không bao giờ null, rỗng nếu chưa có dữ liệu
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static List<Book> getAllBooks() throws SQLException {
        String sql = "SELECT [BookID], [Title], [Author], [ISBN], [Genre], [PublishYear], [Quantity], [Price], "
                + "[Description] FROM " + TABLE + " ORDER BY [BookID]";
        List<Book> books = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                books.add(mapBook(resultSet));
            }
        }
        return books;
    }

    /**
     * Tìm sách theo mã.
     *
     * @param bookId mã sách
     * @return sách tương ứng, hoặc null nếu không tìm thấy
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static Book getBookById(int bookId) throws SQLException {
        String sql = "SELECT [BookID], [Title], [Author], [ISBN], [Genre], [PublishYear], [Quantity], [Price], "
                + "[Description] FROM " + TABLE + " WHERE [BookID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapBook(resultSet) : null;
            }
        }
    }

    /**
     * Tìm sách theo ISBN.
     *
     * @param isbn ISBN cần tìm
     * @return sách tương ứng, hoặc null nếu không tìm thấy
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static Book getBookByISBN(String isbn) throws SQLException {
        String sql = "SELECT [BookID], [Title], [Author], [ISBN], [Genre], [PublishYear], [Quantity], [Price], "
                + "[Description] FROM " + TABLE + " WHERE [ISBN] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapBook(resultSet) : null;
            }
        }
    }

    /**
     * Kiểm tra ISBN đã được sử dụng hay chưa.
     *
     * @param isbn ISBN cần kiểm tra
     * @return true nếu ISBN tồn tại, false nếu không tồn tại
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static boolean existsByISBN(String isbn) throws SQLException {
        String sql = "SELECT 1 FROM " + TABLE + " WHERE [ISBN] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, isbn);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    /**
     * Thêm sách mới.
     *
     * @param book thông tin sách cần thêm
     * @return true nếu thêm được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu, bao gồm ISBN vi phạm ràng buộc duy nhất
     */
    public static boolean addBook(Book book) throws SQLException {
        Objects.requireNonNull(book, "book");
        String sql = "INSERT INTO " + TABLE
                + " ([Title], [Author], [ISBN], [Genre], [PublishYear], [Quantity], [Price], [Description])"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setBookFields(statement, book);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Cập nhật sách theo mã có trong đối tượng.
     *
     * @param book thông tin sách sau khi cập nhật
     * @return true nếu cập nhật được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu
     */
    public static boolean updateBook(Book book) throws SQLException {
        Objects.requireNonNull(book, "book");
        String sql = "UPDATE " + TABLE
                + " SET [Title] = ?, [Author] = ?, [ISBN] = ?, [Genre] = ?, [PublishYear] = ?, [Quantity] = ?, "
                + "[Price] = ?, [Description] = ? WHERE [BookID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setBookFields(statement, book);
            statement.setInt(9, book.getMaSach());
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Xóa sách theo mã.
     *
     * @param bookId mã sách cần xóa
     * @return true nếu xóa được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu
     */
    public static boolean deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM " + TABLE + " WHERE [BookID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookId);
            return statement.executeUpdate() == 1;
        }
    }

    private static Book mapBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt("BookID"),
                resultSet.getString("Title"),
                resultSet.getString("Author"),
                resultSet.getString("ISBN"),
                resultSet.getString("Genre"),
                resultSet.getInt("PublishYear"),
                resultSet.getInt("Quantity"),
                resultSet.getDouble("Price"),
                resultSet.getString("Description")
        );
    }

    private static void setBookFields(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getTenSach());
        statement.setString(2, book.getTacGia());
        statement.setString(3, book.getMaISBN());
        statement.setString(4, book.getTheLoai());
        statement.setInt(5, book.getNamXuatBan());
        statement.setInt(6, book.getSoLuong());
        statement.setDouble(7, book.getGia());
        statement.setString(8, book.getMoTa());
    }
}
