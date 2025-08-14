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
import org.example.model.Track;
import org.example.model.TrackStatus;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.Observer;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProducerProfileController implements Observer {

    @FXML
    private ImageView profileImageView;
    @FXML
    private Label nameLabel;
    @FXML
    private Label memberSinceLabel;
    @FXML
    private ListView<Track> tracksListView;
    @FXML
    private Button buyButton;
    @FXML
    private Button collabButton;
    @FXML
    private TextArea descriptionArea;


    private User producer;
    private Service service;
    private User loggedInArtist;


    private MediaPlayer mediaPlayer;

    public void setLoggedInArtist(User artist) {
        this.loggedInArtist = artist;
    }


    public void setProducer(User producer) {
        this.producer = producer;
    }

    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
    }

    @FXML
    public void initialize() {
        buyButton.setOnAction(event -> handleBuy());
        collabButton.setOnAction(event -> handleCollab());

        tracksListView.setCellFactory(param -> new ListCell<>() {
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
        if (producer != null) {
            nameLabel.setText("Name: " + producer.getUsername());

            Instant createdAt = producer.getCreatedAt();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy").withZone(ZoneId.systemDefault());
            memberSinceLabel.setText("Been a member since: " + formatter.format(createdAt));

            if (producer.getDescription() != null) {
                descriptionArea.setText(producer.getDescription());
            } else {
                descriptionArea.setText("No description.");
            }

            if (producer.getProfilePicture() != null) {
                profileImageView.setImage(new Image(new ByteArrayInputStream(producer.getProfilePicture())));
            } else {
                profileImageView.setImage(new Image(getClass().getResource("/images/default_photo.jpg").toExternalForm()));
            }

            if (service != null) {
                List<Track> tracks = service.getTracksByProducer(producer);
                List<Track> availableTracks = tracks.stream()
                        .filter(t -> t.getStatus() == TrackStatus.AVAILABLE)
                        .toList();
                tracksListView.getItems().setAll(availableTracks);
            }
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

                File tempFile = File.createTempFile("track_", ".mp3");
                tempFile.deleteOnExit();
                Files.write(tempFile.toPath(), track.getTrackDetail().getFile());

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

    private void pauseTrack() {
        if (mediaPlayer != null) {
            MediaPlayer.Status status = mediaPlayer.getStatus();
            if (status == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
                System.out.println("Paused track.");
            }
        }
    }

    private void handleBuy() {
        Track selectedTrack = tracksListView.getSelectionModel().getSelectedItem();
        if (selectedTrack != null) {


            if (service.hasPendingCollab(selectedTrack, loggedInArtist)) {
                showAlert(Alert.AlertType.WARNING, "Not Allowed",
                        "You have already requested a collaboration on this track. You cannot buy it until your request is resolved.");
                return;
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Buy Track");
            confirmAlert.setHeaderText(null);
            confirmAlert.setContentText("Are you sure you want to buy: " + selectedTrack.getTrackDetail().getTitle() + "?");

            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        service.buyTrack(selectedTrack, loggedInArtist);
                        tracksListView.getItems().remove(selectedTrack);

                        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                        successAlert.setTitle("Success");
                        successAlert.setHeaderText(null);
                        successAlert.setContentText("Track bought successfully!");
                        successAlert.showAndWait();

                        updateUI();
                    } catch (Exception e) {
                        e.printStackTrace();
                        showAlert(Alert.AlertType.ERROR, "Error", "Could not complete the purchase.");
                    }
                }
            });
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a track to buy.");
        }
    }



    private void handleCollab() {
        Track selectedTrack = tracksListView.getSelectionModel().getSelectedItem();
        if (selectedTrack != null) {
            try {
                service.requestCollab(selectedTrack, loggedInArtist);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Collab Request Sent");
                alert.setHeaderText(null);
                alert.setContentText("Your collaboration request has been sent.");
                alert.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Could not send collab request.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a track to request collab.");
        }
    }


    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @Override
    public void update(String eventType, Object data) {
        if (data instanceof Track track && producer != null) {
            if (track.getProducer().getId().equals(producer.getId())) {
                if (eventType.equals("trackAdded") ||
                        eventType.equals("trackUpdated") ||
                        eventType.equals("trackDeleted")) {
                    Platform.runLater(this::updateUI);
                }
            }
        } else if (eventType.equals("userUpdated") && data instanceof User updatedUser) {
            if (producer != null && updatedUser.getId().equals(producer.getId())) {
                this.producer = updatedUser;
                Platform.runLater(this::updateUI);
            }
        }
    }


}
