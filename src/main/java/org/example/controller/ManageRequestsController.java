package org.example.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.model.Collab;
import org.example.model.CollabStatus;
import org.example.model.User;
import org.example.service.Service;
import org.example.utils.Observer;

import java.util.List;

public class ManageRequestsController implements Observer {

    @FXML
    private ListView<Collab> requestsListView;
    @FXML
    private Button acceptButton;
    @FXML
    private Button denyButton;

    private Service service;
    private User loggedInProducer;

    public void setService(Service service) {
        this.service = service;
        service.addObserver(this);
    }

    public void setLoggedInProducer(User producer) {
        this.loggedInProducer = producer;
        loadPendingRequests();
    }

    private void loadPendingRequests() {
        List<Collab> pendingRequests = service.getAllPendingCollabsForProducer(loggedInProducer);
        requestsListView.getItems().setAll(pendingRequests);

        requestsListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Collab collab, boolean empty) {
                super.updateItem(collab, empty);
                if (empty || collab == null || collab.getTrack() == null || collab.getUser() == null) {
                    setText(null);
                } else {
                    setText("Artist: " + collab.getUser().getUsername() +
                            " | Track: " + collab.getTrack().getTrackDetail().getTitle());
                }
            }
        });
    }

    @FXML
    private void handleAccept() {
        Collab selected = requestsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            service.updateCollabStatus(selected, CollabStatus.ACCEPTED);
            loadPendingRequests();
        }
    }

    @FXML
    private void handleDeny() {
        Collab selected = requestsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            service.updateCollabStatus(selected, CollabStatus.DENIED);
            loadPendingRequests();
        }
    }

    @Override
    public void update(String eventType, Object data) {
        if (eventType.equals("collabRequested") && data instanceof Collab collab) {
            if (collab.getTrack().getProducer().getId().equals(loggedInProducer.getId())) {
                Platform.runLater(this::loadPendingRequests);
            }
        }
    }

}
