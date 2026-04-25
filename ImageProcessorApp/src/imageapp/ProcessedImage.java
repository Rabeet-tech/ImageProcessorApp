package imageapp;

import java.awt.image.BufferedImage;

public class ProcessedImage {
    private Pixel[][] pixels;
    private int width;
    private int height;

    // Convert from BufferedImage to 2D Pixel array
    public ProcessedImage(BufferedImage image) {
        this.width = image.getWidth();
        this.height = image.getHeight();
        this.pixels = new Pixel[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                pixels[y][x] = new Pixel(r, g, b);
            }
        }
    }

    // Direct initialization
    public ProcessedImage(Pixel[][] pixels) {
        this.pixels = pixels;
        this.height = pixels.length;
        this.width = pixels[0].length;
    }

    // Convert back to BufferedImage to display in GUI or save
    public BufferedImage toBufferedImage() {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = pixels[y][x];
                int rgb = (p.getR() << 16) | (p.getG() << 8) | p.getB();
                image.setRGB(x, y, rgb);
            }
        }
        return image;
    }

    public Pixel[][] getPixels() { return pixels; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getTotalPixels() { return width * height; }

    public double getAverageBrightness() {
        long totalBrightness = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Pixel p = pixels[y][x];
                totalBrightness += (p.getR() + p.getG() + p.getB()) / 3;
            }
        }
        return (double) totalBrightness / getTotalPixels();
    }
}