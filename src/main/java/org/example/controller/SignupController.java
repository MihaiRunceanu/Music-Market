package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.model.AccountType;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.PasswordUtils;

import java.time.Instant;

public class SignupController {

    @FXML private TextField emailField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private RadioButton artistRadio;
    @FXML private RadioButton producerRadio;

    private ToggleGroup accountTypeGroup;
    private Service service;

    public void setService(Service service) {
        this.service = service;
    }

    @FXML
    public void initialize() {
        accountTypeGroup = new ToggleGroup();
        artistRadio.setToggleGroup(accountTypeGroup);
        producerRadio.setToggleGroup(accountTypeGroup);
        artistRadio.setSelected(true);
    }

    @FXML
    private void handleSignup() {
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (email.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        AccountType type = null;
        if (artistRadio.isSelected()) {
            type = AccountType.ARTIST;
        } else if (producerRadio.isSelected()) {
            type = AccountType.PRODUCER;
        }

        if (type == null) {
            showError("Please select an account type.");
            return;
        }

        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(PasswordUtils.hashPassword(password));
        user.setAccountType(type);
        user.setCreatedAt(Instant.now());

        try {
            service.createUser(user);
            showInfo("Account created successfully!");
            closeWindow();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Signup failed. Email might already exist.");
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.close();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
