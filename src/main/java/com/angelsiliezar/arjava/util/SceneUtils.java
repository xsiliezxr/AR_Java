package com.angelsiliezar.arjava.util;

import javafx.fxml.FXMLLoader;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.Parent;

import java.io.InputStream;

public class SceneUtils {

    public static Parent loadFXML(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader();

            InputStream file = SceneUtils.class.getResourceAsStream(fxml);
            loader.setBuilderFactory(new JavaFXBuilderFactory());
            loader.setLocation(SceneUtils.class.getResource(fxml));

            return loader.load(file);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showErrorAlert("ERROR AL CARGAR UNA VISTA", "ha ocurrido: " + e.getMessage());
            return null;
        }
    }
}
