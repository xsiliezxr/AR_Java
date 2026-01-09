package com.angelsiliezar.arjava.util;

import com.angelsiliezar.arjava.model.CalibrationData;
import com.google.gson.Gson;
import org.opencv.core.CvType;
import org.opencv.core.Mat;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

/**
 *
 * @author Angel Siliezar
 * Clase para cargar la configuración de la cámara desde un archivo.
 */
public class LoadConfigCamera {

    /**
     * Cargar los parametros de la camara desde un archivo JSON.
     *
     * @param jsonFile  Archivo JSON con los datos de calibración.
     * @param camMatrix Matriz de la cámara a llenar.
     * @param distC     Coeficientes de distorsión a llenar.
     * @throws FileNotFoundException Si el archivo no se encuentra.
     */
    public static void loadFromJson(File jsonFile, Mat camMatrix, Mat distC) throws FileNotFoundException {
        Gson gson = new Gson();
        // Leer el archivo JSON y mapearlo al POJO CalibrationData
        CalibrationData data = gson.fromJson(new FileReader(jsonFile), CalibrationData.class);

        if (data.getCameraMatrix() == null)
            throw new IllegalArgumentException("Matriz de cámara no encontrada en el archivo JSON.");

        double[][] cm = data.getCameraMatrix();
        Mat cameraMatrix = new Mat(3, 3, CvType.CV_64F);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                cameraMatrix.put(r, c, cm[r][c]);
            }
        }
        camMatrix = cameraMatrix;

        if (data.getDistCoeffs() == null)
            throw new IllegalArgumentException("Coeficientes de distorsión no encontrados en el archivo JSON.");

        double[] dc = data.getDistCoeffs();
        Mat dist = new Mat(1, dc.length, CvType.CV_64F);
        dist.put(0, 0, dc);
        distC = dist;
    }

}
