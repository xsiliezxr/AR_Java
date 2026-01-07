package com.angelsiliezar.arjava.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import org.opencv.objdetect.Dictionary;
import org.opencv.objdetect.Objdetect;
import org.opencv.videoio.VideoCapture;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class ConfigurationController implements Initializable {

    private VideoCapture camera;
    @FXML
    private TextField txtCamera, txtSize, txtPathCalibration;
    private float sizeMarker;
    private Dictionary dictionary;
    private String path;

    public void setup() {
        /*setSizeMarker();
        setPathCalibration();
        setupCamera();

        if (dictionary == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("¡ERROR!");
            alert.setHeaderText("Debe seleccionar un diccionario.");
            alert.show();
            return;
        }

        if (path != null && dictionary != null && camera != null && sizeMarker != 0) {
            MarkerDetectorUser detector = new MarkerDetectorUser(camera, dictionary, path);
            ThreadCamera thread1 = new ThreadCamera(detector);
            detector.setThread(thread1);
            thread1.start();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Éxito");
            alert.setHeaderText("¡Se ha configurado con éxito!");
            alert.show();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("ERROR");
            alert.setHeaderText("Ha ocurrido un error. Revise sus datos.");
            alert.show();
        }*/
    }

    private void setSizeMarker() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        try {
            float size = Float.parseFloat(txtSize.getText());
            if (size > 0) {
                sizeMarker = size;
            } else {
                alert.setHeaderText("¡ ERROR EN TAMAÑO! debe ser mayor a 0.");
                alert.show();
            }
        } catch (Exception e) {
            alert.setHeaderText("¡ ERROR EN TAMAÑO! Ese no un número válido.");
            alert.setContentText("Solo numeros enteros, intenta de nuevo.");
            alert.show();
        }
    }

    @FXML
    private void selectDictionary(ActionEvent event) {
        MenuItem menuItem = (MenuItem) event.getSource();
        String text = menuItem.getText();

        switch (text) {
            case "7X7  0-249":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_7X7_250);
                break;
            case "6X6  0-249":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250);
                break;
            case "5X5  0-249":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_5X5_250);
                break;
            case "4X4  0-249":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_250);
                break;
        }
    }

    private void setPathCalibration() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        File file = new File(txtPathCalibration.getText());
        if (file.exists()) {
            path = file.getAbsolutePath();
        } else {
            alert.setHeaderText("¡ ERROR EN RUTA DE CALIBRACIÓN!");
            alert.setContentText("No se ha encontrado ese archivo...");
            alert.show();
        }
    }

    private void setupCamera() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        try {
            int indexCamera = Integer.parseInt(txtCamera.getText());
            camera = new VideoCapture(indexCamera);

            if (!camera.isOpened() || indexCamera != 0) {
                alert.setHeaderText("¡ ERROR EN CÁMARA! No existe ninguna cámara con ese número o ya está ocupada");
                alert.setContentText("Intente de nuevo con otro número.");
                alert.show();
                txtCamera.setText("");
                camera.release();
                camera = null;
            }

        } catch (Exception e) {
            alert.setHeaderText("¡ ERROR EN CÁMARA! Ese no un número válido.");
            alert.setContentText("Solo numeros enteros, intenta de nuevo.");
            alert.show();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void close() {
        //ChangeScene.getInstance().getMainController().close("configuration");
    }
}
