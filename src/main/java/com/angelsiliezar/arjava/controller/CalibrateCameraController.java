package com.angelsiliezar.arjava.controller;

import com.angelsiliezar.arjava.util.ImageUtil;
import com.angelsiliezar.arjava.util.PathUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.File;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 *
 * @author angel
 */
public class CalibrateCameraController implements Initializable {

    @FXML
    private TextField txtSize, txtCorners, txtPathImages, txtPathSave;


    public void close() {

    }

    @FXML
    private void calibrate(ActionEvent event) {
        // Para cada caracter del texto
        String text = txtCorners.getText();
        String path = txtPathImages.getText();
        String pathSave = txtPathSave.getText();
        List<Integer> corners = new ArrayList<>();

        try {
            String[] parts = text.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Formato incorrecto: usa formato 'ancho,largo' como '10,7'");
            }
            int cols = Integer.parseInt(parts[0].trim());
            int rows = Integer.parseInt(parts[1].trim());

            Size patternSize = new Size(cols, rows);
            float squareSize = Float.parseFloat(txtSize.getText());// tamaño en metros

            MatOfPoint3f objp = new MatOfPoint3f();
            List<Point3> objPoints = new ArrayList<>();
            // Criterio
            TermCriteria criteria = new TermCriteria(
                    TermCriteria.EPS + TermCriteria.MAX_ITER, 30, 0.001);

            // Preparar los puntos 3d con z = 0
            for (int i = 0; i < patternSize.height; i++) {
                for (int j = 0; j < patternSize.width; j++) {
                    // X , Y ,Z
                    objPoints.add(new Point3(j * squareSize, i * squareSize, 0));
                }
            }
            objp.fromList(objPoints);
            // Preparar las listas
            List<Mat> objPointsList = new ArrayList<>();
            List<Mat> imgPointsList = new ArrayList<>();

            // aceptar solo imgs .jpg o .jpeg
            FilenameFilter jpegFilter = new FilenameFilter() {
                @Override
                public boolean accept(File dir, String name) {
                    return name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg");
                }
            };

            File dir = new File(path);
            File[] files = dir.listFiles(jpegFilter);
            Mat gray = new Mat();
            MatOfPoint2f cornersMat = new MatOfPoint2f();

            for (File file : files) {
                // leer una imagen
                Mat img = Imgcodecs.imread(file.getAbsolutePath());
                // Convertir a escala de grises
                Imgproc.cvtColor(img, gray, Imgproc.COLOR_BGR2GRAY);
                // encontrar esquinas
                boolean found = Calib3d.findChessboardCorners(
                        gray, patternSize, cornersMat);

                if (found) {
                    // Si encontro esquinas
                    // Refinar esquinas
                    Imgproc.cornerSubPix(gray, cornersMat, new Size(11, 11), new Size(-1, -1), criteria);
                    // Agregar a la lista de los puntos
                    objPointsList.add(objp.clone());
                    imgPointsList.add(cornersMat);
                    // dibujar las esquinbas
                    Calib3d.drawChessboardCorners(img, patternSize, cornersMat, found);
                    // Preparar el archivo FXML
                    FXMLLoader fxml = new FXMLLoader(getClass().getResource(PathUtil.CAMERA_VIEW));
                    // Preparar la nueva ventana
                    Stage stage = new Stage();
                    stage.setScene(new Scene(fxml.load()));
                    // Obtener la imagen a mostrar
                    ImageView imgShow = ((CameraController) fxml.getController()).getImgCamera();
                    // colocar la imagen del marcador
                    imgShow.setImage(ImageUtil.matToJavaFXImage(img));
                    stage.setTitle("Corners");
                    stage.show();
                }
            }
            // Obtener la primer imagen
            Mat firstImage = Imgcodecs.imread(files[0].getAbsolutePath());
            // obtener el tamaño de esa imagen
            Size imageSize = new Size(firstImage.width(), firstImage.height());

            Mat cameraMatrix = new Mat();
            Mat distCoeffs = new Mat();
            List<Mat> rvecs = new ArrayList<>();
            List<Mat> tvecs = new ArrayList<>();
            // calibrar la camara
            Calib3d.calibrateCamera(
                    objPointsList, imgPointsList, imageSize,
                    cameraMatrix, distCoeffs, rvecs, tvecs);
            // Guardar los datos
            saveData(pathSave + "calibracion.txt", cameraMatrix, distCoeffs);

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Ha ocurrido un error.");
            alert.setContentText(e.getMessage());
            alert.show();
        }
    }

    private void saveData(String path, Mat cameraMatrix, Mat distCoeffs) {
        try {
            FileWriter writer = new FileWriter(path);
            // obtener los datos de la matrix y guardarlos en un archivo .txt
            writer.write(cameraMatrix.dump());
            writer.write("\n-" + distCoeffs.dump());
            writer.close();
            System.out.println("Datos guardados en " + path);
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }

}
