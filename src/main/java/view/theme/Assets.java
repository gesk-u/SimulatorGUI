package view.theme;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.text.Font;

public class Assets {

    /** Every picture is loaded once and then reused. */
    private static final Map<String, Image> IMAGES = new HashMap<>();

    /** Puts a thin space between letters, because JavaFX CSS has no letter-spacing: "DENTIST" -> "D E N T I S T". */
    public static String spaced(String text) {
        return String.join(" ", text.split(""));
    }

    public static Image image(String path) {
        return IMAGES.computeIfAbsent(path, Assets::loadImage);
    }

    private static Image loadImage(String path) {
        InputStream stream = Assets.class.getResourceAsStream(path);

        if (stream == null) {
            throw new IllegalArgumentException("Image not found: " + path);
        }

        return new Image(stream);
    }

    public static void loadFonts() {
        loadFont("/fonts/OldStandard-Regular.ttf");
        loadFont("/fonts/OldStandard-Bold.ttf");
        loadFont("/fonts/CourierPrime-Regular.ttf");
        loadFont("/fonts/CourierPrime-Bold.ttf");

    }

    public static void loadFont(String path) {
        InputStream stream = Assets.class.getResourceAsStream(path);
        if (stream == null) {
            throw new IllegalArgumentException("Image not found: " + path);
        }

        Font font = Font.loadFont(stream, 18);
        if (font == null) {
            throw new IllegalArgumentException("Not a valid font: " + path);
        }

         System.out.println(font.getFamily());

    }
}