package com.angelsiliezar.arjava.model;

import org.opencv.core.Mat;
import org.opencv.core.Size;

/**
 * POJO para serializar/deserializar la calibración de cámara en JSON.
 * @author Angel Siliezar
 */
public class CalibrationData {
    private int version = 1;
    private double[][] cameraMatrix;
    private double[] distCoeffs;
    private int[] imageSize; // [width, height]
    private String timestamp;

    public CalibrationData() {}

    public CalibrationData(double[][] cameraMatrix, double[] distCoeffs, int[] imageSize, String timestamp) {
        this.cameraMatrix = cameraMatrix;
        this.distCoeffs = distCoeffs;
        this.imageSize = imageSize;
        this.timestamp = timestamp;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public double[][] getCameraMatrix() {
        return cameraMatrix;
    }

    public void setCameraMatrix(double[][] cameraMatrix) {
        this.cameraMatrix = cameraMatrix;
    }

    public double[] getDistCoeffs() {
        return distCoeffs;
    }

    public void setDistCoeffs(double[] distCoeffs) {
        this.distCoeffs = distCoeffs;
    }

    public int[] getImageSize() {
        return imageSize;
    }

    public void setImageSize(int[] imageSize) {
        this.imageSize = imageSize;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    // Helpers
    public void setCameraMatrix(Mat mat) {
        if (mat == null || mat.rows() < 3 || mat.cols() < 3) return;
        double[][] arr = new double[3][3];
        double[] tmp = new double[3];
        for (int r = 0; r < 3; r++) {
            mat.get(r, 0, tmp);
            for (int c = 0; c < 3; c++) {
                arr[r][c] = tmp[c];
            }
        }
        this.cameraMatrix = arr;
    }

    public void setDistCoeffs(Mat mat) {
        if (mat == null) return;
        int len = (int) (mat.total() * mat.channels());
        if (len <= 0) return;
        double[] vals = new double[len];
        mat.get(0, 0, vals);
        this.distCoeffs = vals;
    }

    public void setImageSize(Size size) {
        if (size == null) return;
        this.imageSize = new int[] { (int) size.width, (int) size.height };
    }
}
