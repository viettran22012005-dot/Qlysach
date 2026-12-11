package main;

// Application là lớp nền để tạo ứng dụng JavaFX.
import javafx.application.Application;
// FXMLLoader đọc và tạo giao diện từ file .fxml.
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
// Parent là kiểu chứa gốc của cây giao diện.
import javafx.scene.Parent;
// Scene là vùng nội dung hiển thị trong cửa sổ.
import javafx.scene.Scene;
// Stage đại diện cho cửa sổ ứng dụng.
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

// Lớp chạy độc lập màn hình đăng ký.
public class RegisterMain extends Application {
    // JavaFX gọi start() để xây dựng cửa sổ.
    @Override
    public void start(Stage stage) throws Exception {
        // Tải giao diện đăng ký RegisterForm.fxml.
        URL location = getClass().getResource("/view/RegisterForm.fxml");
        // Show an alert instead of propagating a missing FXML resource.
        if (location == null) {
            new Alert(Alert.AlertType.ERROR, "Không tìm thấy màn hình đăng ký.").showAndWait();
            return;
        }
        try {
            Parent root = FXMLLoader.load(location);
            // Thiết lập tiêu đề cửa sổ.
            stage.setTitle("Đăng ký");
            // Gắn giao diện vào Scene của cửa sổ.
            stage.setScene(new Scene(root));
            // Khóa kích thước cửa sổ đăng ký.
            stage.setResizable(false);
            // Hiển thị cửa sổ.
            stage.show();
        } catch (IOException | RuntimeException exception) {
            new Alert(Alert.AlertType.ERROR, "Không thể mở màn hình đăng ký: "
                    + exception.getMessage()).showAndWait();
        }
    }

    // Điểm bắt đầu chương trình.
    public static void main(String[] args) {
        // Khởi chạy JavaFX.
        launch(args);
    }
}
