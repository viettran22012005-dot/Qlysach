package dao;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Creates atomic book sales and reads invoice history in Access. */
public final class InvoiceDAO {
    private static final String INVOICE_TABLE = "tblInvoice";
    private static final String LINE_TABLE = "tblInvoiceLine";
    private static final DateTimeFormatter INVOICE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private InvoiceDAO() { }

    public record SaleLine(int bookId, int quantity) { }

    public record InvoiceSummary(String invoiceCode, LocalDateTime createdAt,
                                 String customerName, double totalAmount) { }

    public record InvoiceLine(String title, String isbn, int quantity,
                              double unitPrice, double lineTotal) { }

    /** Add invoice tables to older database copies the first time this feature is used. */
    public static void ensureSchema() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            if (!tableExists(connection, INVOICE_TABLE)) {
                createTableIfStillMissing(connection, statement, INVOICE_TABLE,
                        "CREATE TABLE [tblInvoice] ("
                                + "[InvoiceCode] TEXT(40) NOT NULL, "
                                + "[CreatedAt] DATETIME NOT NULL, "
                                + "[CustomerName] TEXT(255) NOT NULL, "
                                + "[TotalAmount] DOUBLE NOT NULL, "
                                + "CONSTRAINT [PK_tblInvoice] PRIMARY KEY ([InvoiceCode]))");
            }
            if (!tableExists(connection, LINE_TABLE)) {
                createTableIfStillMissing(connection, statement, LINE_TABLE,
                        "CREATE TABLE [tblInvoiceLine] ("
                                + "[InvoiceCode] TEXT(40) NOT NULL, "
                                + "[LineNo] LONG NOT NULL, "
                                + "[BookID] LONG NOT NULL, "
                                + "[BookTitle] TEXT(255) NOT NULL, "
                                + "[ISBN] TEXT(50), "
                                + "[Quantity] LONG NOT NULL, "
                                + "[UnitPrice] DOUBLE NOT NULL, "
                                + "[LineTotal] DOUBLE NOT NULL, "
                                + "CONSTRAINT [PK_tblInvoiceLine] PRIMARY KEY ([InvoiceCode], [LineNo]))");
            }
        }
    }

    /** Decrease stock and write the invoice header and lines as one database transaction. */
    public static InvoiceSummary createInvoice(String customerName, List<SaleLine> requestedLines)
            throws SQLException {
        if (requestedLines == null || requestedLines.isEmpty()) {
            throw new SQLException("Hóa đơn phải có ít nhất một sách.");
        }

        Map<Integer, Integer> quantities = new LinkedHashMap<>();
        for (SaleLine line : requestedLines) {
            if (line == null || line.bookId() <= 0 || line.quantity() <= 0) {
                throw new SQLException("Mã sách và số lượng bán không hợp lệ.");
            }
            long combined = (long) quantities.getOrDefault(line.bookId(), 0) + line.quantity();
            if (combined > Integer.MAX_VALUE) throw new SQLException("Số lượng bán vượt giới hạn.");
            quantities.put(line.bookId(), (int) combined);
        }

        ensureSchema();
        LocalDateTime createdAt = LocalDateTime.now();
        String invoiceCode = "HD-" + INVOICE_TIME.format(createdAt) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        String customer = customerName == null || customerName.isBlank() ? "Khách lẻ" : customerName.trim();
        if (customer.length() > 255) throw new SQLException("Tên khách hàng tối đa 255 ký tự.");
        List<InvoiceLine> savedLines = new ArrayList<>();
        double totalAmount = 0;

        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                String selectBook = "SELECT [Title], [ISBN], [Price] FROM [tblBook] WHERE [BookID] = ?";
                String decreaseStock = "UPDATE [tblBook] SET [Quantity] = [Quantity] - ? "
                        + "WHERE [BookID] = ? AND [Quantity] >= ?";
                try (PreparedStatement select = connection.prepareStatement(selectBook);
                     PreparedStatement update = connection.prepareStatement(decreaseStock)) {
                    for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
                        int bookId = entry.getKey();
                        int quantity = entry.getValue();
                        String title;
                        String isbn;
                        double unitPrice;
                        select.setInt(1, bookId);
                        try (ResultSet row = select.executeQuery()) {
                            if (!row.next()) throw new SQLException("Không tìm thấy sách mã " + bookId + ".");
                            title = row.getString("Title");
                            isbn = row.getString("ISBN");
                            unitPrice = row.getDouble("Price");
                        }
                        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
                            throw new SQLException("Giá sách không hợp lệ: " + title);
                        }
                        update.setInt(1, quantity);
                        update.setInt(2, bookId);
                        update.setInt(3, quantity);
                        if (update.executeUpdate() != 1) {
                            throw new SQLException("Số lượng tồn kho không đủ cho sách: " + title);
                        }
                        double lineTotal = unitPrice * quantity;
                        if (!Double.isFinite(lineTotal)) throw new SQLException("Thành tiền vượt giới hạn.");
                        totalAmount += lineTotal;
                        savedLines.add(new InvoiceLine(title, isbn, quantity, unitPrice, lineTotal));
                    }
                }

                if (!Double.isFinite(totalAmount)) throw new SQLException("Tổng hóa đơn vượt giới hạn.");
                try (PreparedStatement insertInvoice = connection.prepareStatement(
                        "INSERT INTO [tblInvoice] ([InvoiceCode], [CreatedAt], [CustomerName], [TotalAmount]) "
                                + "VALUES (?, ?, ?, ?)")) {
                    insertInvoice.setString(1, invoiceCode);
                    insertInvoice.setTimestamp(2, Timestamp.valueOf(createdAt));
                    insertInvoice.setString(3, customer);
                    insertInvoice.setDouble(4, totalAmount);
                    insertInvoice.executeUpdate();
                }
                try (PreparedStatement insertLine = connection.prepareStatement(
                        "INSERT INTO [tblInvoiceLine] ([InvoiceCode], [LineNo], [BookID], [BookTitle], [ISBN], "
                                + "[Quantity], [UnitPrice], [LineTotal]) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                    int lineNumber = 1;
                    for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
                        InvoiceLine line = savedLines.get(lineNumber - 1);
                        insertLine.setString(1, invoiceCode);
                        insertLine.setInt(2, lineNumber++);
                        insertLine.setInt(3, entry.getKey());
                        insertLine.setString(4, line.title());
                        insertLine.setString(5, line.isbn());
                        insertLine.setInt(6, line.quantity());
                        insertLine.setDouble(7, line.unitPrice());
                        insertLine.setDouble(8, line.lineTotal());
                        insertLine.executeUpdate();
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                if (exception instanceof SQLException sqlException) throw sqlException;
                throw exception;
            }
        }
        return new InvoiceSummary(invoiceCode, createdAt, customer, totalAmount);
    }

    public static List<InvoiceSummary> getAllInvoices() throws SQLException {
        ensureSchema();
        List<InvoiceSummary> invoices = new ArrayList<>();
        String sql = "SELECT [InvoiceCode], [CreatedAt], [CustomerName], [TotalAmount] "
                + "FROM [tblInvoice] ORDER BY [CreatedAt] DESC, [InvoiceCode] DESC";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Timestamp timestamp = rows.getTimestamp("CreatedAt");
                invoices.add(new InvoiceSummary(rows.getString("InvoiceCode"),
                        timestamp == null ? null : timestamp.toLocalDateTime(),
                        rows.getString("CustomerName"), rows.getDouble("TotalAmount")));
            }
        }
        return invoices;
    }

    public static List<InvoiceLine> getInvoiceLines(String invoiceCode) throws SQLException {
        ensureSchema();
        List<InvoiceLine> lines = new ArrayList<>();
        String sql = "SELECT [BookTitle], [ISBN], [Quantity], [UnitPrice], [LineTotal] "
                + "FROM [tblInvoiceLine] WHERE [InvoiceCode] = ? ORDER BY [LineNo]";
        try (Connection connection = getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, invoiceCode);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    lines.add(new InvoiceLine(rows.getString("BookTitle"), rows.getString("ISBN"),
                            rows.getInt("Quantity"), rows.getDouble("UnitPrice"), rows.getDouble("LineTotal")));
                }
            }
        }
        return lines;
    }

    private static Connection getConnection() throws SQLException {
        Path databaseFile = Path.of(System.getProperty("user.dir"), "lib", "QLSach.accdb")
                .toAbsolutePath().normalize();
        if (!Files.isRegularFile(databaseFile)) {
            throw new SQLException("Không tìm thấy cơ sở dữ liệu: " + databaseFile);
        }
        return DriverManager.getConnection("jdbc:ucanaccess://" + databaseFile.toString().replace('\\', '/'));
    }

    private static boolean tableExists(Connection connection, String tableName) throws SQLException {
        try (ResultSet tables = connection.getMetaData().getTables(null, null, null, new String[]{"TABLE"})) {
            while (tables.next()) {
                if (tableName.equalsIgnoreCase(tables.getString("TABLE_NAME"))) return true;
            }
        }
        return false;
    }

    private static void createTableIfStillMissing(Connection connection, Statement statement,
                                                   String tableName, String sql) throws SQLException {
        try {
            statement.executeUpdate(sql);
        } catch (SQLException exception) {
            if (!tableExists(connection, tableName)) throw exception;
        }
    }
}
