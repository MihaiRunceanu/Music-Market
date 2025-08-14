package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.model.Track;
import org.example.model.TrackDetail;
import org.example.model.TrackStatus;
import org.example.model.User;
import org.example.service.Service;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.IOException;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;

public class NewTrackController {

    @FXML
    private TextField titleField;
    @FXML
    private TextField lengthField;
    @FXML
    private TextField bpmField;
    @FXML
    private TextField keyField;
    @FXML
    private TextField priceField;
    @FXML
    private Button submitButton;
    @FXML
    private Button uploadButton;
    @FXML
    private Label fileNameLabel;
    @FXML
    private Label errorLabel;


    private byte[] uploadedFileData;


    private User producer;
    private Service service;
    private ProducerController producerController;

    public void setProducer(User producer) {
        this.producer = producer;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public void setProducerController(ProducerController controller) {
        this.producerController = controller;
    }

    @FXML
    public void initialize() {
        submitButton.setOnAction(event -> handleSubmit());
        uploadButton.setOnAction(event -> handleUploadFile());
    }

    private void handleSubmit() {

        if (titleField.getText().isEmpty() ||
                lengthField.getText().isEmpty() ||
                bpmField.getText().isEmpty() ||
                keyField.getText().isEmpty() ||
                priceField.getText().isEmpty() ||
                uploadedFileData == null) {

            errorLabel.setText("Please complete all fields and upload an audio file!");
            return;
        }

        try {
            Double bpm = Double.valueOf(bpmField.getText());
            Double price = Double.valueOf(priceField.getText());

            String title = titleField.getText();
            String length = lengthField.getText();
            String key = keyField.getText();
            TrackStatus status = TrackStatus.AVAILABLE;

            Track track = new Track();
            track.setProducer(producer);
            track.setStatus(status);

            TrackDetail trackDetail = new TrackDetail();
            trackDetail.setTitle(title);
            trackDetail.setLength(length);
            trackDetail.setBpm(bpm);
            trackDetail.setKey(key);
            trackDetail.setPrice(price);
            trackDetail.setFile(uploadedFileData);

            service.addTrackWithDetails(track, trackDetail);

            if (producerController != null) {
                producerController.loadSongs();
            }

            errorLabel.setText("");
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException e) {
            errorLabel.setText("BPM and Price must be valid numbers!");
        }
    }



    private void handleUploadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Audio File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.ogg", "*.flac")
        );

        Stage stage = (Stage) uploadButton.getScene().getWindow();
        java.io.File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                uploadedFileData = java.nio.file.Files.readAllBytes(selectedFile.toPath());
                fileNameLabel.setText(selectedFile.getName());

                String duration = getAudioDuration(selectedFile);
                lengthField.setText(duration);
                lengthField.setEditable(false);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private String getAudioDuration(java.io.File audioFile) {
        try {
            if (audioFile.getName().toLowerCase().endsWith(".wav")) {

                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioFile);
                AudioFormat format = audioInputStream.getFormat();
                long frames = audioInputStream.getFrameLength();
                double durationInSeconds = (frames + 0.0) / format.getFrameRate();
                int minutes = (int) (durationInSeconds / 60);
                int seconds = (int) (durationInSeconds % 60);
                return String.format("%d:%02d", minutes, seconds);
            } else {

                AudioFile audio = AudioFileIO.read(audioFile);
                AudioHeader header = audio.getAudioHeader();
                int durationInSeconds = header.getTrackLength();
                int minutes = durationInSeconds / 60;
                int seconds = durationInSeconds % 60;
                return String.format("%d:%02d", minutes, seconds);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "0:00";
        }
    }


}
