package com.angelsiliezar.arjava;

import com.angelsiliezar.arjava.util.ManagerScene;
import com.angelsiliezar.arjava.util.PathUtil;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class ARJava extends Application {


    public static void startApplication(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("ARJava");
        stage.setMaximized(true);
        stage.getIcons().add(new Image(getClass().getResourceAsStream(PathUtil.LOGO_IMG)));
        stage.setScene(new Scene(ManagerScene.loadFXML(PathUtil.MAIN_VIEW)));

        stage.show();
    }
}
