package com.angelsiliezar.arjava.service;

import org.opencv.calib3d.Calib3d;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.ArucoDetector;
import org.opencv.objdetect.Dictionary;
import org.opencv.objdetect.Objdetect;
import org.opencv.videoio.VideoCapture;

import java.util.ArrayList;
import java.util.List;

public class CameraService implements Runnable {

    private boolean running = false;
    private final int cameraIndex;

    // OpenCV objects (Reutilizables para no saturar el Garbage Collector)
    private Mat frame, grayFrame;
    private Mat ids;
    private List<Mat> corners, rejected;
    private Dictionary dictionary;
    private ArucoDetector detector;

    // Calibración (VITAL PARA AR)
    private Mat cameraMatrix;
    private Mat distCoeffs;

    public CameraService(int cameraIndex) {
        this.cameraIndex = cameraIndex;
    }

    private void initOpenCVObjects() {
        frame = new Mat();
        grayFrame = new Mat();
        ids = new Mat();
        corners = new ArrayList<>();
        rejected = new ArrayList<>();

        // Usamos el diccionario estándar 4x4 (o el que uses tú)
        dictionary = Objdetect.getPredefinedDictionary(Objdetect.DICT_4X4_250);

        // Configuración del detector (Refinamiento de esquinas mejora el temblor)
        detector = new ArucoDetector(dictionary);

        // --- CALIBRACIÓN DUMMY (Si no tienes una real) ---
        // Debes reemplazar esto con tu calibración real para precisión perfecta.
        cameraMatrix = new Mat(3, 3, CvType.CV_64F);
        // Aproximación: fx, fy ~ width, cx, cy ~ width/2, height/2
        double[] camData = {
                1000, 0, 320,  // fx, 0, cx
                0, 1000, 240,  // 0, fy, cy
                0, 0, 1        // 0, 0, 1
        };
        cameraMatrix.put(0, 0, camData);
        distCoeffs = new MatOfDouble(0, 0, 0, 0, 0); // Asumimos 0 distorsión por ahora
    }

    @Override
    public void run() {
        initOpenCVObjects();
        VideoCapture capture = new VideoCapture(cameraIndex);

        if (!capture.isOpened()) {
            System.err.println("Error: No se pudo abrir la cámara " + cameraIndex);
            return;
        }

        // Leer primer frame para configurar dimensiones en JMonkeyEngine
        if (capture.read(frame)) {
            // Ajustar matriz de cámara aproximada al tamaño real
            double w = frame.width();
            double h = frame.height();
            cameraMatrix.put(0,0, w);   // fx
            cameraMatrix.put(1,1, w);   // fy (asumimos pixeles cuadrados)
            cameraMatrix.put(0,2, w/2); // cx
            cameraMatrix.put(1,2, h/2); // cy

            // Enviar configuración inicial a JME
            if (ARSceneService.getInstance() != null) {
                ARSceneService.getInstance().setCameraParams(cameraMatrix, (int)w, (int)h);
            }
        }

        running = true;

        // --- BUCLE PRINCIPAL ---
        while (running && capture.isOpened()) {
            if (!capture.read(frame)) continue;

            // 1. Enviar imagen de fondo a JME
            if (ARSceneService.getInstance() != null) {
                ARSceneService.getInstance().updateFrame(frame);
            }

            // 2. Detección de Arucos
            Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
            detector.detectMarkers(grayFrame, corners, ids, rejected);

            // 3. Procesar cada marcador encontrado
            if (ids.rows() > 0) {
                // Arreglo para rvec y tvec
                Mat rvec = new Mat();
                Mat tvec = new Mat();

                for (int i = 0; i < ids.rows(); i++) {
                    int id = (int) ids.get(i, 0)[0];

                    // VITAL: SolvePnP calcula la pose 3D del marcador
                    // El tamaño del marcador (0.15) debe ser en metros si tu mundo JME usa metros
                    float markerSize = 1.0f; // 1 unidad de JME

                    // Puntos del marcador en 3D (Sistema de coordenadas local del marcador)
                    MatOfPoint3f objPoints = getMarkerPoints(markerSize);
                    MatOfPoint2f imgPoints = new MatOfPoint2f(corners.get(i));

                    Calib3d.solvePnP(objPoints, imgPoints, cameraMatrix, (MatOfDouble) distCoeffs, rvec, tvec);

                    // 4. Enviar datos a JME
                    if (ARSceneService.getInstance() != null) {
                        double[] t = new double[3];
                        double[] r = new double[3];
                        tvec.get(0, 0, t);
                        rvec.get(0, 0, r);

                        ARSceneService.getInstance().updatePoseData(id, t[0], t[1], t[2], r[0], r[1], r[2]);
                        ARSceneService.getInstance().showModel(true, id);
                    }
                }
            } else {
                // Opcional: Ocultar modelos si no se ve nada (puedes mejorar esto con un timer)
                // Para simplificar, no ocultamos inmediatamente para evitar parpadeo
            }
        }

        capture.release();
    }

    // Define los 4 puntos del cuadrado del marcador en el espacio 3D
    private MatOfPoint3f getMarkerPoints(float size) {
        float s = size / 2.0f;
        return new MatOfPoint3f(
                new Point3(-s, s, 0),  // Top-Left
                new Point3(s, s, 0),   // Top-Right
                new Point3(s, -s, 0),  // Bottom-Right
                new Point3(-s, -s, 0)  // Bottom-Left
        );
    }

    public void stop() {
        running = false;
    }
}