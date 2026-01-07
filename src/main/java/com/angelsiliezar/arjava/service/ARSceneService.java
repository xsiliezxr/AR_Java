package com.angelsiliezar.arjava.service;

import com.angelsiliezar.arjava.model.PoseData;

import com.angelsiliezar.arjava.util.ImageUtil;
import com.jme3.anim.AnimComposer;
import com.jme3.app.SimpleApplication;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.*;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.*;
import com.jme3.scene.shape.Quad;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.plugins.AWTLoader;
import com.jme3.util.BufferUtils;
import org.opencv.calib3d.Calib3d;
import org.opencv.core.CvType;
import org.opencv.core.Mat;

import java.awt.image.BufferedImage;
import java.util.*;

public class ARSceneService extends SimpleApplication {

    // --- SINGLETON ---
    private static ARSceneService instance;

    public static ARSceneService getInstance() {
        return instance;
    }

    // --- VARIABLES ---
    private Geometry videoPlane;
    private final AWTLoader loader = new AWTLoader();
    private Mat cameraMatrix;
    private int height, width;
    private boolean cameraConfigured = false;

    // Almacén de modelos y sus poses
    private final Map<Integer, Spatial> models = new HashMap<>();
    private final Map<Spatial, PoseData> modelsPose = new HashMap<>();

    // Lógica del "Lápiz Mágico"
    private final int MAX_TRAIL = 100;
    private final float INTERVAL_REMOVE = 0.05f;
    private List<Vector3f> pencilPoints = new ArrayList<>();
    private Geometry pencil;
    private float lastTime = 0f;

    // Matriz de conversión de coordenadas (OpenCV -> JMonkeyEngine)
    private final Matrix3f convertion = new Quaternion()
            .fromAngleAxis(FastMath.PI, Vector3f.UNIT_X)
            .toRotationMatrix();

    // --- INICIALIZACIÓN ---

    public ARSceneService() {
        // Constructor vacío requerido para iniciar el hilo de JME independientemente
    }

    @Override
    public void simpleInitApp() {
        instance = this; // Registrar instancia

        // Configuración básica (sin cámara aún)
        flyCam.setEnabled(false);
        setDisplayStatView(false);
        setDisplayFps(false);

        // Iluminación
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White);
        rootNode.addLight(ambient);

        DirectionalLight sun = new DirectionalLight();
        sun.setColor(ColorRGBA.White);
        sun.setDirection(new Vector3f(-1f, -1f, -1f).normalizeLocal());
        rootNode.addLight(sun);

