package com.angelsiliezar.arjava.controller;

import com.angelsiliezar.arjava.util.AlertUtils;
import com.angelsiliezar.arjava.util.FileUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.objdetect.Dictionary;
import org.opencv.objdetect.Objdetect;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

/**
 *
 * @author angel
 */
public class CreateMarkerController implements Initializable {

    private Dictionary dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250);
    private int id = 0, markerSize = 200;
    private String dict = "6X6";

    @FXML
    private ImageView imgMarker;
    @FXML
    private Spinner spId, spSize;

    private Mat markerImage = new Mat();

    private void createMarker() {

        try {
            // para cada id
            Objdetect.generateImageMarker(dictionary, id, markerSize, markerImage, 1);
            // colocar la imagen del marcador
            imgMarker.setImage(ImageUtils.matToJavaFXImage(markerImage));
            // Guardar la imagen

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Ha ocurrido un error.");
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    public void save() {
        File saveFile = FileUtils.saveFile(null, "Guardar marcador como",
                "marcador_" + id + "_"+dict+".png", FileUtils.PNG_FILTER);
        // Si el usuario cancela la operación de guardado
        if (saveFile == null) return;

        // Asegurarse de que termine en .png
        String path = saveFile.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".png")) path += ".png";
        Imgcodecs.imwrite(path, markerImage);
        AlertUtils.showInfoAlert("Guardado con éxito","marcador guardado en :\n"+path);
    }

    @FXML
    private void selectDictionary(ActionEvent event) {
        MenuItem menuItem = (MenuItem) event.getSource();
        String text = menuItem.getText();

        switch (text) {
            case "7X7":
                dictionary = (Objdetect.getPredefinedDictionary(Objdetect.DICT_7X7_250));
                dict = "7x7";
                break;
            case "6X6":
                dictionary = (Objdetect.getPredefinedDictionary(Objdetect.DICT_6X6_250));
                dict = "6x6";
                break;
            case "5X5":
                dictionary = (Objdetect.getPredefinedDictionary(Objdetect.DICT_5X5_250));
                dict = "5x5";
                break;
            case "4X4":
                dictionary = (Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_250));
                dict = "4x4";
                break;
        }

        createMarker();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        SpinnerValueFactory<Integer> f1
                = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 249, 0);
        spId.setValueFactory(f1);

        SpinnerValueFactory<Integer> f2
                = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 800, 200);
        spSize.setValueFactory(f2);

        spId.valueProperty().addListener((obs, oldVal, newVal) -> {
            id = (int) newVal;
            createMarker();
        });
        spSize.valueProperty().addListener((obs, oldVal, newVal) -> {
            markerSize = (int) newVal;
            createMarker();
        });

        createMarker();
    }
}
