package com.angelsiliezar.arjava.model; // Cambio de paquete para orden

import org.opencv.core.Mat;

public class PoseData {

    // volatile asegura que los hilos (OpenCV y JME) lean el valor más reciente
    public volatile double tx, ty, tz;
    public volatile double rx, ry, rz;

    public void updatePose(Mat tvec, Mat rvec) {
        tx = tvec.get(0, 0)[0];
        ty = tvec.get(1, 0)[0];
        tz = tvec.get(2, 0)[0];
        rx = rvec.get(0, 0)[0];
        ry = rvec.get(1, 0)[0];
        rz = rvec.get(2, 0)[0];
    }
}