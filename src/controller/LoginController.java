package controller;

import dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

        if (email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Vui lòng nhập email và mật khẩu.");
            return;
        }

        try {
            User user = UserDAO.getUserByEmail(email);
            if (user == null) {
                messageLabel.setText("Email không tồn tại.");
            } else if (!password.equals(user.getMatKhau())) {
                messageLabel.setText("Mật khẩu không chính xác.");
            } else {
                UserSession.createInstance(user);
                messageLabel.setStyle("-fx-text-fill: #187a2f;");
                messageLabel.setText("Đăng nhập thành công.");
            }
        } catch (SQLException exception) {
            messageLabel.setText("Không thể kết nối cơ sở dữ liệu.");
            exception.printStackTrace();
        }
    }

    @FXML
    private void openRegister(ActionEvent event) {
        switchScene(event, "/view/RegisterForm.fxml");
    }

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
