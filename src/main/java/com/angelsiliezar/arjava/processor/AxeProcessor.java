package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import com.angelsiliezar.arjava.util.FXUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint2f;

import java.util.List;

/**
 * Procesador de frames que dibuja los ejes de los marcadores detectados.
 */
public class AxeProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;

    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();
        if (frame == null || frame.empty()) return;

        Mat cameraMatrix = pack.getCameraMatrix();
        Mat distCoeffsMat = pack.getDistCoeffs();
        MatOfPoint2f imgPoints;
        org.opencv.core.MatOfPoint3f corners3D = pack.getCorners3D();
        float markerSize = pack.getMarkerSize();

        List<Mat> corners = pack.getCorners();
        Mat ids = pack.getIds();
        List<Mat> rvecs = pack.getRvecs();
        List<Mat> tvecs = pack.getTvecs();

        if (ids != null && !ids.empty() && corners != null && !corners.isEmpty()) {
            if (corners.size() == ids.rows()) {
                for (int i = 0; i < ids.rows(); i++) {

                    Mat markerCorners = corners.get(i).reshape(2, 4);
                    imgPoints = new MatOfPoint2f(markerCorners);
                    // Dibujar los ejes del marcador
                    Calib3d.drawFrameAxes(frame, cameraMatrix, pack.getDistCoeffs(),rvecs.get(i),tvecs.get(i), markerSize / 2f);
                }
            }
        }

        Image image = ImageUtils.matToJavaFXImage(frame);

        // Actualizar UI
        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate.getScene() != null) {
                viewToUpdate.setImage(image);
            }
        });

        frame.release();
    }

    @Override
    public void dispose() {
    }

    @Override
    public void setViewToUpdate(ImageView viewToUpdate) {
        this.viewToUpdate = viewToUpdate;
    }
}
