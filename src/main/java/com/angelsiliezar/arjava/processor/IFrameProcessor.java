package com.angelsiliezar.arjava.processor;

import com.angelsiliezar.arjava.model.FramePackage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public interface IFrameProcessor {

    /*
     * Procesa un frame de entrada para mostrar un resultado.
     * @param inputFrame frame de entrada a procesar
     * */
    void process(FramePackage pack);

    void dispose();

    void setViewToUpdate(ImageView viewToUpdate);
}
