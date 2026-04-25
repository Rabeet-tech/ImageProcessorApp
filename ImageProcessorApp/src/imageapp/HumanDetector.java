package imageapp;

import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Size;
import org.opencv.objdetect.CascadeClassifier;

public class HumanDetector {
    // Loaded once to save memory and CPU cycles
    private static final CascadeClassifier faceDetector = 
            new CascadeClassifier("haarcascade_frontalface_default.xml");

    public static boolean detectHuman(Mat image) {
        if (faceDetector.empty()) {
            System.err.println("Error: Haar Cascade XML not found!");
            return false;
        }

        MatOfRect faceDetections = new MatOfRect();
        
        // Tuned to reduce false positives (scaleFactor=1.1, minNeighbors=5, minSize=30x30)
        faceDetector.detectMultiScale(image, faceDetections, 1.1, 5, 0, new Size(30, 30), new Size());
        
        return faceDetections.toArray().length > 0;
    }
}