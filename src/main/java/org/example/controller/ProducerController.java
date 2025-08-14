package org.example.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.example.model.Track;
import org.example.model.TrackStatus;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.Observer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.List;

public class ProducerController implements Observer {

    @FXML
    private ImageView profileImageView;

    @FXML
    private Label welcomeLabel;

    @FXML
    private ListView<Track> songsListView;

    @FXML
    private Button profileButton;

    @FXML
    private Button manageRequestsButton;

    @FXML
    private Button newTrackButton;

    @FXML
    private Button deleteTrackButton;

    @FXML
    private Button updateTrackButton;

    private MediaPlayer mediaPlayer;

    private User loggedInUser;

    private Service service;

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
        updateUI();
    }


    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
    }


    @FXML
    public void initialize() {
        profileButton.setOnAction(event -> openProfileWindow());
        manageRequestsButton.setOnAction(event -> openManageRequestsWindow());
        newTrackButton.setOnAction(event -> createNewTrack());
        deleteTrackButton.setOnAction(event -> deleteSelectedTrack());
        updateTrackButton.setOnAction(event -> updateSelectedTrack());

        songsListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Track track, boolean empty) {
                super.updateItem(track, empty);

                if (empty || track == null || track.getTrackDetail() == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label trackInfo = new Label(
                            track.getTrackDetail().getTitle() + " | " +
                                    track.getTrackDetail().getLength() + " | " +
                                    track.getTrackDetail().getPrice() + "€"
                    );

                    Button playButton = new Button("Play");
                    playButton.setOnAction(event -> playTrack(track));

                    Button pauseButton = new Button("Pause");
                    pauseButton.setOnAction(event -> pauseTrack());

                    HBox hBox = new HBox(10, trackInfo, playButton, pauseButton);
                    hBox.setAlignment(Pos.CENTER_LEFT);

                    setGraphic(hBox);
                }
            }
        });

        Platform.runLater(this::updateUI);

    }

    private void updateUI() {
        if (loggedInUser != null) {
            welcomeLabel.setText("Welcome " + loggedInUser.getUsername() + "! (Producer)");

            if (loggedInUser.getProfilePicture() != null) {
                Image profileImage = new Image(new ByteArrayInputStream(loggedInUser.getProfilePicture()));
                profileImageView.setImage(profileImage);


            } else {
                Image defaultImage = new Image(getClass().getResource("/images/default_photo.jpg").toExternalForm());
                profileImageView.setImage(defaultImage);
                System.out.println("Profile picture set successfully");
                System.out.println("Image width: " + profileImageView.getImage().getWidth());
                System.out.println("Image height: " + profileImageView.getImage().getHeight());
            }


            loadSongs();
        }
    }

    private void playTrack(Track track) {
        if (track != null && track.getTrackDetail() != null && track.getTrackDetail().getFile() != null) {
            try {
                if (mediaPlayer != null) {
                    MediaPlayer.Status status = mediaPlayer.getStatus();
                    if (status == MediaPlayer.Status.PAUSED || status == MediaPlayer.Status.READY) {

                        mediaPlayer.play();
                        System.out.println("Resuming track...");
                        return;
                    } else {

                        mediaPlayer.stop();
                    }
                }


                java.io.File tempFile = java.io.File.createTempFile("track_", ".mp3");
                tempFile.deleteOnExit();
                java.nio.file.Files.write(tempFile.toPath(), track.getTrackDetail().getFile());

                Media media = new Media(tempFile.toURI().toString());
                mediaPlayer = new MediaPlayer(media);
                mediaPlayer.play();

                System.out.println("Playing: " + track.getTrackDetail().getTitle());

            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error playing track.");
            }
        }
    }



    void loadSongs() {
        songsListView.getItems().clear();
        if (service != null && loggedInUser != null) {
            List<Track> tracks = service.getTracksByProducer(loggedInUser);

            List<Track> availableTracks = tracks.stream()
                    .filter(t -> t.getStatus() == TrackStatus.AVAILABLE)
                    .toList();

            songsListView.getItems().addAll(availableTracks);
        }
    }



    @FXML
    private void openProfileWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/profile_window.fxml"));
            Parent root = loader.load();
            ProfileController controller = loader.getController();
            controller.setUser(loggedInUser);
            controller.setService(service);

            Stage stage = new Stage();
            stage.setTitle("Profile");
            stage.setScene(new Scene(root));
            stage.initOwner(profileButton.getScene().getWindow());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void openManageRequestsWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/manage_requests.fxml"));
            Parent root = loader.load();

            ManageRequestsController controller = loader.getController();
            controller.setService(service);
            controller.setLoggedInProducer(loggedInUser);

            Stage stage = new Stage();
            stage.setTitle("Manage Collaboration Requests");
            stage.setScene(new Scene(root));
            stage.initOwner(profileButton.getScene().getWindow());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open requests window.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }


    private void createNewTrack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/new_track.fxml"));
            Parent root = loader.load();

            NewTrackController controller = loader.getController();
            controller.setProducer(loggedInUser);
            controller.setService(service);
            controller.setProducerController(this);

            Stage stage = new Stage();
            stage.setTitle("Add New Track");
            stage.setScene(new Scene(root));
            stage.initOwner(profileButton.getScene().getWindow());
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void pauseTrack() {
        if (mediaPlayer != null) {
            MediaPlayer.Status status = mediaPlayer.getStatus();
            if (status == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
                System.out.println("Paused track.");
            }
        }
    }




    private void deleteSelectedTrack() {
        Track selectedTrack = songsListView.getSelectionModel().getSelectedItem();

        if (selectedTrack != null) {

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Delete Track");
            confirmAlert.setHeaderText("Are you sure you want to delete this track?");
            confirmAlert.setContentText(selectedTrack.getTrackDetail().getTitle());

            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {

                    if (service != null) {
                        service.deleteTrack(selectedTrack);
                    }

                    songsListView.getItems().remove(selectedTrack);

                    System.out.println("Track deleted: " + selectedTrack.getTrackDetail().getTitle());


                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setTitle("Success");
                    successAlert.setHeaderText(null);
                    successAlert.setContentText("Track deleted successfully!");
                    successAlert.showAndWait();

                    loadSongs();
                }
            });
        } else {
            Alert warningAlert = new Alert(Alert.AlertType.WARNING);
            warningAlert.setTitle("No Selection");
            warningAlert.setHeaderText("No track selected!");
            warningAlert.setContentText("Please select a track to delete.");
            warningAlert.showAndWait();
        }
    }



    private void updateSelectedTrack() {
        Track selectedTrack = songsListView.getSelectionModel().getSelectedItem();
        if (selectedTrack != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/update_track.fxml"));
                Parent root = loader.load();

                UpdateTrackController controller = loader.getController();
                controller.setSelectedTrack(selectedTrack);
                controller.setService(service);
                controller.setProducerController(this);

                Stage stage = new Stage();
                stage.setTitle("Update Track");
                stage.setScene(new Scene(root));
                stage.initOwner(updateTrackButton.getScene().getWindow());
                stage.showAndWait();

            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText("No track selected!");
            alert.setContentText("Please select a track to update.");
            alert.showAndWait();
        }
    }

    @Override
    public void update(String eventType, Object data) {
        if (data instanceof Track track && loggedInUser != null) {
            if (track.getProducer().getId().equals(loggedInUser.getId())) {
                if (eventType.equals("trackUpdated") || eventType.equals("trackDeleted")) {
                    Platform.runLater(this::loadSongs);
                }
            }
        }

        if (data instanceof Track track && loggedInUser != null) {
            if (track.getProducer().getId().equals(loggedInUser.getId())) {
                if (eventType.equals("trackAdded") || eventType.equals("trackUpdated") || eventType.equals("trackDeleted")) {
                    Platform.runLater(this::loadSongs);
                }
            }
        } else if (eventType.equals("userUpdated") && data instanceof User updatedUser) {
            if (updatedUser.getId().equals(loggedInUser.getId())) {
                this.loggedInUser = updatedUser;
                Platform.runLater(this::updateUI);
            }
        }
    }



}
