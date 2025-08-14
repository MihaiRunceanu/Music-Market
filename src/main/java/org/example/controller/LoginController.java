package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.model.AccountType;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.PasswordUtils;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private TextField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button signupButton;

    @FXML
    private Label errorLabel;

    private Service service;

    public void setService(Service service) {
        this.service = service;
    }

    @FXML
    public void initialize() {
        loginButton.setOnAction(e -> handleLogin());
        signupButton.setOnAction(e -> handleSignup());
    }

    private void handleLogin() {
        String email = emailField.getText();
        String rawPassword = passwordField.getText();

        if (email.isEmpty() || rawPassword.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        User user = service.getUserByEmail(email);

        if (user == null) {
            showError("No user found with this email.");
            return;
        }

        String hashedInputPassword = PasswordUtils.hashPassword(rawPassword);

        if (!hashedInputPassword.equals(user.getPassword())) {
            showError("Incorrect password.");
            return;
        }

        if (user.getAccountType() == AccountType.PRODUCER) {
            openProducerWindow(user);
        } else if (user.getAccountType() == AccountType.ARTIST) {
            openArtistWindow(user);
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    @FXML
    private void openProducerWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/producer.fxml"));
            Parent root = loader.load();

            ProducerController controller = loader.getController();
            controller.setLoggedInUser(user);
            controller.setService(service);

            Stage stage = new Stage();
            stage.setTitle("Producer Dashboard");
            stage.setScene(new Scene(root));
            stage.show();



            //loginButton.getScene().getWindow().hide();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void openArtistWindow(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/artist.fxml"));
            Parent root = loader.load();

            ArtistController controller = loader.getController();
            controller.setLoggedInUser(user);
            controller.setService(service);

            Stage stage = new Stage();
            stage.setTitle("Artist Dashboard");
            stage.setScene(new Scene(root));
            stage.show();


            //loginButton.getScene().getWindow().hide();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/signup_window.fxml"));
            Parent root = loader.load();

            SignupController controller = loader.getController();
            controller.setService(service);

            Stage stage = new Stage();
            stage.setTitle("Create Account");
            stage.setScene(new Scene(root));
            stage.initOwner(signupButton.getScene().getWindow());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
