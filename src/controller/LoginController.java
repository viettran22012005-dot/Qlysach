package controller;

import dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import util.UserSession;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Validate trimmed fields before querying the database.
        if (email.isEmpty() || password.trim().isEmpty()) {
            messageLabel.setText("Vui lòng nhập email và mật khẩu.");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            messageLabel.setText("Email không đúng định dạng.");
            return;
        }
        if (password.trim().length() < 6) {
            messageLabel.setText("Mật khẩu phải có ít nhất 6 ký tự.");
            return;
        }

        try {
            User user = UserDAO.getUserByEmail(email);
            // Keep the error generic so login does not reveal whether an email exists.
            if (user == null || !password.equals(user.getMatKhau())) {
                messageLabel.setText("Email hoặc mật khẩu không đúng.");
            } else {
                UserSession.createInstance(user);
                if (!switchScene(event, "/controller/HomeScreen.fxml", "Quản lý sách", 1120, 680)) {
                    UserSession.clearInstance();
                }
            }
        } catch (SQLException exception) {
            messageLabel.setText("Không thể kết nối cơ sở dữ liệu.");
            exception.printStackTrace();
        }
    }

    @FXML
    private void openRegister(ActionEvent event) {
        switchScene(event, "/view/RegisterForm.fxml", "Đăng ký", 440, 560);
    }

    private boolean switchScene(ActionEvent event, String fxmlPath, String title, double width, double height) {
        try {
            var location = getClass().getResource(fxmlPath);
            if (location == null) {
                showErrorAlert("Không tìm thấy màn hình: " + fxmlPath);
                return false;
            }
            Parent root = FXMLLoader.load(location);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, width, height));
            stage.setTitle(title);
            stage.centerOnScreen();
            return true;
        } catch (IOException | RuntimeException exception) {
            showErrorAlert("Không thể mở màn hình: " + exception.getMessage());
            exception.printStackTrace();
            return false;
        }
    }

    private void showErrorAlert(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
