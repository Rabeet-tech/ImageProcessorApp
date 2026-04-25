package imageapp;

public class ImageProcessor {

    public static ProcessedImage applyGrayscale(ProcessedImage img) {
        Pixel[][] original = img.getPixels();
        Pixel[][] result = new Pixel[img.getHeight()][img.getWidth()];

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                Pixel p = original[y][x];
                int avg = (p.getR() + p.getG() + p.getB()) / 3;
                result[y][x] = new Pixel(avg, avg, avg);
            }
        }
        return new ProcessedImage(result);
    }

    public static ProcessedImage applySepia(ProcessedImage img) {
        Pixel[][] original = img.getPixels();
        Pixel[][] result = new Pixel[img.getHeight()][img.getWidth()];

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                Pixel p = original[y][x];
                int tr = (int) (0.393 * p.getR() + 0.769 * p.getG() + 0.189 * p.getB());
                int tg = (int) (0.349 * p.getR() + 0.686 * p.getG() + 0.168 * p.getB());
                int tb = (int) (0.272 * p.getR() + 0.534 * p.getG() + 0.131 * p.getB());
                result[y][x] = new Pixel(tr, tg, tb);
            }
        }
        return new ProcessedImage(result);
    }

    public static ProcessedImage adjustBrightness(ProcessedImage img, int amount) {
        Pixel[][] original = img.getPixels();
        Pixel[][] result = new Pixel[img.getHeight()][img.getWidth()];

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                Pixel p = original[y][x];
                result[y][x] = new Pixel(p.getR() + amount, p.getG() + amount, p.getB() + amount);
            }
        }
        return new ProcessedImage(result);
    }

    public static ProcessedImage flipHorizontal(ProcessedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        Pixel[][] original = img.getPixels();
        Pixel[][] result = new Pixel[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                result[y][x] = original[y][w - 1 - x];
            }
        }
        return new ProcessedImage(result);
    }

    public static ProcessedImage flipVertical(ProcessedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        Pixel[][] original = img.getPixels();
        Pixel[][] result = new Pixel[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                result[h - 1 - y][x] = original[y][x];
            }
        }
        return new ProcessedImage(result);
    }
}