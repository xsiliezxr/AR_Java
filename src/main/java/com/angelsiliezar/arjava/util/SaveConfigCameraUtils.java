package com.angelsiliezar.arjava.util;

import com.angelsiliezar.arjava.model.CalibrationData;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.opencv.core.Mat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/*
* Utilizad para guardar la configuracion de la camara en un archivo JSON
*/
public class SaveConfigCameraUtils {

    public static void saveToJson(File file, Mat cameraMatrix, Mat distCoeffs, int width, int height) throws IOException {
        CalibrationData data = new CalibrationData();
        data.setCameraMatrix(new double[3][3]);
        double[] tmp = new double[3];
        for (int r = 0; r < 3; r++) {
            cameraMatrix.get(r, 0, tmp);
            for (int c = 0; c < 3; c++) data.getCameraMatrix()[r][c] = tmp[c];
        }

        int len = (int) (distCoeffs.total() * distCoeffs.channels());
        double[] dc = new double[len];
        distCoeffs.get(0, 0, dc);
        data.setDistCoeffs(dc);

        data.setImageSize(new int[]{width, height});
        data.setTimestamp(java.time.Instant.now().toString());

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        }
    }
}

