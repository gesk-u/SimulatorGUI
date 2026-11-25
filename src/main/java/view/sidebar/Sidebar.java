package view.sidebar;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The shared look of every sidebar: dark background, the title at the top,
 * and helpers for sections. SetupSidebar, RunningSidebar and ResultsSidebar extend it.
 */
public class Sidebar extends VBox {

    public Sidebar() {
        super(22); // space between the parts of the sidebar
        getStyleClass().add("side");

        Label title = new Label(spaced("DENTAL CLINIC") + "\n" + spaced("SIMULATOR"));
        title.getStyleClass().add("side-title");
        title.setMaxWidth(Double.MAX_VALUE); // full width, so the text can be centred
        getChildren().add(title);
    }

    /** A part of the sidebar with a thin line above it and a small heading. */
    protected static VBox section(String heading, Node content) {
        Label title = new Label(spaced(heading));
        title.getStyleClass().add("section-title");

        VBox section = new VBox(10, title, content);
        section.getStyleClass().add("side-section");
        return section;
    }

    /** Empty space that pushes everything after it to the bottom. */
    protected static Region spacer() {
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    /** Puts a thin space between letters, because JavaFX CSS has no letter-spacing. */
    public static String spaced(String text) {
        return String.join(" ", text.split(""));
    }
}
