package com.angelsiliezar.arjava.util;

import javafx.scene.control.Alert;

import static javafx.scene.control.Alert.AlertType.ERROR;

/*
* Utilidades para mostrar alertas personalizadas
*/
public class AlertUtils {

    /*
    * Muestra una alerta de error con el encabezado y contenido especificados
    * */
    public static void showErrorAlert(String header, String content) {
        FXUtils.runOnFxIfNeeded(() -> {
            final Alert alert = new Alert(ERROR);
            alert.setTitle("ERROR");
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }


    /*
    * Muestra una alerta de informacion con el encabezado y contenido especificados
    * */
    public static void showInfoAlert(String header, String content) {
        FXUtils.runOnFxIfNeeded(() -> {
            final Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("INFORMATION");
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

}
