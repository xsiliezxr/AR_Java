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

public class ModelProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;

    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();
        if (frame == null || frame.empty()) return;

        Mat cameraMatrix = pack.getCameraMatrix();
        MatOfDouble distCoeffs = pack.getDistCoeffs();

        List<Mat> corners = pack.getCorners();
        Mat ids = pack.getIds();

        float markerSize = pack.getMarkerSize();
        float x = markerSize / 2, y = x, z = 0;
        MatOfPoint3f corners3D = pack.getCorners3D();

        MatOfPoint3f cubePoints = new MatOfPoint3f(
                new Point3(-x, -y, z),
                new Point3(x, -y, z),
                new Point3(x, y, z),
                new Point3(-x, y, z),
                new Point3(-x, -y, markerSize),
                new Point3(x, -y, markerSize),
                new Point3(x, y, markerSize),
                new Point3(-x, y, markerSize)
        );

        MatOfPoint2f proyectedPointsCube = new MatOfPoint2f();
        List<Point> pointsCube;
        int lineCubeWidth = 5, typeLine = Imgproc.LINE_AA;
        Scalar colorCube = new Scalar(255, 128, 0);

        MatOfPoint3f letterPoints = new MatOfPoint3f(
                new Point3(-x, 0, 0),
                new Point3(-x / 2, 0, markerSize / 2),
                new Point3(x / 2, 0, markerSize / 2),
                new Point3(x, 0, 0),
                new Point3(0, 0, markerSize)
        );
        MatOfPoint2f proyectedPointsLetter = new MatOfPoint2f();
        List<Point> pointsLetter;
        Scalar colorLetter = new Scalar(0, 0, 255);

        MatOfPoint3f CrossPoints = new MatOfPoint3f(
                new Point3(-x / 2, -y / 2, 0),
                new Point3(x / 2, -y / 2, 0),
                new Point3(x / 2, y / 2, 0),
                new Point3(-x / 2, y / 2, 0),

                new Point3(-x / 2, -y / 2, markerSize),
                new Point3(x / 2, -y / 2, markerSize),
                new Point3(x / 2, y / 2, markerSize),
                new Point3(-x / 2, y / 2, markerSize)
        );

        MatOfPoint2f proyectedPointsRectangle = new MatOfPoint2f();
        List<Point> pointsRectangle;
        Scalar colorRectangle = new Scalar(35, 50, 94);

        List<Mat> rvecs = pack.getRvecs();
        List<Mat> tvecs = pack.getTvecs();

        if (ids != null && !ids.empty() && corners != null && !corners.isEmpty()) {
            if (corners.size() == ids.rows()) {
                for (int i = 0; i < ids.rows(); i++) {
                    Mat auxCorner = corners.get(i);
                    if (auxCorner == null || auxCorner.total() != 4) continue;

                    int id = (int) ids.get(i, 0)[0];
                    Mat markerCorner = auxCorner.reshape(2, 4);

                    Mat rvec, tvec;
                    if (rvecs != null && tvecs != null && rvecs.size() > i && tvecs.size() > i) {
                        rvec = rvecs.get(i);
                        tvec = tvecs.get(i);
                    } else {
                        rvec = new Mat();
                        tvec = new Mat();
                        MatOfPoint2f imagePoints = new MatOfPoint2f(markerCorner);
                        Calib3d.solvePnP(corners3D, imagePoints, cameraMatrix, distCoeffs, rvec, tvec);
                    }

                    boolean success = (rvec != null && tvec != null);
                    switch (id) {
                        case 1:
                            if (success) {
                                Calib3d.projectPoints(cubePoints, rvec, tvec, cameraMatrix, distCoeffs, proyectedPointsCube);
                                pointsCube = proyectedPointsCube.toList();

                                Imgproc.line(frame, pointsCube.get(0), pointsCube.get(1), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(1), pointsCube.get(2), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(2), pointsCube.get(3), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(3), pointsCube.get(0), colorCube, lineCubeWidth, typeLine);

                                Imgproc.line(frame, pointsCube.get(0), pointsCube.get(4), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(1), pointsCube.get(5), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(2), pointsCube.get(6), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(3), pointsCube.get(7), colorCube, lineCubeWidth, typeLine);

                                Imgproc.line(frame, pointsCube.get(4), pointsCube.get(5), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(5), pointsCube.get(6), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(6), pointsCube.get(7), colorCube, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsCube.get(7), pointsCube.get(4), colorCube, lineCubeWidth, typeLine);
                            }
                            break;
                        case 2:
                            if (success) {
                                Calib3d.projectPoints(CrossPoints, rvec, tvec, cameraMatrix, distCoeffs, proyectedPointsRectangle);
                                pointsRectangle = proyectedPointsRectangle.toList();

                                Imgproc.line(frame, pointsRectangle.get(0), pointsRectangle.get(1), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(1), pointsRectangle.get(2), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(2), pointsRectangle.get(3), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(3), pointsRectangle.get(0), colorRectangle, lineCubeWidth, typeLine);

                                Imgproc.line(frame, pointsRectangle.get(0), pointsRectangle.get(4), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(1), pointsRectangle.get(5), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(2), pointsRectangle.get(6), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(3), pointsRectangle.get(7), colorRectangle, lineCubeWidth, typeLine);

                                Imgproc.line(frame, pointsRectangle.get(4), pointsRectangle.get(5), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(5), pointsRectangle.get(6), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(6), pointsRectangle.get(7), colorRectangle, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsRectangle.get(7), pointsRectangle.get(4), colorRectangle, lineCubeWidth, typeLine);
                            }
                            break;
                        case 4:
                            if (success) {
                                Calib3d.projectPoints(letterPoints, rvec, tvec, cameraMatrix, distCoeffs, proyectedPointsLetter);
                                pointsLetter = proyectedPointsLetter.toList();

                                Imgproc.line(frame, pointsLetter.get(0), pointsLetter.get(4), colorLetter, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsLetter.get(1), pointsLetter.get(2), colorLetter, lineCubeWidth, typeLine);
                                Imgproc.line(frame, pointsLetter.get(3), pointsLetter.get(4), colorLetter, lineCubeWidth, typeLine);
                            }
                            break;
                    }
                }
            }
        }

        Image frameFX = ImageUtils.matToJavaFXImage(frame);

        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate.getScene() != null) viewToUpdate.setImage(frameFX);
        });

        frame.release();
    }

    @Override
    public void dispose() {
        // No recursos propios
    }

    @Override
    public void setViewToUpdate(ImageView viewToUpdate) {
        this.viewToUpdate = viewToUpdate;
    }
}
