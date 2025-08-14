package org.example;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.service.Service;
import org.example.utils.PasswordUtils;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import static org.example.utils.PasswordUtils.hashPassword;

public class Main extends Application {
    private static SessionFactory sessionFactory;
    private static Service service;

    public static void main(String[] args) {

        sessionFactory = new Configuration()
                .configure()
                .buildSessionFactory();

        service = new Service(sessionFactory);

        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/welcome.fxml"));
        Scene scene = new Scene(loader.load());


        org.example.controller.LoginController controller = loader.getController();
        controller.setService(service);


        stage.setTitle("Track Finder - Login");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws Exception {

        sessionFactory.close();
        super.stop();
    }
}