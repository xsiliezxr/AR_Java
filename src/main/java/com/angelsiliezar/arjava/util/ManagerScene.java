package com.angelsiliezar.arjava.util;

import javafx.fxml.FXMLLoader;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.Parent;

import java.io.InputStream;

public class ManagerScene {

    public static Parent loadFXML(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader();

            InputStream file = ManagerScene.class.getResourceAsStream(fxml);
            loader.setBuilderFactory(new JavaFXBuilderFactory());
            loader.setLocation(ManagerScene.class.getResource(fxml));

            return loader.load(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


}
