package controller;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.text.Normalizer;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/** Locates and caches book covers stored under the application's working directory. */
public final class CoverImages {
    public static final long MAX_FILE_BYTES = 5L * 1024 * 1024;

    private static final List<String> EXTENSIONS = List.of(".jpg", ".jpeg", ".png");
    private static final Color[] PALETTE_BACKGROUNDS = {
            Color.web("#dbeafe"), Color.web("#dcfce7"), Color.web("#fef3c7"),
            Color.web("#ede9fe"), Color.web("#ffe4e6"), Color.web("#cffafe")
    };
    private static final Color[] PALETTE_ACCENTS = {
            Color.web("#1d4ed8"), Color.web("#15803d"), Color.web("#b45309"),
            Color.web("#6d28d9"), Color.web("#be123c"), Color.web("#0e7490")
    };
    private static final Map<ImageKey, Image> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Path> PREFERRED_COVERS = new ConcurrentHashMap<>();

    private CoverImages() {
    }

    public static Image load(String isbn, double width, double height) {
        String safeIsbn = sanitizeIsbn(isbn);
        if (safeIsbn.isEmpty() || width <= 0 || height <= 0) return null;

        ImageKey key = new ImageKey(safeIsbn, (int) Math.round(width), (int) Math.round(height));
        Image cached = CACHE.get(key);
        if (cached != null) {
            if (!cached.isError()) return cached;
            CACHE.remove(key, cached);
        }

        Optional<Path> cover = findCoverFile(safeIsbn);
        if (cover.isEmpty()) return null;
        Image image = loadFromPath(cover.get(), width, height);
        if (image == null || image.isError()) return null;

        CACHE.put(key, image);
        image.errorProperty().addListener((observable, oldValue, hasError) -> {
            if (hasError) CACHE.remove(key, image);
        });
        return image;
    }

    public static Image loadFromPath(Path path, double width, double height) {
        if (path == null || width <= 0 || height <= 0 || !Files.isRegularFile(path)) return null;
        try {
            return new Image(path.toUri().toString(), width, height, true, true, true);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    public static Optional<Path> findCoverFile(String isbn) {
        String safeIsbn = sanitizeIsbn(isbn);
        if (safeIsbn.isEmpty()) return Optional.empty();

        Path preferred = PREFERRED_COVERS.get(safeIsbn);
        if (preferred != null && Files.isRegularFile(preferred)) return Optional.of(preferred);

        Path directory = coverDirectory();
        if (!Files.isDirectory(directory)) return Optional.empty();
        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> isSupportedCoverName(path.getFileName().toString(), safeIsbn))
                    .min(Comparator.comparingLong(CoverImages::modifiedTime).reversed()
                            .thenComparingInt(CoverImages::extensionOrder));
        } catch (IOException | SecurityException exception) {
            return Optional.empty();
        }
    }

    public static Path copySelectedCover(Path source, String isbn) throws IOException {
        validateImageFile(source);
        String safeIsbn = sanitizeIsbn(isbn);
        if (safeIsbn.isEmpty()) throw new IOException("ISBN không hợp lệ để đặt tên ảnh bìa.");

        String extension = extension(source.getFileName().toString());
        Path directory = coverDirectory();
        Files.createDirectories(directory);
        Path target = directory.resolve(safeIsbn + extension).normalize();
        if (!target.getParent().equals(directory.normalize())) {
            throw new IOException("Đường dẫn ảnh bìa không hợp lệ.");
        }

        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
        PREFERRED_COVERS.put(safeIsbn, target);
        return target;
    }

