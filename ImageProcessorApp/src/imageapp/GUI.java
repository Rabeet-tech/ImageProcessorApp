package imageapp;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Optional;

public class GUI extends JFrame {
    private ProcessedImage baseImg;      
    private ProcessedImage currentImg;   
    private ImagePanel imagePanel;       
    private JLabel metaDataLabel;
    
    private int brightnessOffset = 0;    

    public GUI() {
        setTitle("OOP Image Processor & Enhancer");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        metaDataLabel = new JLabel("Metadata: No image loaded", SwingConstants.CENTER);
        metaDataLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(metaDataLabel, BorderLayout.NORTH);

        // High-quality rendering panel
        imagePanel = new ImagePanel();
        add(imagePanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Setup Buttons
        JButton btnLoad = new JButton("Load Image");
        JButton btnSmartEnhance = new JButton("✨ Smart Enhance");
        JButton btnTextEnhance = new JButton("📝 Clear Text");
        JButton btnGray = new JButton("Grayscale");
        JButton btnSepia = new JButton("Sepia");
        JButton btnBrightUp = new JButton("Brightness +20");
        JButton btnBrightDown = new JButton("Brightness -20");
        JButton btnReset = new JButton("Reset Image"); 
        JButton btnSave = new JButton("Save Image");

        controlPanel.add(btnLoad);
        controlPanel.add(btnSmartEnhance);
        controlPanel.add(btnTextEnhance);
        controlPanel.add(btnGray);
        controlPanel.add(btnSepia);
        controlPanel.add(btnBrightUp);
        controlPanel.add(btnBrightDown);
        controlPanel.add(btnReset);
        controlPanel.add(btnSave);

        add(controlPanel, BorderLayout.SOUTH);

        // Button Actions
        btnLoad.addActionListener(e -> loadImage());
        btnSave.addActionListener(e -> saveImage());
        
        btnGray.addActionListener(e -> {
            if (baseImg != null) updateImage(ImageProcessor.applyGrayscale(baseImg));
        });
        btnSepia.addActionListener(e -> {
            if (baseImg != null) updateImage(ImageProcessor.applySepia(baseImg));
        });
        
        btnBrightUp.addActionListener(e -> {
            if (baseImg != null) {
                brightnessOffset += 20;
                updateImage(ImageProcessor.adjustBrightness(baseImg, brightnessOffset));
            }
        });
        btnBrightDown.addActionListener(e -> {
            if (baseImg != null) {
                brightnessOffset -= 20;
                updateImage(ImageProcessor.adjustBrightness(baseImg, brightnessOffset));
            }
        });
        
        btnReset.addActionListener(e -> {
            if (baseImg != null) {
                brightnessOffset = 0;
                updateImage(baseImg);
            }
        });

        btnSmartEnhance.addActionListener(e -> applySmartEnhance());
        
        // NEW TEXT ENHANCER ACTION
        btnTextEnhance.addActionListener(e -> {
            if (baseImg == null) {
                JOptionPane.showMessageDialog(this, "Please load an image first!");
                return;
            }

            org.opencv.core.Mat cvImage = CVUtils.bufferedImageToMat(baseImg.toBufferedImage());
            org.opencv.core.Mat textCvImg = ImageEnhancer.textEnhance(cvImage);
            
            Optional<BufferedImage> textBi = CVUtils.matToBufferedImage(textCvImg);
            if (textBi.isPresent()) {
                baseImg = new ProcessedImage(textBi.get());
                brightnessOffset = 0;
                updateImage(baseImg);
                JOptionPane.showMessageDialog(this, "Document enhanced! Blur and shadows removed.");
            }
            
            cvImage.release();
            textCvImg.release();
        });
    }

    private void loadImage() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                BufferedImage rawImage = ImageIO.read(file);
                
                // MEMORY SAVER: PRE-SCALE MASSIVE IMAGES
                int safeMaxDimension = 1200; 
                if (rawImage.getWidth() > safeMaxDimension || rawImage.getHeight() > safeMaxDimension) {
                    double scale = Math.min((double) safeMaxDimension / rawImage.getWidth(), 
                                            (double) safeMaxDimension / rawImage.getHeight());
                    int safeW = (int) (rawImage.getWidth() * scale);
                    int safeH = (int) (rawImage.getHeight() * scale);
                    
                    BufferedImage resizedImage = new BufferedImage(safeW, safeH, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2d = resizedImage.createGraphics();
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2d.drawImage(rawImage, 0, 0, safeW, safeH, null);
                    g2d.dispose();
                    
                    rawImage = resizedImage; 
                }
                
                // Sanitize the image color space to standard ARGB
                BufferedImage standardBi = new BufferedImage(rawImage.getWidth(), rawImage.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = standardBi.createGraphics();
                g2d.drawImage(rawImage, 0, 0, null);
                g2d.dispose();

                baseImg = new ProcessedImage(standardBi);
                brightnessOffset = 0; 
                updateImage(baseImg);
            } catch (OutOfMemoryError e) {
                JOptionPane.showMessageDialog(this, "Image is too large for your computer's memory! Try a smaller image.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage());
            }
        }
    }

    private void saveImage() {
        if (currentImg == null) return;
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                ImageIO.write(currentImg.toBufferedImage(), "png", new File(file.getAbsolutePath() + ".png"));
                JOptionPane.showMessageDialog(this, "Image saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving image!");
            }
        }
    }

    private void applySmartEnhance() {
        if (baseImg == null) {
            JOptionPane.showMessageDialog(this, "Please load an image first!");
            return;
        }

        org.opencv.core.Mat cvImage = CVUtils.bufferedImageToMat(baseImg.toBufferedImage());

        // THE FACE-ONLY ROUTER
        if (HumanDetector.detectHuman(cvImage)) {
            JOptionPane.showMessageDialog(this, "Portrait detected! Applying beauty and skin enhancement.");
            org.opencv.core.Mat enhancedCvImg = ImageEnhancer.autoEnhance(cvImage);
            
            Optional<BufferedImage> enhancedBi = CVUtils.matToBufferedImage(enhancedCvImg);
            if (enhancedBi.isPresent()) {
                baseImg = new ProcessedImage(enhancedBi.get()); 
                brightnessOffset = 0;
                updateImage(baseImg);
            }
            enhancedCvImg.release();
        } else {
            // No face found, politely remind user about the Text Button
            JOptionPane.showMessageDialog(this, "No face detected. Enhancement skipped.\n\nTip: If this is a document, use the '📝 Clear Text' button below!");
        }
        
        cvImage.release(); 
    }

    private void updateImage(ProcessedImage newImg) {
        if (newImg == null) return;
        currentImg = newImg;
        
        imagePanel.setImage(currentImg.toBufferedImage());

        String meta = String.format("Width: %d | Height: %d | Total Pixels: %d | Avg Brightness: %.2f",
                currentImg.getWidth(), currentImg.getHeight(), currentImg.getTotalPixels(), currentImg.getAverageBrightness());
        metaDataLabel.setText(meta);
    }

    // =========================================================
    // CUSTOM IMAGE PANEL CLASS
    // Bypasses Swing's buggy ImageIcon for professional rendering
    // =========================================================
    class ImagePanel extends JPanel {
        private BufferedImage image;

        public void setImage(BufferedImage img) {
            this.image = img;
            repaint(); 
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image != null) {
                Graphics2D g2d = (Graphics2D) g;

                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int panelW = getWidth();
                int panelH = getHeight();
                int imgW = image.getWidth();
                int imgH = image.getHeight();

                double scale = Math.min((double) panelW / imgW, (double) panelH / imgH);
                if (scale > 1.0) scale = 1.0; 

                int drawW = (int) (imgW * scale);
                int drawH = (int) (imgH * scale);
                
                int x = (panelW - drawW) / 2;
                int y = (panelH - drawH) / 2;

                g2d.drawImage(image, x, y, drawW, drawH, null);
            }
        }
    }
}