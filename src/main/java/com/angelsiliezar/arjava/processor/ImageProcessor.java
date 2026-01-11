package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import com.angelsiliezar.arjava.util.FXUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import com.angelsiliezar.arjava.util.PathUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint2f;
import org.opencv.core.Point;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.util.Arrays;
import java.util.List;


/*
* Procesador de frames que superpone una imagen sobre los marcadores detectados usando homografía.
* La imagen se carga desde un archivo y se transforma para ajustarse a la perspectiva del marcador
* */
public class ImageProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;
    private final Mat img;
    private final MatOfPoint2f imgCornersMat;

    public ImageProcessor(Mat img) {
        this.img = img;
        // Definir las esquinas de la imagen
        List<Point> imgCorners = Arrays.asList(
                new Point(0, 0), // ARRIBA IZQ
                new Point(img.width() - 1, 0), // ARRIBA DER
                new Point(img.width() - 1, img.height() - 1), // ABAJO DER
                new Point(0, img.height() - 1) // ABAJO IZQ
        );
        imgCornersMat = new MatOfPoint2f();
        imgCornersMat.fromList(imgCorners);
    }

    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();
        if (frame == null || frame.empty()) return;

        List<Mat> corners = pack.getCorners();
        Mat ids = pack.getIds();

        if (!ids.empty() && !corners.isEmpty()) {
            if (corners.size() == ids.rows()) {
                for (Mat corner : corners) {
                    if (corner == null || corner.rows() < 1 || corner.cols() < 4) continue;

                    Point p0 = new Point(corner.get(0, 0));
                    Point p1 = new Point(corner.get(0, 1));
                    Point p2 = new Point(corner.get(0, 2));
                    Point p3 = new Point(corner.get(0, 3));

                    List<Point> markerCorners = Arrays.asList(p0, p1, p2, p3);
                    MatOfPoint2f markerCornersMat = new MatOfPoint2f();
                    markerCornersMat.fromList(markerCorners);

                    Mat homography = Imgproc.getPerspectiveTransform(imgCornersMat, markerCornersMat);
                    Mat warpedImg = new Mat();
                    Imgproc.warpPerspective(img, warpedImg, homography, frame.size());

                    Mat grayWarped = new Mat();
                    Imgproc.cvtColor(warpedImg, grayWarped, Imgproc.COLOR_BGR2GRAY);
                    Mat mask = new Mat();
                    Imgproc.threshold(grayWarped, mask, 1, 255, Imgproc.THRESH_BINARY);

                    warpedImg.copyTo(frame, mask);

                    markerCornersMat.release();
                    homography.release();
                    warpedImg.release();
                    grayWarped.release();
                    mask.release();
                }
            }
        }

        Image image = ImageUtils.matToJavaFXImage(frame);

        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate.getScene() != null) {
                viewToUpdate.setImage(image);
            }
        });

        frame.release();
    }

    @Override
    public void dispose() {
        if (img != null) img.release();
        if (imgCornersMat != null) imgCornersMat.release();
    }

    @Override
    public void setViewToUpdate(ImageView viewToUpdate) {
        this.viewToUpdate = viewToUpdate;
    }
}
