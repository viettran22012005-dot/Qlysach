package controller;

// Import DAO để kiểm tra email và ghi tài khoản mới.
import dao.UserDAO;
// Import event và annotation FXML.
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
// Import các thành phần giao diện.
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
// Import model User để tạo tài khoản mới.
import model.User;

import java.io.IOException;
// Import SQLException để bắt lỗi Access.
import java.sql.SQLException;

// Controller điều khiển giao diện đăng ký.
public class RegisterController {
    // Gắn fx:id cho từng trường nhập trong RegisterForm.fxml.
    @FXML private TextField emailField;
    @FXML private TextField fullNameField;
    @FXML private CheckBox maleCheckBox;
    @FXML private CheckBox femaleCheckBox;
    @FXML private DatePicker birthdayPicker;
    @FXML private TextField courseField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    // initialize() tự được JavaFX gọi sau khi controller và FXML đã được tải.
    @FXML
    private void initialize() {
        // Khi chọn Nam thì bỏ chọn Nữ.
        maleCheckBox.selectedProperty().addListener((observable, oldValue, selected) -> {
            if (selected) {
                femaleCheckBox.setSelected(false);
            }
        });
        // Khi chọn Nữ thì bỏ chọn Nam.
        femaleCheckBox.selectedProperty().addListener((observable, oldValue, selected) -> {
            if (selected) {
                maleCheckBox.setSelected(false);
            }
        });
    }

    // Phương thức được gọi khi nhấn nút Đăng ký.
    @FXML
    private void handleRegister() {
        // Lấy và chuẩn hóa dữ liệu từ các ô nhập.
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String course = courseField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Kiểm tra bắt buộc nhập đủ thông tin.
        if (email.isEmpty() || fullName.isEmpty() || course.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()
                || birthdayPicker.getValue() == null) {
            messageLabel.setText("Vui lòng nhập đầy đủ thông tin.");
            return;
        }
        // Kiểm tra email có đúng dạng text@domain hay không.
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            messageLabel.setText("Email không đúng định dạng.");
            return;
        }
        // Kiểm tra hai mật khẩu phải trùng nhau.
        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Mật khẩu nhập lại không khớp.");
            return;
        }
        // Hai checkbox cùng đúng hoặc cùng sai nghĩa là chưa chọn đúng một giới tính.
        if (maleCheckBox.isSelected() == femaleCheckBox.isSelected()) {
            messageLabel.setText("Vui lòng chọn Nam hoặc Nữ.");
            return;
        }

        // true nếu chọn Nam, false nếu chọn Nữ.
        boolean gender = maleCheckBox.isSelected();
        // Tạo đối tượng User chứa dữ liệu đăng ký.
        User user = new User(
                email,
                fullName,
                gender,
                birthdayPicker.getValue(),
                course,
                password
        );

        try {
            // Kiểm tra email đã tồn tại trong bảng tblUser chưa.
            if (UserDAO.existsByEmail(email)) {
                messageLabel.setText("Email đã được đăng ký.");
                return;
            }
            // Gọi DAO để thêm người dùng mới.
            if (UserDAO.addUser(user)) {
                // Đổi màu chữ thành xanh nếu ghi thành công.
                messageLabel.setStyle("-fx-text-fill: #187a2f;");
                messageLabel.setText("Đăng ký thành công.");
            // Chạy nếu insert không làm thay đổi dòng nào.
            } else {
                messageLabel.setText("Không thể đăng ký tài khoản.");
            }
        // Bắt lỗi SQL trong lúc đọc hoặc ghi dữ liệu.
        } catch (SQLException exception) {
            messageLabel.setText("Không thể ghi dữ liệu.");
            exception.printStackTrace();
        }
    }

    // Phương thức chuyển từ đăng ký sang đăng nhập.
    @FXML
    private void openLogin(ActionEvent event) {
        switchScene(event, "/view/LoginForm.fxml");
    }

    // Tải FXML mới và thay Scene trong cửa sổ hiện tại.
    private void switchScene(ActionEvent event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException exception) {
            messageLabel.setText("Không thể mở màn hình.");
            exception.printStackTrace();
        }
    }
}
