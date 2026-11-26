package view.clinic;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import view.sidebar.Sidebar;
import view.theme.Assets;

/**
 * What the clinic plan looks like in every scene: walls, rooms with their names and pictures,
 * the corridor and the entrance. ClinicPlanSetup and the Running plan extend it and fill the rooms.
 *
 *   row 0:  X-ray room | Dentist | Hygienist
 *   row 1:  corridor (all 3 columns)
 *   row 2:  Entrance   | Reception (2 columns)
 */
public abstract class ClinicPlan extends GridPane {

    // The rooms start with only their name and picture. Subclasses add the rest.
    protected final VBox xray = room("X-RAY ROOM", "xray.png");
    protected final VBox dentist = room("DENTIST", "mirror.png");
    protected final VBox hygienist = room("HYGIENIST", "brush.png");
    protected final VBox reception = room("RECEPTION", "bell.png");
    protected final VBox corridor = new VBox();

    protected ClinicPlan() {
        getStyleClass().add("plan");

        // 3 equal columns
        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 3);
            getColumnConstraints().add(column);
        }

        xray.getStyleClass().add("room-top");
        dentist.getStyleClass().add("room-top");
        hygienist.getStyleClass().addAll("room-top", "room-top-last"); // the outer wall is on its right
        reception.getStyleClass().add("reception");
        corridor.getStyleClass().add("corridor");

        add(xray, 0, 0);
        add(dentist, 1, 0);
        add(hygienist, 2, 0);
        add(corridor, 0, 1, 3, 1);   // column 0, row 1, 3 columns wide
        add(entrance(), 0, 2);
        add(reception, 1, 2, 2, 1);  // column 1, row 2, 2 columns wide
    }

    /** A room with its name on the left and its small picture on the right. */
    private static VBox room(String name, String picture) {
        Label title = new Label(Sidebar.spaced(name));
        title.getStyleClass().add("room-title");

        ImageView image = new ImageView(Assets.image("/images/rooms/" + picture));
        image.setFitWidth(50);
        image.setFitHeight(50);
        image.setTranslateY(-12); // sits a little higher, as in the design

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox header = new HBox(title, space, image);
        header.setAlignment(Pos.TOP_LEFT);

        VBox room = new VBox(header);
        room.getStyleClass().add("room");
        return room;
    }

    private static VBox entrance() {
        Label label = new Label("Entrance");
        label.getStyleClass().add("entrance-label");

        VBox entrance = new VBox(label);
        entrance.getStyleClass().add("entrance");
        return entrance;
    }

    /** The corridor, where the route lines (Set up) or the walking patients (Running) go. */
    public VBox getCorridor() {
        return corridor;
    }
}
