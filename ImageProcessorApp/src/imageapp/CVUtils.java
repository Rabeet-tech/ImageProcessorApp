package imageapp;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

public class CVUtils {
    public static Mat bufferedImageToMat(BufferedImage bi) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            // Switched to PNG for lossless memory transfer
            ImageIO.write(bi, "png", baos);
            return Imgcodecs.imdecode(new MatOfByte(baos.toByteArray()), Imgcodecs.IMREAD_UNCHANGED);
        } catch (IOException e) {
            System.err.println("Failed to convert BufferedImage to Mat: " + e.getMessage());
            return new Mat();
        }
    }

    // Returning Optional forces the caller to handle potential nulls gracefullys
    public static Optional<BufferedImage> matToBufferedImage(Mat mat) {
        try {
            MatOfByte mob = new MatOfByte();
            Imgcodecs.imencode(".png", mat, mob);
            return Optional.of(ImageIO.read(new ByteArrayInputStream(mob.toArray())));
        } catch (IOException e) {
            System.err.println("Failed to convert Mat to BufferedImage: " + e.getMessage());
            return Optional.empty();
        }
    }
}