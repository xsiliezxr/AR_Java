package com.angelsiliezar.arjava.controller;

import com.angelsiliezar.arjava.model.CalibrationData;
import com.angelsiliezar.arjava.util.CustomAlert;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 *
 * @author Angel Siliezar
 */
public class CalibrateCameraController implements Initializable {

    @FXML
    private TextField txtSize, txtCorners, txtPathCalibration;

    private File directoryImages;

    private Size patternSize;
    private double squareSize;
    private File[] files;
    private ArrayList<Mat> rvecs;
    private ArrayList<Mat> tvecs;
    private MatOfPoint3f points3D ;
    private List<Point3> objectPoints;
    private List<Mat> objPointsList;
    private List<Mat> imgPointsList;
    private MatOfPoint2f cornersMat ;
    // Criterio
    private final TermCriteria criteria = new TermCriteria(TermCriteria.EPS + TermCriteria.MAX_ITER, 30, 0.001);


    // aceptar solo imgs .jpg o .jpeg
    private final FilenameFilter jpegFilter = new FilenameFilter() {
        @Override
        public boolean accept(File dir, String name) {
            return name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg");
        }
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }

    /*
     * Llamado al dar click en el boton "calibrar"
     * */

    public void calibrate() {
        Mat cameraMatrix = new Mat();
        Mat distCoeffs = new Mat();
        rvecs = new ArrayList<>();
        tvecs = new ArrayList<>();
        points3D = new MatOfPoint3f();
        objectPoints = new ArrayList<>();
        objPointsList = new ArrayList<>();
        imgPointsList = new ArrayList<>();
        cornersMat = new MatOfPoint2f();

        if (!validateCorners()) return;
        if (!validateSize()) return;

        convertPoints();

        // Obtener la primer imagen
        Mat firstImage = Imgcodecs.imread(files[0].getAbsolutePath());
        // obtener el tamaño de esa imagen
        Size imageSize = new Size(firstImage.width(), firstImage.height());

        findPoints();

        // calibrar la camara
        Calib3d.calibrateCamera(objPointsList, imgPointsList, imageSize, cameraMatrix, distCoeffs, rvecs, tvecs);
        // Guardar los datos
        saveData(getPathToSaveCalibration(), cameraMatrix, distCoeffs, imageSize);
    }

    private void findPoints() {

        Mat gray = new Mat();

        for (File image : files) {
            // leer una imagen
            Mat img = Imgcodecs.imread(image.getAbsolutePath());
            // Convertir a escala de grises
            Imgproc.cvtColor(img, gray, Imgproc.COLOR_BGR2GRAY);
            // encontrar esquinas
            boolean cornerFound = Calib3d.findChessboardCorners(gray, patternSize, cornersMat);

            if (cornerFound) {
                // Refinar esquinas
                Imgproc.cornerSubPix(gray, cornersMat, new Size(11, 11), new Size(-1, -1), criteria);
                // Agregar a la lista de los puntos
                objPointsList.add(points3D.clone());
                imgPointsList.add(cornersMat);
                // dibujar las esquinbas
                Calib3d.drawChessboardCorners(img, patternSize, cornersMat, true);
            }
        }
    }

    private void saveData(String path, Mat cameraMatrix, Mat distCoeffs, Size imageSize) {
        try {
            if (path.isEmpty()) throw new IOException("No se ha seleccionado una ruta para guardar la calibración.");

            CalibrationData data = new CalibrationData();
            data.setCameraMatrix(cameraMatrix);
            data.setDistCoeffs(distCoeffs);
            data.setImageSize(imageSize);
            data.setTimestamp(Instant.now().toString());
            // Serializar a JSON
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(data);
            // Guardar en archivo
            FileWriter writer = new FileWriter(path);
            writer.write(json);
            writer.close();
            CustomAlert.showInfoAlert("CALIBRACIÓN GUARDADA", "La calibración se ha guardado correctamente en:\n" + path);
        } catch (IOException e) {
            CustomAlert.showErrorAlert("ERROR AL GUARDAR LA CALIBRACIÓN", "Ha ocurrido: " + e.getMessage());
        }
    }

    private boolean validateCorners() {
        try {
            String text = txtCorners.getText();
            // Dividir el texto por la coma
            String[] textDivide = text.split(",");
            // Validar que tenga dos partes
            if (textDivide.length != 2)
                throw new IllegalArgumentException("Formato incorrecto: usa formato 'ancho,largo' como '10,7'");
            // Convertir a enteros
            int cols = Integer.parseInt(textDivide[0].trim());
            int rows = Integer.parseInt(textDivide[1].trim());
            // Validar que sea positivo y que no sea cero
            if (cols <= 0 || rows <= 0) {
                throw new IllegalArgumentException("Los valores de ancho y largo deben ser mayores que cero.");
            }
            // Asignar el tamaño del patrón
            patternSize = new Size(cols, rows);
            return true;
        } catch (Exception e) {
            CustomAlert.showErrorAlert("Error en esquinas", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    private boolean validateSize() {
        try {
            squareSize = Float.parseFloat(txtSize.getText());
            if (squareSize <= 0) throw new IllegalArgumentException("El tamaño debe ser mayor que cero.");
            return true;
        } catch (Exception e) {
            CustomAlert.showErrorAlert("Error en tamaño", "Ha ocurrido: " + e.getMessage());
            return false;
        }
    }

    private void convertPoints() {
        // Preparar los puntos 3d con z = 0
        for (int i = 0; i < patternSize.height; i++) {
            for (int j = 0; j < patternSize.width; j++) {
                // X , Y ,Z
                objectPoints.add(new Point3(j * squareSize, i * squareSize, 0));
            }
        }
        points3D.fromList(objectPoints);
    }

    private boolean validateImages(File directory) {
        files = directory.listFiles(jpegFilter);
        return files != null;
    }


    private String getPathToSaveCalibration() {
        FileChooser saver = new FileChooser();
        saver.setTitle("Guardar archivo de calibración");

        FileChooser.ExtensionFilter filtroJson = new FileChooser.ExtensionFilter("Archivos JSON (*.json)", "*.json");
        saver.getExtensionFilters().add(filtroJson);

        saver.setInitialFileName("calibration.json");
        saver.setInitialDirectory(directoryImages);

        // Obtener la ventana actual
        Stage stage = (Stage) txtSize.getScene().getWindow();
        File calibrationFile = saver.showSaveDialog(stage);
        // Si el usuario cancela la operación de guardado
        if (calibrationFile == null) return "";

        // Asegurarse de que termine en .json
        String path = calibrationFile.getAbsolutePath();
        if (!path.toLowerCase().endsWith(".json")) path += ".json";
        return path;
    }


    /*
     * Buscar ruta del archivo de las fotos para calibrar
     * */
    public void searchDirectory() {
        DirectoryChooser selecter = new DirectoryChooser();
        selecter.setTitle("Seleccionar carpeta de imágenes");

        // Obtener la ventana actual
        Stage stage = (Stage) txtSize.getScene().getWindow();
        directoryImages = selecter.showDialog(stage);

        if (!validateImages(directoryImages)) {
            CustomAlert.showErrorAlert("ERROR en buscar imágenes",
                    "No se ha encontrado ninguna imágen en la carpeta seleccionado. ");
            return;
        }
        txtPathCalibration.setText(directoryImages.getAbsolutePath() + '\\');
    }

}
