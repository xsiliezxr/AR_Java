package com.angelsiliezar.arjava.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.util.ResourceBundle;

/**
 *
 * @author angel
 */
public class CameraController implements Initializable {

    @FXML
    private GridPane gridPCamera;
    @FXML
    private ImageView imgCamera;

    public ImageView getImgCamera() {
        return imgCamera;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Hacer que la camara tenga el mismo tamaño la camara con su contenedor
        imgCamera.fitHeightProperty().bind(gridPCamera.heightProperty());
        imgCamera.fitWidthProperty().bind(gridPCamera.widthProperty());
    }

}
