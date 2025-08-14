package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.model.Track;
import org.example.model.TrackDetail;
import org.example.service.Service;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFormat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class UpdateTrackController {

    @FXML
    private TextField titleField;
    @FXML
    private TextField bpmField;
    @FXML
    private TextField keyField;
    @FXML
    private TextField priceField;
    @FXML
    private Button uploadButton;
    @FXML
    private Label fileNameLabel;
    @FXML
    private Button saveButton;
    @FXML
    private Label errorLabel;

    private Track selectedTrack;
    private Service service;
    private ProducerController producerController;

    private byte[] uploadedFileData = null;

    public void setSelectedTrack(Track track) {
        this.selectedTrack = track;
        loadTrackData();
    }

    public void setService(Service service) {
        this.service = service;
    }

    public void setProducerController(ProducerController controller) {
        this.producerController = controller;
    }

    private void loadTrackData() {
        TrackDetail detail = selectedTrack.getTrackDetail();
        titleField.setText(detail.getTitle());
        bpmField.setText(detail.getBpm() != null ? detail.getBpm().toString() : "");
        keyField.setText(detail.getKey());
        priceField.setText(detail.getPrice() != null ? detail.getPrice().toString() : "");
        fileNameLabel.setText("Current file loaded");
    }

    @FXML
    public void initialize() {
        uploadButton.setOnAction(event -> uploadNewAudio());
        saveButton.setOnAction(event -> saveChanges());
    }

    private void uploadNewAudio() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select New Audio File");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.ogg", "*.flac")
        );

        File selectedFile = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());
        if (selectedFile != null) {
            try {
                uploadedFileData = Files.readAllBytes(selectedFile.toPath());
                fileNameLabel.setText(selectedFile.getName());

                // Setăm noua lungime
                String newLength = getAudioDuration(selectedFile);
                selectedTrack.getTrackDetail().setLength(newLength);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String getAudioDuration(File file) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file);
            AudioFormat format = audioInputStream.getFormat();
            long frames = audioInputStream.getFrameLength();
            double durationInSeconds = (frames + 0.0) / format.getFrameRate();
            int minutes = (int) (durationInSeconds / 60);
            int seconds = (int) (durationInSeconds % 60);
            return String.format("%d:%02d", minutes, seconds);
        } catch (Exception e) {
            e.printStackTrace();
            return "0:00";
        }
    }

    private void saveChanges() {
        if (titleField.getText().isEmpty() || bpmField.getText().isEmpty()
                || keyField.getText().isEmpty() || priceField.getText().isEmpty()) {
            errorLabel.setText("Please complete all fields!");
            return;
        }

        try {
            selectedTrack.getTrackDetail().setTitle(titleField.getText());
            selectedTrack.getTrackDetail().setBpm(Double.valueOf(bpmField.getText()));
            selectedTrack.getTrackDetail().setKey(keyField.getText());
            selectedTrack.getTrackDetail().setPrice(Double.valueOf(priceField.getText()));

            if (uploadedFileData != null) {
                selectedTrack.getTrackDetail().setFile(uploadedFileData);
            }

            service.updateTrack(selectedTrack);

            if (producerController != null) {
                producerController.loadSongs();
            }

            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            errorLabel.setText("BPM and Price must be valid numbers!");
        }
    }
}