    public static Optional<Path> moveCover(String oldIsbn, String newIsbn) throws IOException {
        String oldSafe = sanitizeIsbn(oldIsbn);
        String newSafe = sanitizeIsbn(newIsbn);
        if (oldSafe.isEmpty() || newSafe.isEmpty() || oldSafe.equalsIgnoreCase(newSafe)) {
            return Optional.empty();
        }

        Optional<Path> source = findCoverFile(oldSafe);
        if (source.isEmpty()) return Optional.empty();
        Optional<Path> existingTarget = findCoverFile(newSafe);
        if (existingTarget.isPresent()) throw new FileAlreadyExistsException(existingTarget.get().toString());

        Path directory = coverDirectory().normalize();
        Path target = directory.resolve(newSafe + extension(source.get().getFileName().toString())).normalize();
        if (!target.getParent().equals(directory)) {
            throw new IOException("Đường dẫn ảnh bìa không hợp lệ.");
        }

        Path moved = Files.move(source.get(), target);
        PREFERRED_COVERS.remove(oldSafe);
        PREFERRED_COVERS.put(newSafe, moved);
        clearCache(oldSafe);
        clearCache(newSafe);
        return Optional.of(moved);
    }

    public static void removeCover(String isbn) throws IOException {
        String safeIsbn = sanitizeIsbn(isbn);
        if (safeIsbn.isEmpty()) return;
        Path directory = coverDirectory();
        if (Files.isDirectory(directory)) {
            try (Stream<Path> paths = Files.list(directory)) {
                for (Path path : paths.filter(Files::isRegularFile)
                        .filter(item -> isSupportedCoverName(item.getFileName().toString(), safeIsbn)).toList()) {
                    Files.deleteIfExists(path);
                }
            }
        }
        PREFERRED_COVERS.remove(safeIsbn);
        clearCache(safeIsbn);
    }

    public static void validateImageFile(Path source) throws IOException {
        if (source == null || !Files.isRegularFile(source)) {
            throw new IOException("Không tìm thấy file ảnh bìa đã chọn.");
        }
        if (!EXTENSIONS.contains(extension(source.getFileName().toString()))) {
            throw new IOException("Ảnh bìa chỉ hỗ trợ định dạng JPG, JPEG hoặc PNG.");
        }
        if (Files.size(source) > MAX_FILE_BYTES) {
            throw new IOException("Ảnh bìa không được lớn hơn 5 MB.");
        }
    }

    public static void clearCache(String isbn) {
        String safeIsbn = sanitizeIsbn(isbn);
        if (!safeIsbn.isEmpty()) CACHE.keySet().removeIf(key -> key.isbn().equals(safeIsbn));
    }

    public static String sanitizeIsbn(String isbn) {
        if (isbn == null) return "";
        return isbn.replaceAll("[^A-Za-z0-9-]", "");
    }

    public static int genrePaletteIndex(String genre) {
        String normalized = genre == null ? "" : Normalizer.normalize(genre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .trim()
                .toLowerCase(Locale.ROOT);
        return Math.floorMod(normalized.hashCode(), 6);
    }

    public static Color genrePaletteBackground(int index) {
        return PALETTE_BACKGROUNDS[Math.floorMod(index, PALETTE_BACKGROUNDS.length)];
    }

    public static Color genrePaletteAccent(int index) {
        return PALETTE_ACCENTS[Math.floorMod(index, PALETTE_ACCENTS.length)];
    }

    public static Path coverDirectory() {
        return Path.of(System.getProperty("user.dir"), "images", "covers")
                .toAbsolutePath().normalize();
    }

    private static boolean isSupportedCoverName(String filename, String safeIsbn) {
        String lowerName = filename.toLowerCase(java.util.Locale.ROOT);
        return EXTENSIONS.stream().anyMatch(extension ->
                lowerName.equals((safeIsbn + extension).toLowerCase(java.util.Locale.ROOT)));
    }

    private static String extension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot).toLowerCase(java.util.Locale.ROOT);
    }

    private static long modifiedTime(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException exception) {
            return 0;
        }
    }

    private static int extensionOrder(Path path) {
        int index = EXTENSIONS.indexOf(extension(path.getFileName().toString()));
        return index < 0 ? EXTENSIONS.size() : index;
    }

    private record ImageKey(String isbn, int width, int height) {
    }
}
