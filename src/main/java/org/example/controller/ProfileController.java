package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.service.Service;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ProfileController {

    @FXML private ImageView profileImageView;
    @FXML private TextField usernameField;
    @FXML private TextArea descriptionArea;
    @FXML private Label memberSinceLabel;

    private User user;
    private Service service;

    public void setUser(User user) {
        this.user = user;
        populateFields();
    }

    public void setService(Service service) {
        this.service = service;
    }

    private void populateFields() {
        if (user.getProfilePicture() != null) {
            profileImageView.setImage(new Image(new ByteArrayInputStream(user.getProfilePicture())));
        } else {
            profileImageView.setImage(new Image(getClass().getResource("/images/default_photo.jpg").toExternalForm()));
        }

        usernameField.setText(user.getUsername());
        descriptionArea.setText(user.getDescription());


        LocalDate date = user.getCreatedAt()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        String formatted = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        memberSinceLabel.setText("Member since: " + formatted);
    }


    @FXML
    private void handleChangePicture() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Picture");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.webp")
        );
        File file = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());

        if (file != null) {
            try {
                byte[] imageBytes = Files.readAllBytes(file.toPath());
                user.setProfilePicture(imageBytes);
                profileImageView.setImage(new Image(new ByteArrayInputStream(imageBytes)));
            } catch (IOException e) {
                showError("Failed to load image.");
            }
        }
    }

    @FXML
    private void handleSave() {
        user.setUsername(usernameField.getText());
        user.setDescription(descriptionArea.getText());
        try {
            System.out.println("Account type: " + user.getAccountType());
            System.out.println("Type of accountType: " + (user.getAccountType() != null ? user.getAccountType().getClass() : "null"));

            service.updateUser(user);
            showInfo("Profile updated.");
            closeWindow();
        } catch (Exception e) {
            showError("Could not save changes.");
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) profileImageView.getScene().getWindow()).close();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}
