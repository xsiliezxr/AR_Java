package com.angelsiliezar.arjava.controller;

import com.angelsiliezar.arjava.model.AppConfig;
import com.angelsiliezar.arjava.util.AlertUtils;
import com.angelsiliezar.arjava.util.ConfigUtils;
import com.angelsiliezar.arjava.util.FileUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.objdetect.Dictionary;
import org.opencv.objdetect.Objdetect;
import org.opencv.videoio.VideoCapture;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class ConfigurationController implements Initializable {

    private VideoCapture camera;
    @FXML
    private MenuButton mbtnDictionary;
    @FXML
    private TextField txtCamera, txtSize, txtPathCalibration;
    private float markerSize;
    private Dictionary dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250);
    private Mat cameraMatrix;
    private Mat distCoeffs;
    private Size frameSize;
    // Callback de configuración
    private Consumer<AppConfig> onConfigured;

    // Escuchar cuando la configuración esté lista
    public void setOnConfigReady(Consumer<AppConfig> listener) {
        this.onConfigured = listener;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    private boolean validateSize() {
        try {
            // Validar que no sea negativo o cero
            float size = Float.parseFloat(txtSize.getText());
            if (size <= 0) throw new Exception("Tamaño inválido");
            markerSize = size;
            return true;
        } catch (Exception e) {
            AlertUtils.showErrorAlert("ERROR en tamaño", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    private boolean validateCamera() {
        try {
            int indexCamera = Integer.parseInt(txtCamera.getText());
            camera = new VideoCapture(indexCamera);
            // Verificar si la cámara se abrió correctamente
            if (!camera.isOpened() || indexCamera != 0) {
                txtCamera.setText("");
                camera.release();
                camera = null;
                throw new Exception("No se pudo abrir la cámara con índice: " + indexCamera);
            }
            return true;

        } catch (Exception e) {
            AlertUtils.showErrorAlert("ERROR con la cámara", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    private boolean validateCalibrationFile(File calibration) {
        try {
            cameraMatrix = new Mat();
            distCoeffs = new Mat();
            frameSize = ConfigUtils.loadFromJson(calibration, cameraMatrix, distCoeffs);

            return true;
        } catch (Exception e) {
            AlertUtils.showErrorAlert("Error al cargar la calibración", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    @FXML
    private void selectDictionary(ActionEvent event) {
        MenuItem menuItem = (MenuItem) event.getSource();
        String text = menuItem.getText();
        // Colocar el diccionario y actualizar el texto del menu button
        switch (text) {
            case "7X7":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_7X7_250);
                mbtnDictionary.setText("7X7");
                break;
            case "6X6":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250);
                mbtnDictionary.setText("6X6");
                break;
            case "5X5":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_5X5_250);
                mbtnDictionary.setText("5X5");
                break;
            case "4X4":
                dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_250);
                mbtnDictionary.setText("4X4");
                break;
        }
    }

    /*
     * Buscar ruta del archivo de calibración
     * */
    public void searchFile() {
        // Obtener la ventana actual
        Stage stage = (Stage) txtCamera.getScene().getWindow();
        File selectedFile = FileUtils.findFile(stage, "Buscar archivo de calibración", FileUtils.JSON_FILTER);

        // Validar si se seleccionó un archivo y es válido
        if (selectedFile == null || !validateCalibrationFile(selectedFile)) return;
        txtPathCalibration.setText(selectedFile.getAbsolutePath());
    }

    public void setup() {
        // Si ocurrio un error salir del método
        if (!validateCamera() || !validateSize()) return;

        if (distCoeffs == null || cameraMatrix == null) {
            AlertUtils.showErrorAlert("Error de calibración", "Debe seleccionar un archivo de calibración válido.");
            return;
        }
        // Crear la configuración de la aplicación
        AppConfig config = new AppConfig(camera, markerSize, dictionary, cameraMatrix, distCoeffs,frameSize);
        // Llamar el callback si existe
        if (onConfigured != null) onConfigured.accept(config);
    }
}
