package view.screen;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import view.clinic.Results;
import view.sidebar.SidebarResult;

/**
 * The whole Results screen: the sidebar on the left, the results on the right.
 * The layout is in /fxml/SetupScreenResults.fxml; this class loads it.
 */
public class SetupScreenResults extends BorderPane {

    // filled in by FXMLLoader from the fx:id attributes in the FXML
    @FXML private SidebarResult sidebar;
    @FXML private Results results;

    public SetupScreenResults() {
        FXMLLoader loader = new FXMLLoader(SetupScreenResults.class.getResource("/fxml/SetupScreenResults.fxml"));
        loader.setRoot(this);       // <fx:root> becomes this BorderPane
        loader.setController(this); // @FXML fields above get filled in
        loader.setClassLoader(SetupScreenResults.class.getClassLoader()); // find our own classes, also in Scene Builder
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load SetupScreenResults.fxml", e);
        }
    }

    public SidebarResult getSidebar() { return sidebar; }
    public Results getResults() { return results; }
}
