package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import com.angelsiliezar.arjava.util.FXUtils;
import com.angelsiliezar.arjava.util.ImageUtils;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.opencv.core.Mat;
import org.opencv.core.Scalar;
import org.opencv.objdetect.Objdetect;

/*
* Procesador que dibuja los marcadores detectados en el frame
* */
public class IdentifyProcessor implements IFrameProcessor {

    private ImageView viewToUpdate;
    private final Scalar colorValid = new Scalar(0,255,0 ); // Verde claro
    private final Scalar colorRejected = new Scalar(0, 0, 255);  // Rojo


    @Override
    public void process(FramePackage pack) {
        Mat frame = pack.getFrame().clone();

        Mat ids = pack.getIds();
        java.util.List<Mat> corners = pack.getCorners();
        java.util.List<Mat> rejected = pack.getRejected();

        if (ids.rows() > 0 && !corners.isEmpty()) {
            Objdetect.drawDetectedMarkers(frame, corners, ids, colorValid);
        }

        if (rejected != null && !rejected.isEmpty()) {
            Objdetect.drawDetectedMarkers(frame, rejected, new Mat(), colorRejected);
        }

        Image img = ImageUtils.matToJavaFXImage(frame);

        FXUtils.runOnFxIfNeeded(() -> {
            if (viewToUpdate.getScene() != null) {
                viewToUpdate.setImage(img);
            }
        });

        frame.release();
    }

    @Override
    public void dispose() {}

    @Override
    public void setViewToUpdate(ImageView viewToUpdate) {
        this.viewToUpdate = viewToUpdate;
    }
}