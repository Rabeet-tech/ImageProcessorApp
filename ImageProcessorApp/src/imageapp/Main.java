package imageapp;

import org.opencv.core.Core;
import javax.swing.SwingUtilities;

public class Main {
    
    public static void main(String[] args) {
        // Load the OpenCV native library - VITAL FOR DETECTION/ENHANCEMENT
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);

        SwingUtilities.invokeLater(() -> {
            GUI app = new GUI();
            app.setLocationRelativeTo(null);
            app.setVisible(true);
        });
    }
}