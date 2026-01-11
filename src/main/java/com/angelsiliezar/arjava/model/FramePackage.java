package com.angelsiliezar.arjava.model;

import org.opencv.core.Mat;
import org.opencv.core.MatOfDouble;
import org.opencv.core.MatOfPoint3f;

import java.util.List;

/*
 * Record para encapsular un frame y sus datos asociados
 * (por ejemplo, los IDs de los marcadores detectados en ese frame)
 * */
public class FramePackage {
    private final Mat frame;
    private final Mat ids;
    private final List<Mat> corners;
    private final List<Mat> rejected;
    private final List<Mat> rvecs;
    private final List<Mat> tvecs;

    private final Mat cameraMatrix;
    private final MatOfDouble distCoeffs;
    private final float markerSize;
    private final MatOfPoint3f corners3D;

    public FramePackage(Mat frame, Mat ids, List<Mat> corners, List<Mat> rejected, List<Mat> rvecs, List<Mat> tvecs,
                        Mat cameraMatrix, MatOfDouble distCoeffs, float markerSize, MatOfPoint3f corners3D) {
        this.frame = frame;
        this.ids = ids;
        this.corners = corners;
        this.rejected = rejected;
        this.rvecs = rvecs;
        this.tvecs = tvecs;
        this.cameraMatrix = cameraMatrix;
        this.distCoeffs = distCoeffs;
        this.markerSize = markerSize;
        this.corners3D = corners3D;
    }

    public FramePackage(Mat frame, Mat ids, List<Mat> corners, List<Mat> rejected, Mat rvecsMat, Mat tvecsMat) {
        this(frame, ids, corners, rejected,
                rvecsMat == null ? null : java.util.Collections.singletonList(rvecsMat),
                tvecsMat == null ? null : java.util.Collections.singletonList(tvecsMat),
                null, null, 0f, null);
    }

    public Mat getFrame() {
        return frame;
    }

    public Mat getIds() {
        return ids;
    }

    public List<Mat> getCorners() {
        return corners;
    }

    public List<Mat> getRejected() {
        return rejected;
    }

    public List<Mat> getRvecs() {
        return rvecs;
    }

    public List<Mat> getTvecs() {
        return tvecs;
    }

    public Mat getCameraMatrix() {
        return cameraMatrix;
    }

    public MatOfDouble getDistCoeffs() {
        return distCoeffs;
    }

    public float getMarkerSize() {
        return markerSize;
    }

    public MatOfPoint3f getCorners3D() {
        return corners3D;
    }
}
