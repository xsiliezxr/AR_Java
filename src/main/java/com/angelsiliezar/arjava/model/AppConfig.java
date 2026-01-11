package com.angelsiliezar.arjava.model;

import org.opencv.core.Mat;
import org.opencv.core.MatOfDouble;
import org.opencv.core.Size;
import org.opencv.objdetect.Dictionary;
import org.opencv.videoio.VideoCapture;

/*
 * Clase para representar la configuración de la aplicación.
 * No se puede modificar una vez creada.
 * */
public class AppConfig {
    private VideoCapture camera;
    private final float markerSize;
    private final Mat cameraMatrix;
    private final Dictionary dictionary;
    private final Mat distCoeffs;
    private final Size frameSize;

    public AppConfig(VideoCapture camera, float markerSize, Dictionary dictionary, Mat cameraMatrix, Mat distCoeffs, Size frameSize) {
        this.frameSize = frameSize;

        if (cameraMatrix == null || distCoeffs == null)
            throw new IllegalArgumentException("La calibración no puede ser nula");

        this.camera = camera;
        this.dictionary = dictionary;
        this.markerSize = markerSize;
        this.cameraMatrix = cameraMatrix;
        this.distCoeffs = distCoeffs;
    }

    public VideoCapture getCamera() {
        return camera;
    }

    public Dictionary getDictionary() {
        return dictionary;
    }

    public float getMarkerSize() {
        return markerSize;
    }

    public Mat getCameraMatrix() {
        return cameraMatrix;
    }

    public Mat getDistCoeffs() {
        return distCoeffs;
    }

    public Size getFrameSize() {
        return frameSize;
    }

    /**
     * Devuelve los distCoeffs como MatOfDouble (copia si es necesario).
     */
    public MatOfDouble getDistCoeffsAsMatOfDouble() {
        if (distCoeffs == null) return new MatOfDouble();
        if (distCoeffs instanceof MatOfDouble) return (MatOfDouble) distCoeffs;
        double[] data = new double[(int) (distCoeffs.total() * distCoeffs.channels())];
        distCoeffs.get(0, 0, data);
        return new MatOfDouble(data);
    }


}
