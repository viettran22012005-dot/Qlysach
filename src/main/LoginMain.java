package main;

// Import lớp Application: lớp nền của mọi ứng dụng JavaFX.
import javafx.application.Application;
// Import FXMLLoader: dùng để đọc file giao diện LoginForm.fxml.
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
// Import Parent: kiểu gốc của giao diện được tải từ FXML.
import javafx.scene.Parent;
// Import Scene: nơi chứa giao diện JavaFX.
import javafx.scene.Scene;
// Import Stage: cửa sổ chính của ứng dụng.
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

// Lớp khởi động đăng nhập, kế thừa Application để JavaFX quản lý vòng đời cửa sổ.
public class LoginMain extends Application {
    // Ghi đè start(): JavaFX gọi phương thức này sau khi ứng dụng khởi tạo.
    @Override
    public void start(Stage stage) throws Exception {
        // Tìm và tải file LoginForm.fxml trong thư mục src/view.
        URL location = getClass().getResource("/view/LoginForm.fxml");
        // Show an alert instead of propagating a missing FXML resource.
        if (location == null) {
            new Alert(Alert.AlertType.ERROR, "Không tìm thấy màn hình đăng nhập.").showAndWait();
            return;
        }
        try {
            Parent root = FXMLLoader.load(location);
            // Đặt tiêu đề hiển thị trên thanh tiêu đề của cửa sổ.
            stage.setTitle("Đăng nhập");
            // Gán giao diện vừa tải vào Scene rồi đặt Scene cho cửa sổ.
            stage.setScene(new Scene(root));
            // Không cho người dùng thay đổi kích thước cửa sổ.
            stage.setResizable(false);
            // Hiển thị cửa sổ đăng nhập.
            stage.show();
        } catch (IOException | RuntimeException exception) {
            new Alert(Alert.AlertType.ERROR, "Không thể mở màn hình đăng nhập: "
                    + exception.getMessage()).showAndWait();
        }
    }

    // Điểm bắt đầu của chương trình Java.
    public static void main(String[] args) {
        // Khởi chạy JavaFX và tự gọi phương thức start(Stage).
        launch(args);
    }
}
