package imageapp;

import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import java.util.ArrayList;
import java.util.List;

public class ImageEnhancer {
    
    // =========================================================
    // 👤 PORTRAIT MODE (For Faces)
    // Goal: Smooth skin, warm colors, sharp eyes/hair
    // =========================================================
    public static Mat autoEnhance(Mat src) {
        Mat smoothed = new Mat();
        Imgproc.bilateralFilter(src, smoothed, 9, 75, 75);

        Mat hsvImage = new Mat();
        Imgproc.cvtColor(smoothed, hsvImage, Imgproc.COLOR_BGR2HSV);
        List<Mat> hsvChannels = new ArrayList<>();
        Core.split(hsvImage, hsvChannels);
        
        hsvChannels.get(1).convertTo(hsvChannels.get(1), -1, 1.15, 0); 
        Core.merge(hsvChannels, hsvImage);
        
        Mat colorCorrected = new Mat();
        Imgproc.cvtColor(hsvImage, colorCorrected, Imgproc.COLOR_HSV2BGR);

        Mat blurredForSharpening = new Mat();
        Imgproc.GaussianBlur(colorCorrected, blurredForSharpening, new Size(0, 0), 3);
        Mat sharpened = new Mat();
        Core.addWeighted(colorCorrected, 1.5, blurredForSharpening, -0.5, 0, sharpened);

        smoothed.release();
        hsvImage.release();
        for (Mat m : hsvChannels) m.release();
        colorCorrected.release();
        blurredForSharpening.release();

        return sharpened;
    }

    // =========================================================
    // 📝 DOCUMENT / TEXT MODE (Advanced CamScanner Effect)
    // Goal: Fix blurry text, remove shadows, create pure B&W
    // =========================================================
    public static Mat textEnhance(Mat src) {
        // 1. Convert to Grayscale
        Mat gray = new Mat();
        Imgproc.cvtColor(src, gray, Imgproc.COLOR_BGR2GRAY);

        // 2. FORCE SHARPEN: Fix the blur BEFORE thresholding
        // This rips the blurry gray edges apart so they become distinct lines
        Mat blurred = new Mat();
        Imgproc.GaussianBlur(gray, blurred, new Size(0, 0), 3);
        Mat sharpened = new Mat();
        Core.addWeighted(gray, 2.5, blurred, -1.5, 0, sharpened);

        // 3. CLAHE: Fix uneven lighting and shadows on the paper
        org.opencv.imgproc.CLAHE clahe = Imgproc.createCLAHE(3.0, new Size(8, 8));
        Mat claheMat = new Mat();
        clahe.apply(sharpened, claheMat);

        // 4. Adaptive Thresholding: Now tuned for the pre-sharpened image
        // Increased block size (21) and constant (15) to prevent background static
        Mat thresholded = new Mat();
        Imgproc.adaptiveThreshold(claheMat, thresholded, 255, 
            Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, 
            Imgproc.THRESH_BINARY, 21, 15);

        // 5. Convert back to BGR for the Java GUI
        Mat result = new Mat();
        Imgproc.cvtColor(thresholded, result, Imgproc.COLOR_GRAY2BGR);

        // Memory Cleanup
        gray.release();
        blurred.release();
        sharpened.release();
        clahe.collectGarbage();
        claheMat.release();
        thresholded.release();

        return result;
    }
}