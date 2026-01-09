package com.angelsiliezar.arjava.controller;

import com.angelsiliezar.arjava.util.CustomAlert;
import com.angelsiliezar.arjava.util.LoadConfigCamera;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.opencv.core.Mat;
import org.opencv.objdetect.Dictionary;
import org.opencv.objdetect.Objdetect;
import org.opencv.videoio.VideoCapture;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class ConfigurationController implements Initializable {

    private VideoCapture camera;
    @FXML
    private MenuButton mbtnDictionary;
    @FXML
    private TextField txtCamera, txtSize, txtPathCalibration;
    private float sizeMarker;
    private Dictionary dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250);

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    private boolean validateSize() {
        try {
            // Validar que no sea negativo o cero
            float size = Float.parseFloat(txtSize.getText());
            if (size <= 0) throw new Exception("Tamaño inválido");
            sizeMarker = size;
            return true;
        } catch (Exception e) {
            CustomAlert.showErrorAlert("ERROR en tamaño", "Ha ocurrido: " + e.getMessage());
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
            CustomAlert.showErrorAlert("ERROR con la cámara", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    private boolean validateCalibrationFile(File calibration) {
        try {

            Mat cameraMatrix = new Mat();
            Mat distCoeffs = new Mat();
            LoadConfigCamera.loadFromJson(calibration, cameraMatrix, distCoeffs);

            return true;
        } catch (Exception e) {
            CustomAlert.showErrorAlert("Error al cargar la calibración", "Ha ocurrido: " + e.getMessage());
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
        FileChooser selecter = new FileChooser();
        selecter.setTitle("Seleccionar archivo de calibración");
        // Filtro para solo mostrar archivos .json
        selecter.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos JSON (*.json)", "*.json")
        );
        // Obtener la ventana actual
        Stage stage = (Stage) txtCamera.getScene().getWindow();
        File selectedFile = selecter.showOpenDialog(stage);

        // Validar si se seleccionó un archivo y es válido
        if (selectedFile == null || !validateCalibrationFile(selectedFile)) return;
        txtPathCalibration.setText(selectedFile.getAbsolutePath());
    }

    public void setup() {
        // Si ocurrio un error salir del método
        if (!validateCamera() || !validateSize()) return;

        /*MarkerDetectorUser detector = new MarkerDetectorUser(camera, dictionary, path);
        ThreadCamera thread1 = new ThreadCamera(detector);
        detector.setThread(thread1);
        thread1.start();*/

        CustomAlert.showInfoAlert("Éxito", "¡Se ha configurado con éxito!");
    }
}
