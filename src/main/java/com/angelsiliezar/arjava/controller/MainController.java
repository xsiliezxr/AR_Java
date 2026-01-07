package com.angelsiliezar.arjava.controller;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import com.angelsiliezar.arjava.util.*;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    private BorderPane createView, configuration, calibration;

    @FXML
    private BorderPane root;
    @FXML
    private GridPane gridApps;
    @FXML
    private ImageView imgKinal;
    @FXML
    private TextField txtCamera, txtSize, txtPathCalibration;

    private BorderPane action = null;

    @FXML
    private Button btn1, btn2, btn3, btn4, btn5, btn6, btn10;
    private ArrayList<Button> buttons = new ArrayList<>();

    @FXML
    private void performAction(ActionEvent event) {

        switch (((Button) event.getSource()).getText()) {
            case "Crear":
                playAnimation(createView);
                break;
            case "Calibrar":
                playAnimation(calibration);
                break;
            case "Configurar":
                playAnimation(configuration);
                break;
        }
    }
    
    public void openAllCam(){
        for (Button button : buttons) {
            button.fire();
        }
    }

    public void leave() {
        System.exit(0);
    }

    private void playAnimation(Node node) {
        if (action != null && node != gridApps) {

            TranslateTransition slideOut = new TranslateTransition(javafx.util.Duration.millis(500), action);
            slideOut.setFromX(20);
            slideOut.setToX(root.getWidth());

            slideOut.setOnFinished(e -> {

                node.setTranslateX(root.getWidth());
                root.setCenter(node);

                TranslateTransition slideIn = new TranslateTransition(javafx.util.Duration.millis(500), node);
                slideIn.setFromX(root.getWidth());
                slideIn.setToX(20);
                slideIn.play();

                if (node instanceof BorderPane) {
                    action = (BorderPane) node;
                } else {
                    action = null;
                }
            });

            slideOut.play();
        } else {

            node.setTranslateX(root.getWidth());
            root.setCenter(node);

            TranslateTransition slideIn = new TranslateTransition(javafx.util.Duration.millis(500), node);
            slideIn.setFromX(root.getWidth());
            slideIn.setToX(20);
            slideIn.play();

            if (node instanceof BorderPane) {
                action = (BorderPane) node;
            } else {
                action = null;
            }
        }
    }

    public void close(String border) {
        TranslateTransition slideOut = null;

        switch (border) {
            case "create":
                slideOut = new TranslateTransition(javafx.util.Duration.millis(300), createView);
                break;
            case "calibration":
                slideOut = new TranslateTransition(javafx.util.Duration.millis(300), calibration);
                break;
            case "configuration":
                slideOut = new TranslateTransition(javafx.util.Duration.millis(300), configuration);
                break;
        }

        slideOut.setFromX(20);
        slideOut.setToX(root.getWidth());

        slideOut.setOnFinished((t) -> {
            playAnimation(gridApps);
        });

        slideOut.play();

    }

    @FXML
    private void showDetect(ActionEvent event) {
        /*Button btn = (Button) event.getSource();
        String textSrc = btn.getId();
        Alert alert = new Alert(Alert.AlertType.ERROR);

        if (Setting.getCamera() == null) {
            alert.setHeaderText("¡ERROR! No hay ninguna cámara configurada.");
            alert.setContentText("Configurela y luego regrese.");
            alert.show();
            return;
        }

        if (Setting.getSizeMarker() == 0.0f) {
            alert.setHeaderText("¡ERROR! No hay un tamaño de marcador configurado.");
            alert.setContentText("Configurelo y luego regrese.");
            alert.show();
            return;
        }

        if (Setting.getDictionary() == null) {
            alert.setHeaderText("¡ERROR! No hay ningún diccionario configurado.");
            alert.setContentText("Configurelo y luego regrese.");
            alert.show();
            return;
        }

        Setting.setCameraMatrix(LoadDataCam.loadCameraMatrix(Setting.getCalibrationTxt()));
        Setting.setDistCoeff(LoadDataCam.loadDistCoeffs(Setting.getCalibrationTxt()));
        switch (textSrc) {
            case "btn1":
                if ((Tool.getInstance().getStages().get(DetectCandidate.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectCandidate.class)).close();
                }

                DetectCandidate candidate = new DetectCandidate();
                ThreadCamera thread1 = new ThreadCamera(candidate);
                candidate.setThread(thread1);
                thread1.start();
                break;
            case "btn2":
                if ((Tool.getInstance().getStages().get(DetectImage.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectImage.class)).close();
                }

                DetectImage image = new DetectImage();
                ThreadCamera thread2 = new ThreadCamera(image);
                image.setThread(thread2);
                thread2.start();
                break;
            case "btn3":
                if ((Tool.getInstance().getStages().get(DetectGif.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectGif.class)).close();
                }

                DetectGif gif = new DetectGif();
                ThreadCamera thread3 = new ThreadCamera(gif);
                gif.setThread(thread3);
                thread3.start();
                break;
            case "btn4":
                if ((Tool.getInstance().getStages().get(DetectAxe.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectAxe.class)).close();
                }

                DetectAxe axe = new DetectAxe();
                ThreadCamera thread4 = new ThreadCamera(axe);
                axe.setThread(thread4);
                thread4.start();
                break;
            case "btn5":
                // Valida si ya hay un objecto dentro del map para cerrarlo y abrir uno nuevo
                if ((Tool.getInstance().getStages().get(DetectCube.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectCube.class)).close();
                }

                DetectCube cube = new DetectCube();
                ThreadCamera thread5 = new ThreadCamera(cube);
                cube.setThread(thread5);
                thread5.start();
                break;
            case "btn6":
                if ((Tool.getInstance().getStages().get(DetectModel.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectModel.class)).close();
                }
                DetectModel model = new DetectModel();
                ThreadCamera thread6 = new ThreadCamera(model);
                model.setThread(thread6);
                thread6.start();
                break;
            case "btn10":
                if ((Tool.getInstance().getStages().get(DetectARMarker.class)) != null) {
                    (Tool.getInstance().getStages().get(DetectARMarker.class)).close();
                }

                DetectARMarker modelUnity = new DetectARMarker();
                ThreadCamera thread11 = new ThreadCamera(modelUnity);
                modelUnity.setThread(thread11);
                thread11.start();
                break;
        }*/
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // instanciar las vistas
        try {
            createView = (BorderPane) ManagerScene.loadFXML(PathUtil.CREATEMAKER_VIEW);
            calibration = (BorderPane) ManagerScene.loadFXML(PathUtil.CALIBRATECAMERA_VIEW);
            configuration = (BorderPane) ManagerScene.loadFXML(PathUtil.CONFIGURATION_VIEW);

            BorderPane.setMargin(createView, new Insets(50, 0, 0, 0));
            BorderPane.setMargin(calibration, new Insets(50, 0, 0, 0));
            BorderPane.setMargin(configuration, new Insets(50, 0, 0, 0));

            ScaleTransition scale = new ScaleTransition(javafx.util.Duration.seconds(2), imgKinal);
            scale.setFromX(1.0);
            scale.setFromY(1.0);
            scale.setToX(1.2);
            scale.setToY(1.2);
            scale.setCycleCount(ScaleTransition.INDEFINITE);
            scale.setAutoReverse(true);
            scale.play();
            
            buttons.add(btn1);
            buttons.add(btn2);
            buttons.add(btn3);
            buttons.add(btn4);
            buttons.add(btn5);
            buttons.add(btn6);

        } catch (Exception ex) {
           ex.printStackTrace();
        }
    }

    public void openGitHub() throws IOException {
        Desktop.getDesktop().browse(URI.create("https://github.com/xsiliezxr"));
    }

}
