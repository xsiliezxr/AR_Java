package com.angelsiliezar.arjava.util;


import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * Clase utilitaria para operaciones de archivo.
 */
public class FileUtils {

    private FileUtils() {
    }

    public static FileChooser.ExtensionFilter JSON_FILTER =
            new FileChooser.ExtensionFilter("Archivos JSON", "*.json");

    public static FileChooser.ExtensionFilter IMG_FILTER =
            new FileChooser.ExtensionFilter("Archivos de Imagen", "*.png", "*.jpg", "*.jpeg", "*.bmp");

    public static FileChooser.ExtensionFilter PNG_FILTER =
            new FileChooser.ExtensionFilter("Archivos PNG", "*.png");

    public static FileChooser.ExtensionFilter GIF_FILTER =
            new FileChooser.ExtensionFilter("Archivos GIF", "*.gif");

    public static File findFile(Stage stage, String title, FileChooser.ExtensionFilter filter) {

        FileChooser finder = new FileChooser();
        finder.setTitle(title);
        finder.getExtensionFilters().add(filter);
        return finder.showOpenDialog(stage);
    }

    public static File saveFile(Stage stage, String title, String defaultFileName, FileChooser.ExtensionFilter filter) {
        FileChooser saver = new FileChooser();
        saver.setTitle(title);
        saver.setInitialFileName(defaultFileName);
        saver.getExtensionFilters().add(filter);
        return saver.showSaveDialog(stage);
    }

    /*
     * Buscar ruta de un directorio
     * */
    public static File findDirectory(String title, Stage stage) {
        DirectoryChooser selecter = new DirectoryChooser();
        selecter.setTitle(title);
        return selecter.showDialog(stage);
    }
}
