package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import com.angelsiliezar.arjava.util.FXUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;

import java.util.List;

/**
 * Procesador de frames para dibujar un cubo 3D sobre los marcadores detectados.
 * @author Angel Siliezar
 * */
public class CubeProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;


    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();
        if (frame == null || frame.empty()) return;

        Mat cameraMatrix = pack.getCameraMatrix();
        MatOfDouble distCoeffs = pack.getDistCoeffs();

        float markerSize = pack.getMarkerSize();
        float x = markerSize / 2f, y = x, z = 0;
        MatOfPoint3f corners3D = pack.getCorners3D();

        MatOfPoint3f cube = new MatOfPoint3f(
                new Point3(-x, -y, z),
                new Point3(x, -y, z),
                new Point3(x, y, z),
                new Point3(-x, y, z),
                new Point3(-x, -y, markerSize / 2f),
                new Point3(x, -y, markerSize / 2f),
                new Point3(x, y, markerSize / 2f),
                new Point3(-x, y, markerSize / 2f)
        );

        MatOfPoint2f proyectedPoints = new MatOfPoint2f();
        List<Point> points;
        int lineWidth = 5, typeLine = Imgproc.LINE_AA;
        Scalar color = new Scalar(62, 163, 62); // verde oscuro

        List<Mat> corners = pack.getCorners();
        Mat ids = pack.getIds();

        List<Mat> rvecs = pack.getRvecs();
        List<Mat> tvecs = pack.getTvecs();

        if (ids != null && !ids.empty() && corners != null && !corners.isEmpty()) {
            if (corners.size() == ids.rows()) {
                for (int i = 0; i < ids.rows(); i++) {
                    Mat corner = corners.get(i);
                    if (corner == null || corner.total() != 4) continue;

                    Mat markerCorners = corner.reshape(2, 4);
                    MatOfPoint2f imagePoints = new MatOfPoint2f(markerCorners);

                    Mat rvec, tvec;
                    if (rvecs != null && tvecs != null && rvecs.size() > i && tvecs.size() > i) {
                        rvec = rvecs.get(i);
                        tvec = tvecs.get(i);
                    } else {
                        rvec = new Mat();
                        tvec = new Mat();
                        Calib3d.solvePnP(corners3D, imagePoints, cameraMatrix, distCoeffs, rvec, tvec);
                    }

                    boolean success = (rvec != null && tvec != null);
                    if (success) {
                        Calib3d.projectPoints(cube, rvec, tvec, cameraMatrix, distCoeffs, proyectedPoints);
                        points = proyectedPoints.toList();

                        // ABAJO
                        Imgproc.line(frame, points.get(0), points.get(1), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(1), points.get(2), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(2), points.get(3), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(3), points.get(0), color, lineWidth, typeLine);

                        // UNIONES
                        Imgproc.line(frame, points.get(0), points.get(4), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(1), points.get(5), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(2), points.get(6), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(3), points.get(7), color, lineWidth, typeLine);

                        // ARRIBA
                        Imgproc.line(frame, points.get(4), points.get(5), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(5), points.get(6), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(6), points.get(7), color, lineWidth, typeLine);
                        Imgproc.line(frame, points.get(7), points.get(4), color, lineWidth, typeLine);
                    }
                }
            }
        }

        Image frameFX = ImageUtils.matToJavaFXImage(frame);

        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate.getScene() != null) {
                viewToUpdate.setImage(frameFX);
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
