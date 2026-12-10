package main;

// Application là lớp nền để tạo ứng dụng JavaFX.
import javafx.application.Application;
// FXMLLoader đọc và tạo giao diện từ file .fxml.
import javafx.fxml.FXMLLoader;
// Parent là kiểu chứa gốc của cây giao diện.
import javafx.scene.Parent;
// Scene là vùng nội dung hiển thị trong cửa sổ.
import javafx.scene.Scene;
// Stage đại diện cho cửa sổ ứng dụng.
import javafx.stage.Stage;

// Lớp chạy độc lập màn hình đăng ký.
public class RegisterMain extends Application {
    // JavaFX gọi start() để xây dựng cửa sổ.
    @Override
    public void start(Stage stage) throws Exception {
        // Tải giao diện đăng ký RegisterForm.fxml.
        Parent root = FXMLLoader.load(getClass().getResource("/view/RegisterForm.fxml"));
        // Thiết lập tiêu đề cửa sổ.
        stage.setTitle("Đăng ký");
        // Gắn giao diện vào Scene của cửa sổ.
        stage.setScene(new Scene(root));
        // Khóa kích thước cửa sổ đăng ký.
        stage.setResizable(false);
        // Hiển thị cửa sổ.
        stage.show();
    }

    // Điểm bắt đầu chương trình.
    public static void main(String[] args) {
        // Khởi chạy JavaFX.
        launch(args);
    }
}
