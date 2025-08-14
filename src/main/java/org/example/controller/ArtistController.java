package org.example.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.Observer;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class ArtistController implements Observer {

    @FXML
    private ImageView profileImageView;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button profileButton;

    @FXML
    private TextField searchProducerField;

    @FXML
    private Button searchButton;

    private User loggedInUser;

    private Service service;

    @FXML
    public void initialize() {
        searchButton.setOnAction(event -> searchProducer());
    }

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
        updateUI();
    }

    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
        updateUI();
    }

    private void searchProducer() {
        String username = searchProducerField.getText().trim();

        if (username.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please enter a username to search.");
            return;
        }

        User foundProducer = service.findProducerByUsername(username);
        if (foundProducer != null) {
            openProducerProfile(foundProducer);
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "No producer found with username: " + username);
        }
    }

    private void openProducerProfile(User producer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/buy.fxml"));
            Parent root = loader.load();

            ProducerProfileController controller = loader.getController();
            controller.setLoggedInArtist(loggedInUser);
            controller.setProducer(producer);
            controller.setService(service);

            Stage stage = new Stage();
            stage.setTitle("Producer Profile");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void updateUI() {
        if (loggedInUser != null) {
            welcomeLabel.setText("Welcome " + loggedInUser.getUsername() + "! (Artist)");

            if (loggedInUser.getProfilePicture() != null) {
                Image profileImage = new Image(new ByteArrayInputStream(loggedInUser.getProfilePicture()));
                profileImageView.setImage(profileImage);
            } else {
                Image defaultImage = new Image(getClass().getResource("/images/default_photo.jpg").toExternalForm());
                profileImageView.setImage(defaultImage);
            }
        }
    }

    @FXML
    private void openProfileWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/profile_window.fxml"));
            Parent root = loader.load();

            ProfileController controller = loader.getController();
            controller.setUser(loggedInUser); // presupunem că ai un `loggedInUser`
            controller.setService(service);   // presupunem că ai un `service`

            Stage stage = new Stage();
            stage.setTitle("Profile");
            stage.setScene(new Scene(root));
            stage.initOwner(profileButton.getScene().getWindow());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(String eventType, Object data) {
        if (eventType.equals("userUpdated") && data instanceof User updatedUser) {
            if (updatedUser.getId().equals(loggedInUser.getId())) {
                this.loggedInUser = updatedUser;
                Platform.runLater(this::updateUI);
            }
        }
    }




}
