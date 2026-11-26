package view.clinic;

import java.io.IOException;

import javafx.beans.DefaultProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import view.sidebar.Sidebar;

/**
 * One room of the clinic plan, as a template with two slots (layout in /fxml/Room.fxml).
 *
 *   <Room title="Dentist">
 *       <side> ...top-right corner: the picture, or the seat while running... </side>
 *       ...anything else goes under the title: fields, stats...
 *   </Room>
 */
@DefaultProperty("content") // children written straight inside <Room> go to getContent()
public class Room extends StackPane {

    @FXML private Label title;
    @FXML private VBox slot;
    @FXML private StackPane side;

    private String name = "";

    public Room() {
        FXMLLoader loader = new FXMLLoader(Room.class.getResource("/fxml/Room.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load Room.fxml", e);
        }
    }

    /** title="Dentist" in FXML: shown in capitals with spaced letters, D E N T I S T. */
    public String getTitle() { return name; }
    public void setTitle(String name) {
        this.name = name;
        title.setText(Sidebar.spaced(name.toUpperCase()));
    }

    /** The slot under the title. */
    public ObservableList<Node> getContent() { return slot.getChildren(); }

    /** The corner (top right unless sideAlignment says otherwise): <side>...</side> in FXML. */
    public Node getSide() { return side.getChildren().isEmpty() ? null : side.getChildren().get(0); }
    public void setSide(Node node) { side.getChildren().setAll(node); }

    /** Which corner the side sits in: sideAlignment="TOP_LEFT" in FXML. TOP_RIGHT if not set. */
    public Pos getSideAlignment() { return StackPane.getAlignment(side); }
    public void setSideAlignment(Pos position) { StackPane.setAlignment(side, position); }
}
