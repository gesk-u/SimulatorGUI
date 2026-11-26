package view.frame;

import static view.frame.FrameSprite.*;

import java.util.List;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import view.theme.Assets;

/**
 * The printed page around the clinic: the vine and the little creatures.
 * The clinic plan sits inside it at 106, 104, and the drawings lie on top of the plan,
 * because a few of them creep over the walls.
 *
 * Use one frame for Set up and Running, and swap only the plan with setPlan(...).
 */
public class IllustratedFrame extends Pane {

    public static final double WIDTH = 964;
    public static final double HEIGHT = 812;

    private static final double PLAN_X = 106;
    private static final double PLAN_Y = 104;
    private static final double PLAN_WIDTH = 752;

    /** Back to front: the first one is drawn first, so later ones lie on top of it. */
    private static final List<FrameSprite> DRAW_ORDER = List.of(
            STAR_1, STAR_2, STAR_3, STAR_4, STAR_5, STAR_6,
            SPARKLE_1, SPARKLE_2, SPARKLE_3, SPARKLE_4, SPARKLE_5,
            MOTH_TOP, MOTH_BOTTOM, GUIDE, DEVIL_HAMMER, SAW, DENTIST_TOP, WORM, KNIGHT,
            SNAIL, LILY, MIRROR, DRILL, FORCEPS, PICK, DENTIST_BOTTOM, BLOB, MOON);

    /** Holds the clinic plan. */
    private final Pane planLayer = new Pane();

    /** Holds the drawings. Clicks go through it to the fields under it. */
    private final Pane artLayer = new Pane();

    public IllustratedFrame() {
        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);

        // the vine around the page
        ImageView vine = new ImageView(Assets.image("/images/frame/a_vine0.png"));
        vine.setFitWidth(WIDTH);
        vine.setFitHeight(HEIGHT);
        artLayer.getChildren().add(vine);

        // pose 0 of every creature
        for (FrameSprite sprite : DRAW_ORDER) {
            artLayer.getChildren().add(still(sprite));
        }

        artLayer.setMouseTransparent(true);

        // the plan first, the drawings on top of it
        getChildren().addAll(planLayer, artLayer);
    }

    /** The clinic plan inside the frame, or null if there is none yet. */
    public Region getPlan() {
        return planLayer.getChildren().isEmpty() ? null : (Region) planLayer.getChildren().get(0);
    }

    /**
     * Puts a clinic plan inside the frame, replacing the one that was there.
     * With getPlan() this is a "plan" property, so FXML can nest it: <IllustratedFrame><plan>...</plan></IllustratedFrame>
     */
    public void setPlan(Region plan) {
        plan.setPrefWidth(PLAN_WIDTH);
        plan.setMinWidth(PLAN_WIDTH);
        plan.setMaxWidth(PLAN_WIDTH);
        plan.relocate(PLAN_X, PLAN_Y);
        planLayer.getChildren().setAll(plan);
    }

    /** One creature, showing its first pose. */
    private static Node still(FrameSprite sprite) {
        ImageView view = new ImageView(Assets.image("/images/frame/" + sprite.file));

        // the file is a row of poses at double size; show only the first one
        view.setViewport(new Rectangle2D(0, 0, sprite.width * 2, sprite.height * 2));
        view.setFitWidth(sprite.width);
        view.setFitHeight(sprite.height);
        view.setSmooth(true);

        view.relocate(sprite.x, sprite.y);
        return view;
    }
}