        // Inicializar Lápiz
        pencil = new Geometry("MagicPenTrail", new Mesh());
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Magenta);
        pencil.setMaterial(mat);
        rootNode.attachChild(pencil);
    }

    /**
     * Este método se debe llamar DESPUÉS de que OpenCV inicie la cámara
     * y sepamos las dimensiones reales del video.
     */
    public void setCameraParams(Mat cameraMatrix, int width, int height) {
        this.cameraMatrix = cameraMatrix;
        this.width = width;
        this.height = height;
        this.cameraConfigured = true;

        // Ejecutar en el hilo de renderizado
        enqueue(() -> {
            // 1. Crear Matriz de Proyección
            if (cam != null) {
                Matrix4f projMatrix = createProyectionMatrix(cameraMatrix, 0.01f, 100f);
                cam.setProjectionMatrix(projMatrix);
            }

            // 2. Configurar el plano de fondo (Video)
            setupSimpleCamera();

            // Si ya existía un plano anterior (re-size), lo quitamos
            if (videoPlane != null) {
                rootNode.detachChild(videoPlane);
            }
            setupBackground();
        });
    }

    // --- MÉTODOS PÚBLICOS (API para el Controlador) ---

    public void addTracking(String path, int id) {
        enqueue(() -> {
            Spatial model = loadModel(path);
            if (model != null) {
                models.put(id, model);
                modelsPose.put(model, new PoseData());
            }
        });
    }

    public void updateFrame(Mat frame) {
        if (!cameraConfigured || frame == null) return;

        enqueue(() -> {
            if (videoPlane != null) {
                // USAMOS TU NUEVA CLASE IMAGEUTILS AQUÍ
                BufferedImage img = ImageUtil.matToBufferedImage(frame);

                if (img != null) {
                    Image imgJME = loader.load(img, true);
                    Texture2D tex = new Texture2D(imgJME);
                    Material mat = videoPlane.getMaterial();
                    mat.clearParam("Color"); // Limpiar color base si existe
                    mat.setTexture("ColorMap", tex);
                }
            }
        });
    }

    /**
     * Actualiza los datos matemáticos de posición (sin renderizar aún).
     * Esto lo llama el hilo de OpenCV.
     */
    public void updatePoseData(int id, double tx, double ty, double tz, double rx, double ry, double rz) {
        Spatial model = models.get(id);
        if (model != null) {
            PoseData data = modelsPose.get(model);
            if (data != null) {
                data.tx = tx;
                data.ty = ty;
                data.tz = tz;
                data.rx = rx;
                data.ry = ry;
                data.rz = rz;
            }
        }
    }

    public void showModel(boolean show, int id) {
        enqueue(() -> {
            Spatial model = models.get(id);
            if (model != null) {
                model.setCullHint(show ? Spatial.CullHint.Never : Spatial.CullHint.Always);

                if (show) {
                    updateModelPose(model);
                    // Lógica específica para el ID 49 (Lápiz)
                    if (id == 49) {
                        PoseData data = modelsPose.get(model);
                        if (data != null) {
                            updatePositionPencil(data);
                        }
                    }
                }
            }
        });
    }

    // --- LÓGICA INTERNA PRIVADA ---

    @Override
    public void simpleUpdate(float tpf) {
        // Reducción de la cola del lápiz con el tiempo
        if (!pencilPoints.isEmpty()) {
            lastTime += tpf;
            if (lastTime > INTERVAL_REMOVE) {
                pencilPoints.remove(0);
                lastTime = 0f;
                updateMesh();
            }
        }
    }

    private void updateModelPose(Spatial model) {
        if (model.getCullHint() == Spatial.CullHint.Always) return;

        PoseData data = modelsPose.get(model);
        if (data == null) return;

        // Traslación
        float jmeX = (float) data.tx;
        float jmeY = (float) -data.ty;
        float jmeZ = (float) -data.tz;
        model.setLocalTranslation(jmeX, jmeY, jmeZ);

        // Rotación (Rodrigues -> Matrix3f -> Quaternion implícito)
        Mat rvec = new Mat(3, 1, CvType.CV_64F);
        rvec.put(0, 0, data.rx);
        rvec.put(1, 0, data.ry);
        rvec.put(2, 0, data.rz);

        Mat rotationMatrix = new Mat();
        Calib3d.Rodrigues(rvec, rotationMatrix);

        double[] rotMatData = new double[9];
        rotationMatrix.get(0, 0, rotMatData);

        Matrix3f opencvRot = new Matrix3f(
                (float) rotMatData[0], (float) rotMatData[1], (float) rotMatData[2],
                (float) rotMatData[3], (float) rotMatData[4], (float) rotMatData[5],
                (float) rotMatData[6], (float) rotMatData[7], (float) rotMatData[8]
        );

        Matrix3f jmeRot = convertion.mult(opencvRot);
        model.setLocalRotation(jmeRot);
        model.rotate(FastMath.HALF_PI, 0, 0); // Ajuste final de eje Y/Z
    }

    private void updatePositionPencil(PoseData data) {
        float x = (float) data.tx;
        float y = (float) -data.ty;
        float z = (float) -data.tz;
        pencilPoints.add(new Vector3f(x, y, z));

        if (pencilPoints.size() > MAX_TRAIL) {
            pencilPoints.remove(0);
        }
        updateMesh();
    }

    private void updateMesh() {
        Mesh mesh = buildLineMesh(pencilPoints);
        pencil.setMesh(mesh);
    }

    private Mesh buildLineMesh(List<Vector3f> points) {
        if (points.size() < 2) return new Mesh();

        Mesh mesh = new Mesh();
        mesh.setMode(Mesh.Mode.LineStrip);

        Vector3f[] vertices = points.toArray(new Vector3f[0]);
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));

        int[] indexes = new int[vertices.length];
        for (int i = 0; i < indexes.length; i++) indexes[i] = i;
        mesh.setBuffer(VertexBuffer.Type.Index, 1, indexes);

        mesh.updateBound();
        mesh.updateCounts();
        return mesh;
    }

    private void setupSimpleCamera() {
        cam.setLocation(Vector3f.ZERO);
        cam.lookAt(new Vector3f(0, 0, -1), Vector3f.UNIT_Y);
        // Color transparente para debugging, aunque el videoPlane lo tapará
        viewPort.setBackgroundColor(new ColorRGBA(0.2f, 0.2f, 0.2f, 1f));
    }

    private void setupBackground() {
        float z = -5f;
        float top = cam.getFrustumTop();
        float bottom = cam.getFrustumBottom();
        float left = cam.getFrustumLeft();
        float right = cam.getFrustumRight();

        Quad quad = new Quad(right - left, top - bottom);
        videoPlane = new Geometry("VideoPlane", quad);

        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        videoPlane.setMaterial(mat);
        videoPlane.setLocalTranslation(left, -bottom / 3.1f, z);
        videoPlane.setQueueBucket(RenderQueue.Bucket.Sky);

        rootNode.attachChild(videoPlane);
    }

    private Spatial loadModel(String path) {
        Spatial model = assetManager.loadModel(path);

        // Lógica específica para animaciones (Ej: Godzilla)
        if (path.contains("Godzilla")) {
            // Intenta buscar el nodo animado
            Node godNode = (Node) model;
            Spatial godRig = godNode.getChild("GLTF_created_0");

            // Validación para evitar NullPointer
            if (godRig != null) {
                AnimComposer composer = godRig.getControl(AnimComposer.class);
                if (composer != null) {
                    // Listar animaciones disponibles si no sabes el nombre exacto
                    // System.out.println("Animaciones: " + composer.getAnimClips());
                    composer.setCurrentAction("All Animations_root");
                }
                fixModelMaterials(godRig);
            }
        }

        model.setCullHint(Spatial.CullHint.Never);
        rootNode.attachChild(model);
        return model;
    }

    private void fixModelMaterials(Spatial model) {
        model.depthFirstTraversal(new SceneGraphVisitorAdapter() {
            @Override
            public void visit(Geometry geom) {
                Material currentMat = geom.getMaterial();
                if (currentMat == null || currentMat.getMaterialDef() == null) return;

                String matDefName = currentMat.getMaterialDef().getName();
                if (matDefName != null && matDefName.contains("Unshaded")) {
                    Material lightingMat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
                    lightingMat.setBoolean("UseMaterialColors", true);
                    lightingMat.setColor("Diffuse", ColorRGBA.White);
                    lightingMat.setColor("Ambient", ColorRGBA.White);
                    lightingMat.setColor("Specular", ColorRGBA.White);
                    lightingMat.setFloat("Shininess", 32f);
                    geom.setMaterial(lightingMat);
                }
            }
        });
    }

    private Matrix4f createProyectionMatrix(Mat cameraMatrix, float near, float far) {
        double fx = cameraMatrix.get(0, 0)[0];
        double fy = cameraMatrix.get(1, 1)[0];
        double cx = cameraMatrix.get(0, 2)[0];
        double cy = cameraMatrix.get(1, 2)[0];

        float f_x = (float) (2.0 * fx / width);
        float f_y = (float) (2.0 * fy / height);
        float c_x = (float) (1.0 - 2.0 * cx / width);
        float c_y = (float) (2.0 * cy / height - 1.0f);

        Matrix4f projMatrix = new Matrix4f();
        projMatrix.set(0, 0, f_x);
        projMatrix.set(1, 1, f_y);
        projMatrix.set(0, 2, c_x);
        projMatrix.set(1, 2, c_y);
        projMatrix.set(2, 2, -(far + near) / (far - near));
        projMatrix.set(2, 3, -2 * far * near / (far - near));
        projMatrix.set(3, 2, -1.0f);
        projMatrix.set(3, 3, 0.0f);

        return projMatrix;
    }
}