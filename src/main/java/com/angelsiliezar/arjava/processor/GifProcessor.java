package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import com.angelsiliezar.arjava.util.FXUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GifProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;

    private final List<Mat> gifFramesBGR = new ArrayList<>();
    private final List<Mat> gifMasks = new ArrayList<>();

    private final MatOfPoint2f gifCornersMat;

    private int currentFrameIndex = 0;
    private long lastFrameTime = 0;
    private int frameDelayMs = 60;

    public GifProcessor(String gifPath) {
        File gifFile = new File(gifPath);

        try (ImageInputStream stream = ImageIO.createImageInputStream(gifFile)) {
            if (stream == null) throw new IllegalArgumentException("No se pudo leer el archivo");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IllegalArgumentException("Formato no soportado");

            ImageReader reader = readers.next();
            reader.setInput(stream);
            int count = reader.getNumImages(true);

            for (int i = 0; i < count; i++) {
                BufferedImage bi = reader.read(i);
                safeConvert(bi);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException("Error GIF: " + e.getMessage());
        }

        if (gifFramesBGR.isEmpty()) throw new IllegalArgumentException("GIF vacío");

        Mat first = gifFramesBGR.get(0);
        this.gifCornersMat = new MatOfPoint2f(
                new Point(0, 0), new Point(first.cols(), 0),
                new Point(first.cols(), first.rows()), new Point(0, first.rows())
        );
    }

    /**
     * Convierte cualquier imagen a BGR + Máscara pixel por pixel.
     */
    private void safeConvert(BufferedImage rawImage) {
        BufferedImage image = new BufferedImage(rawImage.getWidth(), rawImage.getHeight(), BufferedImage.TYPE_INT_ARGB);
        image.getGraphics().drawImage(rawImage, 0, 0, null);

        int w = image.getWidth();
        int h = image.getHeight();

        // Mats de OpenCV
        Mat bgr = new Mat(h, w, CvType.CV_8UC3);
        Mat mask = new Mat(h, w, CvType.CV_8UC1);

        byte[] bgrData = new byte[w * h * 3];
        byte[] maskData = new byte[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int pixel = image.getRGB(x, y);

                int alpha = (pixel >> 24) & 0xFF;
                int red   = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue  = (pixel) & 0xFF;

                int indexBGR = (y * w + x) * 3;
                int indexMask = (y * w + x);

                if (alpha > 10) {
                    maskData[indexMask] = (byte) 255;

                    bgrData[indexBGR] = (byte) blue;
                    bgrData[indexBGR + 1] = (byte) green;
                    bgrData[indexBGR + 2] = (byte) red;
                } else {
                    maskData[indexMask] = (byte) 0;

                    bgrData[indexBGR] = 0;
                    bgrData[indexBGR + 1] = 0;
                    bgrData[indexBGR + 2] = 0;
                }
            }
        }

        bgr.put(0, 0, bgrData);
        mask.put(0, 0, maskData);

        gifFramesBGR.add(bgr);
        gifMasks.add(mask);
    }

    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();
        if (frame.empty()) return;

        long now = System.currentTimeMillis();
        if (now - lastFrameTime > frameDelayMs) {
            currentFrameIndex = (currentFrameIndex + 1) % gifFramesBGR.size();
            lastFrameTime = now;
        }

        Mat currentColor = gifFramesBGR.get(currentFrameIndex);
        Mat currentMask = gifMasks.get(currentFrameIndex);

        var corners = pack.getCorners();
        var ids = pack.getIds();

        if (!ids.empty() && !corners.isEmpty()) {
            int limit = Math.min(corners.size(), ids.rows());
            for (int i = 0; i < limit; i++) {
                Mat corner = corners.get(i);
                if (corner == null || corner.total() != 4) continue;

                MatOfPoint2f markerCorners = new MatOfPoint2f(corner);
                Mat homography = Imgproc.getPerspectiveTransform(gifCornersMat, markerCorners);

                // 1. Deformar Color
                Mat warpedColor = new Mat();
                Imgproc.warpPerspective(currentColor, warpedColor, homography, frame.size());

                Mat warpedMask = new Mat();
                Imgproc.warpPerspective(currentMask, warpedMask, homography, frame.size(), Imgproc.INTER_NEAREST);

                warpedColor.copyTo(frame, warpedMask);

                // Limpieza
                markerCorners.release();
                homography.release();
                warpedColor.release();
                warpedMask.release();
            }
        }

        Image imgFX = ImageUtils.matToJavaFXImage(frame);
        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate != null && viewToUpdate.getScene() != null) viewToUpdate.setImage(imgFX);
        });

        frame.release();
    }

    @Override
    public void dispose() {
        for (Mat m : gifFramesBGR) m.release();
        for (Mat m : gifMasks) m.release();
        gifFramesBGR.clear();
        gifMasks.clear();
        if (gifCornersMat != null) gifCornersMat.release();
    }

    @Override public void setViewToUpdate(ImageView v) { this.viewToUpdate = v; }
    public void setSpeed(int ms) { this.frameDelayMs = ms; }
}