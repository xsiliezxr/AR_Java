package com.angelsiliezar.arjava.util;

import javafx.scene.image.Image;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.awt.image.DataBufferByte;

/**
 * Clase utilitaria para conversiones de imagen.
 * Al ser estática, no necesita instanciarse.
 */

public class ImageUtils {

    private ImageUtils() {
    }

    /**
     * Convierte Mat (OpenCV) a Image (JavaFX) para la UI.
     */
    public static Image matToJavaFXImage(Mat frame) {
        if (frame == null || frame.empty()) {
            return null;
        }
        MatOfByte bufferBytes = new MatOfByte();
        Imgcodecs.imencode(".png", frame, bufferBytes);
        return new Image(new ByteArrayInputStream(bufferBytes.toArray()));
    }

    /**
     * Convierte Mat (OpenCV) a BufferedImage (AWT) para JMonkeyEngine.
     */
    public static BufferedImage matToBufferedImage(Mat frame) {
        if (frame == null || frame.empty()) return null;

        int type = BufferedImage.TYPE_3BYTE_BGR;

        // Optimización: Usar buffer size calculado
        int bufferSize = frame.channels() * frame.cols() * frame.rows();
        byte[] buffer = new byte[bufferSize];

        // Copia de bajo nivel (rápida)
        frame.get(0, 0, buffer);

        BufferedImage image = new BufferedImage(frame.cols(), frame.rows(), type);
        final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(buffer, 0, targetPixels, 0, buffer.length);

        return image;
    }
}