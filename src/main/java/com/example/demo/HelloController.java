package com.example.demo;

import com.example.demo.db.DatabaseManager;
import com.example.demo.model.ImageRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class HelloController {

    @FXML
    private ImageView loadedImage;

    @FXML
    private TextField tagInputField;

    @FXML
    private StackPane imageContainer;

    @FXML
    private Button rotateButton;

    @FXML
    private Button grayscaleButton;

    @FXML
    private Button sepiaButton;

    @FXML
    private Button invertButton;

    @FXML
    private Button mirrorButton;

    @FXML
    private Button sobelButton;

    @FXML
    private Button encryptButton;

    @FXML
    private Button decryptButton;

    @FXML
    private Button resetButton;

    private File currentImageFile;
    private Image originalImage;
    private Image currentEditedImage;
    private boolean currentEncrypted = false;

    private final Path saveFolder = Paths.get("saved_images");
    private final ObjectMapper objectMapper = new ObjectMapper();

    @FXML
    public void initialize() {
        try {
            if (!Files.exists(saveFolder)) {
                Files.createDirectories(saveFolder);
            }

            DatabaseManager.initializeDatabase();
        } catch (IOException | SQLException e) {
            showAlert("Erreur", "Impossible d'initialiser l'application : " + e.getMessage());
        }

        loadedImage.setPreserveRatio(true);
        loadedImage.fitWidthProperty().bind(imageContainer.widthProperty().subtract(60));
        loadedImage.fitHeightProperty().bind(imageContainer.heightProperty().subtract(60));
        loadedImage.setSmooth(true);
        loadedImage.setCache(true);

        setEditButtonsDisabled(true);
    }

    private void setEditButtonsDisabled(boolean disabled) {
        rotateButton.setDisable(disabled);
        grayscaleButton.setDisable(disabled);
        sepiaButton.setDisable(disabled);
        invertButton.setDisable(disabled);
        mirrorButton.setDisable(disabled);
        sobelButton.setDisable(disabled);
        encryptButton.setDisable(disabled);
        decryptButton.setDisable(disabled);
        resetButton.setDisable(disabled);
    }

    @FXML
    public void handleLoadImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.bmp")
        );

        File resourcesFolder = new File("src/main/resources");
        if (resourcesFolder.exists() && resourcesFolder.isDirectory()) {
            chooser.setInitialDirectory(resourcesFolder);
        }

        File file = chooser.showOpenDialog(imageContainer.getScene().getWindow());

        if (file != null) {
            currentImageFile = file;

            Image image = new Image(file.toURI().toString());
            originalImage = image;
            currentEditedImage = image;
            currentEncrypted = false;

            showCurrentImage();
            setEditButtonsDisabled(false);
        }
    }

    private void showCurrentImage() {
        loadedImage.setRotate(0);
        loadedImage.setScaleX(1);
        loadedImage.setScaleY(1);
        loadedImage.setImage(currentEditedImage);
    }

    @FXML
    public void handleRotateImage() {
        if (!hasImage()) return;
        currentEditedImage = rotate90(currentEditedImage);
        showCurrentImage();
    }

    @FXML
    public void handleMirrorImage() {
        if (!hasImage()) return;
        currentEditedImage = mirrorHorizontal(currentEditedImage);
        showCurrentImage();
    }

    @FXML
    public void handleResetImage() {
        if (originalImage == null) {
            showAlert("Erreur", "Aucune image à réinitialiser.");
            return;
        }

        currentEditedImage = originalImage;
        currentEncrypted = false;
        showCurrentImage();
    }

    @FXML
    public void handleGrayscale() {
        if (!hasImage()) return;

        Image input = currentEditedImage;
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();

        WritableImage output = new WritableImage(w, h);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                double g = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0;
                writer.setColor(x, y, Color.color(g, g, g, c.getOpacity()));
            }
        }

        currentEditedImage = output;
        showCurrentImage();
    }

    @FXML
    public void handleSepia() {
        if (!hasImage()) return;

        Image input = currentEditedImage;
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();

        WritableImage output = new WritableImage(w, h);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);

                double r = c.getRed();
                double g = c.getGreen();
                double b = c.getBlue();

                double nr = Math.min(1.0, 0.393 * r + 0.769 * g + 0.189 * b);
                double ng = Math.min(1.0, 0.349 * r + 0.686 * g + 0.168 * b);
                double nb = Math.min(1.0, 0.272 * r + 0.534 * g + 0.131 * b);

                writer.setColor(x, y, Color.color(nr, ng, nb, c.getOpacity()));
            }
        }

        currentEditedImage = output;
        showCurrentImage();
    }

    @FXML
    public void handleInvert() {
        if (!hasImage()) return;

        Image input = currentEditedImage;
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();

        WritableImage output = new WritableImage(w, h);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                writer.setColor(
                        x,
                        y,
                        Color.color(1 - c.getRed(), 1 - c.getGreen(), 1 - c.getBlue(), c.getOpacity())
                );
            }
        }

        currentEditedImage = output;
        showCurrentImage();
    }

    @FXML
    public void handleSobel() {
        if (!hasImage()) return;

        Image input = currentEditedImage;
        int width = (int) input.getWidth();
        int height = (int) input.getHeight();

        WritableImage output = new WritableImage(width, height);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        int[][] gx = {
                {-1, 0, 1},
                {-2, 0, 2},
                {-1, 0, 1}
        };

        int[][] gy = {
                {-1, -2, -1},
                {0, 0, 0},
                {1, 2, 1}
        };

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double sumX = 0;
                double sumY = 0;

                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        Color c = reader.getColor(x + kx, y + ky);
                        double gray = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0;

                        sumX += gray * gx[ky + 1][kx + 1];
                        sumY += gray * gy[ky + 1][kx + 1];
                    }
                }

                double magnitude = Math.min(1.0, Math.sqrt(sumX * sumX + sumY * sumY));
                writer.setColor(x, y, Color.color(magnitude, magnitude, magnitude, 1.0));
            }
        }

        currentEditedImage = output;
        showCurrentImage();
    }

    @FXML
    public void handleEncrypt() {
        if (!hasImage()) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Cryptage");
        dialog.setHeaderText("Crypter l'image");
        dialog.setContentText("Mot de passe :");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(password -> {
            if (password.isBlank()) {
                showAlert("Erreur", "Le mot de passe est vide.");
                return;
            }

            currentEditedImage = scrambleImage(currentEditedImage, password);
            currentEncrypted = true;
            showCurrentImage();
            showAlert("Succès", "Image cryptée.");
        });
    }

    @FXML
    public void handleDecrypt() {
        if (!hasImage()) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Décryptage");
        dialog.setHeaderText("Décrypter l'image");
        dialog.setContentText("Mot de passe :");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(password -> {
            if (password.isBlank()) {
                showAlert("Erreur", "Le mot de passe est vide.");
                return;
            }

            currentEditedImage = descrambleImage(currentEditedImage, password);
            currentEncrypted = false;
            showCurrentImage();
            showAlert("Succès", "Image décryptée.");
        });
    }

    private Image rotate90(Image input) {
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();

        WritableImage output = new WritableImage(h, w);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                writer.setColor(h - 1 - y, x, reader.getColor(x, y));
            }
        }

        return output;
    }

    private Image mirrorHorizontal(Image input) {
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();

        WritableImage output = new WritableImage(w, h);
        PixelReader reader = input.getPixelReader();
        PixelWriter writer = output.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                writer.setColor(w - 1 - x, y, reader.getColor(x, y));
            }
        }

        return output;
    }

    private Image scrambleImage(Image input, String password) {
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();
        int n = w * h;

        PixelReader reader = input.getPixelReader();
        WritableImage output = new WritableImage(w, h);
        PixelWriter writer = output.getPixelWriter();

        int[] pixels = new int[n];
        int[] perm = buildPermutation(n, password);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                pixels[y * w + x] = reader.getArgb(x, y);
            }
        }

        int[] mixed = new int[n];
        for (int i = 0; i < n; i++) {
            mixed[perm[i]] = pixels[i];
        }

        for (int i = 0; i < n; i++) {
            writer.setArgb(i % w, i / w, mixed[i]);
        }

        return output;
    }

    private Image descrambleImage(Image input, String password) {
        int w = (int) input.getWidth();
        int h = (int) input.getHeight();
        int n = w * h;

        PixelReader reader = input.getPixelReader();
        WritableImage output = new WritableImage(w, h);
        PixelWriter writer = output.getPixelWriter();

        int[] pixels = new int[n];
        int[] perm = buildPermutation(n, password);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                pixels[y * w + x] = reader.getArgb(x, y);
            }
        }

        int[] restored = new int[n];
        for (int i = 0; i < n; i++) {
            restored[i] = pixels[perm[i]];
        }

        for (int i = 0; i < n; i++) {
            writer.setArgb(i % w, i / w, restored[i]);
        }

        return output;
    }

    private int[] buildPermutation(int n, String password) {
        int[] perm = new int[n];
        for (int i = 0; i < n; i++) {
            perm[i] = i;
        }

        Random random = new Random(buildSeed(password));

        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);

            int temp = perm[i];
            perm[i] = perm[j];
            perm[j] = temp;
        }

        return perm;
    }

    private long buildSeed(String password) {
        long seed = 1125899906842597L;

        for (int i = 0; i < password.length(); i++) {
            seed = 31 * seed + password.charAt(i);
        }

        return seed;
    }

    @FXML
    public void handleSaveWithTag() {
        if (!hasImage()) {
            showAlert("Erreur", "Aucune image chargée.");
            return;
        }

        String tag = tagInputField.getText().trim();

        if (tag.isEmpty()) {
            showAlert("Erreur", "Entrez un tag.");
            return;
        }

        try {
            String safeTag = tag.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path imagePath = saveFolder.resolve(safeTag + ".png");

            ImageIO.write(SwingFXUtils.fromFXImage(currentEditedImage, null), "png", imagePath.toFile());

            Map<String, Object> metadata = new LinkedHashMap<>();
            metadata.put("tag", tag);
            metadata.put("imagePath", imagePath.toAbsolutePath().toString());
            metadata.put("encrypted", currentEncrypted);
            metadata.put("sourceFileName", currentImageFile != null ? currentImageFile.getName() : "");
            metadata.put("savedAt", LocalDateTime.now().toString());

            String metadataJson = objectMapper.writeValueAsString(metadata);

            DatabaseManager.saveOrUpdateImageTag(tag, imagePath.toAbsolutePath().toString(), metadataJson);

            showAlert("Succès", "Image enregistrée dans la base.");
        } catch (IOException | SQLException e) {
            showAlert("Erreur", "Impossible de sauvegarder : " + e.getMessage());
        }
    }

    @FXML
    public void handleSearchImage() {
        String tag = tagInputField.getText().trim();

        if (tag.isEmpty()) {
            showAlert("Erreur", "Entrez un tag.");
            return;
        }

        try {
            ImageRecord record = DatabaseManager.findImageByTag(tag);

            if (record == null) {
                showAlert("Recherche", "Aucune image trouvée.");
                return;
            }

            File file = new File(record.getImagePath());

            if (!file.exists()) {
                showAlert("Erreur", "Image introuvable sur le disque.");
                return;
            }

            Image img = new Image(file.toURI().toString());
            currentImageFile = file;
            originalImage = img;
            currentEditedImage = img;

            Map<String, Object> metadata = objectMapper.readValue(record.getMetadataJson(), Map.class);
            Object encryptedValue = metadata.get("encrypted");
            currentEncrypted = encryptedValue instanceof Boolean && (Boolean) encryptedValue;

            showCurrentImage();
            setEditButtonsDisabled(false);
        } catch (IOException | SQLException e) {
            showAlert("Erreur", "Impossible de rechercher : " + e.getMessage());
        }
    }

    private boolean hasImage() {
        if (currentEditedImage == null) {
            showAlert("Erreur", "Aucune image chargée.");
            return false;
        }
        return true;
    }

    private void showAlert(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }
}