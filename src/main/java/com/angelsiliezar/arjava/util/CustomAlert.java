package com.angelsiliezar.arjava.util;

import javafx.scene.control.Alert;

import static javafx.scene.control.Alert.AlertType.ERROR;

public class CustomAlert {

    public static void showErrorAlert(String header, String content) {
        final Alert alert = new javafx.scene.control.Alert(ERROR);
        alert.setTitle("ERROR");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void showInfoAlert(String header, String content) {
        final Alert alert = new javafx.scene.control.Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("INFORMATION");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

}
