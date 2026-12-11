package dao;

import model.User;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * DAO truy cập dữ liệu người dùng trong Access.
 * Các phương thức công khai là static, gọi trực tiếp bằng {@code UserDAO.xxx()}, không cần tạo đối tượng.
 * Cơ sở dữ liệu được đọc từ {@code lib/QLSach.accdb} tính theo thư mục chạy chương trình; cần UCanAccess trên classpath.
 *
 * <p>Ví dụ:
 * <pre>{@code
 * try { List<User> users = UserDAO.getAllUsers(); }
 * catch (SQLException e) { e.printStackTrace(); }
 * }</pre>
 */
public class UserDAO {
    private static final String TABLE = "[tblUser]";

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
     * Lấy toàn bộ người dùng.
     *
     * @return danh sách người dùng; không bao giờ null, rỗng nếu chưa có dữ liệu
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static List<User> getAllUsers() throws SQLException {
        String sql = "SELECT [UserID], [Email], [Fullname], [Gender], [Birthday], [Course], [Password] "
                + "FROM " + TABLE + " ORDER BY [UserID]";
        List<User> users = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }
        return users;
    }

    /**
     * Tìm người dùng theo mã.
     *
     * @param userId mã người dùng
     * @return người dùng tương ứng, hoặc null nếu không tìm thấy
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static User getUserById(int userId) throws SQLException {
        String sql = "SELECT [UserID], [Email], [Fullname], [Gender], [Birthday], [Course], [Password] "
                + "FROM " + TABLE + " WHERE [UserID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapUser(resultSet) : null;
            }
        }
    }

    /**
     * Tìm người dùng theo email.
     *
     * @param email email cần tìm
     * @return người dùng tương ứng, hoặc null nếu không tìm thấy
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT [UserID], [Email], [Fullname], [Gender], [Birthday], [Course], [Password] "
                + "FROM " + TABLE + " WHERE [Email] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapUser(resultSet) : null;
            }
        }
    }

    /**
     * Kiểm tra email đã được sử dụng hay chưa.
     *
     * @param email email cần kiểm tra
     * @return true nếu email tồn tại, false nếu không tồn tại
     * @throws SQLException nếu có lỗi truy vấn cơ sở dữ liệu
     */
    public static boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM " + TABLE + " WHERE [Email] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    /**
     * Thêm người dùng mới. Phương thức không tự kiểm tra email trùng; nên gọi {@link #existsByEmail(String)} trước.
     *
     * @param user thông tin người dùng cần thêm
     * @return true nếu thêm được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu, bao gồm email vi phạm ràng buộc duy nhất
     */
    public static boolean addUser(User user) throws SQLException {
        Objects.requireNonNull(user, "user");
        String sql = "INSERT INTO " + TABLE
                + " ([Email], [Fullname], [Gender], [Birthday], [Course], [Password])"
                + " VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getHoTen());
            statement.setBoolean(3, user.isGioiTinh());
            setBirthday(statement, 4, user);
            statement.setString(5, user.getKhoaHoc());
            statement.setString(6, user.getMatKhau());
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Cập nhật người dùng theo mã có trong đối tượng.
     *
     * @param user thông tin người dùng sau khi cập nhật
     * @return true nếu cập nhật được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu
     */
    public static boolean updateUser(User user) throws SQLException {
        Objects.requireNonNull(user, "user");
        String sql = "UPDATE " + TABLE
                + " SET [Email] = ?, [Fullname] = ?, [Gender] = ?, [Birthday] = ?, [Course] = ?, [Password] = ?"
                + " WHERE [UserID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getHoTen());
            statement.setBoolean(3, user.isGioiTinh());
            setBirthday(statement, 4, user);
            statement.setString(5, user.getKhoaHoc());
            statement.setString(6, user.getMatKhau());
            statement.setInt(7, user.getMaNguoiDung());
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Xóa người dùng theo mã.
     *
     * @param userId mã người dùng cần xóa
     * @return true nếu xóa được một dòng, false nếu không có dòng nào bị ảnh hưởng
     * @throws SQLException nếu có lỗi khi ghi cơ sở dữ liệu
     */
    public static boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM " + TABLE + " WHERE [UserID] = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            return statement.executeUpdate() == 1;
        }
    }

    private static User mapUser(ResultSet resultSet) throws SQLException {
        Timestamp birthday = resultSet.getTimestamp("Birthday");
        return new User(
                resultSet.getInt("UserID"),
                resultSet.getString("Email"),
                resultSet.getString("Fullname"),
                resultSet.getBoolean("Gender"),
                birthday == null ? null : birthday.toLocalDateTime().toLocalDate(),
                resultSet.getString("Course"),
                resultSet.getString("Password")
        );
    }

    private static void setBirthday(PreparedStatement statement, int parameterIndex, User user)
            throws SQLException {
        if (user.getNgaySinh() == null) {
            statement.setNull(parameterIndex, Types.TIMESTAMP);
        } else {
            statement.setTimestamp(parameterIndex, Timestamp.valueOf(user.getNgaySinh().atStartOfDay()));
        }
    }
}
