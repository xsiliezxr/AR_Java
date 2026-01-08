package com.angelsiliezar.arjava.controller;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import com.angelsiliezar.arjava.util.*;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    // Vistas
    private BorderPane createView, configuration, calibration;
    // Elementos FXML
    @FXML
    private ImageView imgLogo;
    @FXML
    private StackPane stpContent;
    @FXML
    private Button btnIdetify, btnImage, btnGif, btnAxe3D, btnCube, btnModel3D, btnAR;

    // Gestionar el contenedor actual
    private BorderPane currentContainer;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupViews();

        // Animación del logo
        ScaleTransition scaleLogo = new ScaleTransition(Duration.seconds(2), imgLogo);
        scaleLogo.setFromX(1.0);
        scaleLogo.setFromY(1.0);
        scaleLogo.setToX(1.2);
        scaleLogo.setToY(1.2);
        scaleLogo.setCycleCount(ScaleTransition.INDEFINITE);
        scaleLogo.setAutoReverse(true);
        scaleLogo.play();

    }


    @FXML
    private void showDetect(ActionEvent event) {

    }

    private void setupViews() {
        // Cargar
        createView = (BorderPane) ManagerScene.loadFXML(PathUtil.CREATEMAKER_VIEW);
        calibration = (BorderPane) ManagerScene.loadFXML(PathUtil.CALIBRATECAMERA_VIEW);
        configuration = (BorderPane) ManagerScene.loadFXML(PathUtil.CONFIGURATION_VIEW);

        // Agregar margenes
        BorderPane.setMargin(createView, new Insets(50, 0, 0, 0));
        BorderPane.setMargin(calibration, new Insets(50, 0, 0, 0));
        BorderPane.setMargin(configuration, new Insets(50, 0, 0, 0));
    }

    public void openGitHub() throws IOException {
        Desktop.getDesktop().browse(URI.create("https://github.com/xsiliezxr"));
    }

    /*
     * Método para navegar entre los contenedores de la aplicación
     * */
    public void navigateContainer(ActionEvent event) {

        BorderPane containerToNavigate = null;

        switch (((Button) event.getSource()).getId()) {
            case "create":
                containerToNavigate = createView;
                break;
            case "configuration":
                containerToNavigate = configuration;
                break;
            case "calibration":
                containerToNavigate = calibration;
                break;
            default:
                return;
        }


        // Sí es el mismo ocultarlo
        if (currentContainer != null && currentContainer == containerToNavigate) {
            hideContainer(currentContainer, null);
            currentContainer = null;
            return;
        }

        // Si hay un contenedor visible ocultaro antes de mostrar el nuevo
        if (currentContainer != null) {
            final BorderPane target = containerToNavigate;
            hideContainer(currentContainer, () -> showContainer(target));
        } else {
            showContainer(containerToNavigate);
        }

    }

    private void showContainer(BorderPane container) {
        // Animación hasta el centro del stack
        double width = stpContent.getWidth() / 2;
        TranslateTransition showTransition = new TranslateTransition(Duration.millis(400), container);
        showTransition.setByX(-width);

        // Mover hacía el final del stack
        stpContent.getChildren().add(container);
        container.setTranslateX(width);

        // Reproducir animación y actualizar contenedor actual
        showTransition.play();
        currentContainer = container;
    }


    private void hideContainer(BorderPane container, Runnable onFinished) {
        // Animación de salida hacía la derecha
        double width = stpContent.getWidth();
        TranslateTransition hideTransition = new TranslateTransition(Duration.millis(300), container);
        hideTransition.setByX(width);

        // Al finalizar la animación, remover el contenedor del stack
        hideTransition.setOnFinished(e -> {
            stpContent.getChildren().remove(container);
            if (onFinished != null) onFinished.run();
        });
        hideTransition.play();
    }

    // Por si no se desea ejecutar ninguna acción al finalizar la animación
    private void hideContainer(BorderPane container) {
        hideContainer(container, null);
    }

    public void openAllCam() {
        btnAR.fire();
        btnModel3D.fire();
        btnCube.fire();
        btnAxe3D.fire();
        btnGif.fire();
        btnImage.fire();
        btnIdetify.fire();
    }


}
