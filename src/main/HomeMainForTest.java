package main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HomeMainForTest extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(HomeMainForTest.class.getResource("/controller/HomeScreen.fxml"));
        stage.setTitle("Quản lý sách");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
