package com.angelsiliezar.arjava.util;

import com.angelsiliezar.arjava.model.CalibrationData;
import com.google.gson.Gson;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

/**
 * Clase para cargar la configuración de la cámara desde un archivo JSON.
 */
public class ConfigUtils {

    /**
     * Cargar los parametros de la camara desde un archivo JSON.
     *
     * @param jsonFile  Archivo JSON con los datos de calibración.
     * @param camMatrix Matriz de la cámara a llenar.
     * @param distC     Coeficientes de distorsión a llenar.
     * @throws FileNotFoundException Si el archivo no se encuentra.
     */
    public static Size loadFromJson(File jsonFile, Mat camMatrix, Mat distC) throws FileNotFoundException {
        Gson gson = new Gson();
        // Leer el archivo JSON y mapearlo al POJO CalibrationData
        CalibrationData data = gson.fromJson(new FileReader(jsonFile), CalibrationData.class);


        if (data == null)
            throw new IllegalArgumentException("Archivo JSON inválido o vacío.");

        if (data.getCameraMatrix() == null)
            throw new IllegalArgumentException("Matriz de cámara no encontrada en el archivo JSON.");

        double[][] cm = data.getCameraMatrix();
        if (cm.length != 3 || cm[0].length != 3 || cm[1].length != 3 || cm[2].length != 3)
            throw new IllegalArgumentException("La cámara debe contener una matriz 3x3.");

        // Rellenar la Mat pasada (no reasignarla)
        camMatrix.create(3, 3, CvType.CV_64F);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                camMatrix.put(r, c, cm[r][c]);
            }
        }

        if (data.getDistCoeffs() == null)
            throw new IllegalArgumentException("Coeficientes de distorsión no encontrados en el archivo JSON.");

        double[] dc = data.getDistCoeffs();
        if (dc.length <= 0)
            throw new IllegalArgumentException("Los coeficientes de distorsión están vacíos o tienen formato inválido.");

        distC.create(1, dc.length, CvType.CV_64F);
        distC.put(0, 0, dc);
        return new Size(data.getImageSize()[0], data.getImageSize()[1]);
    }

}
