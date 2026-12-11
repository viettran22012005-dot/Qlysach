package controller;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

/** Stores a user's favourite book IDs outside the project and database. */
public final class UserPreferences {
    private final Path file;

    public UserPreferences(String email) {
        Path directory = Path.of(System.getProperty("user.home"), ".qlysach")
                .toAbsolutePath().normalize();
        String fileName = email == null || email.isBlank() ? "guest" : accountFileKey(email);
        file = directory.resolve(fileName + ".properties").normalize();
        if (!directory.equals(file.getParent())) {
            throw new IllegalArgumentException("Đường dẫn lưu yêu thích không hợp lệ.");
        }
    }

    public synchronized Set<Integer> loadFavoriteBookIds() throws IOException {
        Set<Integer> favorites = new HashSet<>();
        if (!Files.isRegularFile(file)) return favorites;

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        for (String key : properties.stringPropertyNames()) {
            if (!key.startsWith("book.")) continue;
            try {
                int id = Integer.parseInt(key.substring("book.".length()));
                if (id > 0 && Boolean.parseBoolean(properties.getProperty(key))) favorites.add(id);
            } catch (NumberFormatException ignored) {
                // Ignore malformed preference entries and keep valid favourites.
            }
        }
        return favorites;
    }

    public synchronized void saveFavoriteBookIds(Set<Integer> favorites) throws IOException {
        Path directory = file.getParent();
        Files.createDirectories(directory);
        Properties properties = new Properties();
        if (favorites != null) {
            for (Integer id : favorites) {
                if (id != null && id > 0) properties.setProperty("book." + id, "true");
            }
        }

        Path temporaryFile = Files.createTempFile(directory, "favorites-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                properties.store(writer, "QlySach favourites");
            }
            try {
                Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    public Path getStorageFile() {
        return file;
    }

    private static String accountFileKey(String email) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        String safePrefix = normalized.replaceAll("[^a-z0-9_-]", "_");
        if (safePrefix.length() > 80) safePrefix = safePrefix.substring(0, 80);
        return safePrefix + "-" + sha256(normalized).substring(0, 12);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte item : digest) hex.append(String.format(Locale.ROOT, "%02x", item));
            return hex.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
