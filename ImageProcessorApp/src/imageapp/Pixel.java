package imageapp;

public class Pixel {
    private int r, g, b;

    public Pixel(int r, int g, int b) {
        this.r = clamp(r);
        this.g = clamp(g);
        this.b = clamp(b);
    }

    public static int clamp(int val) {
        return Math.max(0, Math.min(255, val));
    }

    public int getR() { return r; }
    public void setR(int r) { this.r = clamp(r); }

    public int getG() { return g; }
    public void setG(int g) { this.g = clamp(g); }

    public int getB() { return b; }
    public void setB(int b) { this.b = clamp(b); }
}