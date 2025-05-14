package entite;


import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.CvType;

public class TestOpenCV {
    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME); // Charge la bibliothèque native
    }

    public static void main(String[] args) {
        System.out.println("Version d'OpenCV : " + Core.getVersionString());
        Mat matrice = new Mat(3, 3, CvType.CV_32F);
        System.out.println("Matrice créée : " + matrice.dump());
    }
}