package view.frame;

import static view.frame.FrameSprite.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;
import view.theme.Assets;

/**
 * The printed page around the clinic: the vine and the little creatures.
 * The clinic plan sits inside it at 106, 104, and the drawings lie on top of the plan,
 * because a few of them creep over the walls.
 *
 * Use one frame for Set up and Running, and swap only the plan with setPlan(...).
 *
 * The frame can follow a simulation:
 *   wake()                         at Start: the creatures wake one by one, ink runs along the vine
 *   patientEntered(), patientPaid() the moon hops, coins fly up
 *   setWaiting(n)                  more patients waiting = everything moves faster
 *   settle()                       at the end: slow down, stop on pose 0, look like before Start
 */
public class IllustratedFrame extends Pane {

    public static final double WIDTH = 964;
    public static final double HEIGHT = 812;

    private static final double PLAN_X = 106;
    private static final double PLAN_Y = 104;
    private static final double PLAN_WIDTH = 752;

    private static final Color INK = Color.web("#1B1714");

    /** Back to front: the first one is drawn first, so later ones lie on top of it. */
    private static final List<FrameSprite> DRAW_ORDER = List.of(
            STAR_1, STAR_2, STAR_3, STAR_4, STAR_5, STAR_6,
            SPARKLE_1, SPARKLE_2, SPARKLE_3, SPARKLE_4, SPARKLE_5,
            MOTH_TOP, MOTH_BOTTOM, GUIDE, DEVIL_HAMMER, SAW, DENTIST_TOP, WORM, KNIGHT,
            SNAIL, LILY, MIRROR, DRILL, FORCEPS, PICK, DENTIST_BOTTOM, BLOB, MOON);

    /** Flipbook speed by how many patients are waiting: 0, 1, 2, 3, 4 or more. */
    private static final double[] RATE_BY_WAITING = {0.65, 0.9, 1.2, 1.5, 1.8};

    /** Coins: where they start, their size and the number of poses in a_coin.png. */
    private static final double[][] COIN_START = {{868, 600}, {884, 606}, {902, 602}, {874, 612}, {920, 610}};
    private static final double COIN_W = 19, COIN_H = 18;
    private static final int COIN_POSES = 4;

    /** Holds the clinic plan. */
    private final Pane planLayer = new Pane();

    /** Holds the drawings. Clicks go through it to the fields under it. */
    private final Pane artLayer = new Pane();

    private final Map<FrameSprite, Flipbook> flipbooks = new EnumMap<>(FrameSprite.class);

    // the vine: three whole pictures, shown in turn as 0, 1, 0, 2
    private final Image[] vineImages = new Image[3];
    private final ImageView vine;
    private final Timeline vineLoop;

    // ink running along the vine at Start
    private final SVGPath ink = new SVGPath();
    private Timeline inkRun;

    // shoots that grow and shrink while running
    private final List<SVGPath> shoots = new ArrayList<>();
    private final List<Timeline> shootLoops = new ArrayList<>();

    // the moon hops when a patient enters, coins fly when one pays
    private final List<ImageView> coins = new ArrayList<>();
    private Timeline hop;
    private Timeline coinBurst;

    private boolean animated = true;
    private boolean awake;

    public IllustratedFrame() {
        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);

        // the vine around the page
        for (int i = 0; i < vineImages.length; i++) {
            vineImages[i] = Assets.image("/images/frame/a_vine" + i + ".png");
        }
        vine = new ImageView(vineImages[0]);
        vine.setFitWidth(WIDTH);
        vine.setFitHeight(HEIGHT);
        artLayer.getChildren().add(vine);
        vineLoop = new Timeline(
                new KeyFrame(Duration.seconds(0.0), e -> vine.setImage(vineImages[0])),
                new KeyFrame(Duration.seconds(0.5), e -> vine.setImage(vineImages[1])),
                new KeyFrame(Duration.seconds(1.0), e -> vine.setImage(vineImages[0])),
                new KeyFrame(Duration.seconds(1.5), e -> vine.setImage(vineImages[2])),
                new KeyFrame(Duration.seconds(2.0)));
        vineLoop.setCycleCount(Animation.INDEFINITE);

        // the ink and the shoots lie on the vine, under the creatures
        buildInk();
        buildShoots();

        // pose 0 of every creature
        for (FrameSprite sprite : DRAW_ORDER) {
            Flipbook book = new Flipbook(sprite);
            flipbooks.put(sprite, book);
            artLayer.getChildren().add(book.getView());
        }

        // the coins lie on top of everything, hidden until a patient pays
        Image coinSheet = Assets.image("/images/frame/a_coin.png");
        for (double[] start : COIN_START) {
            ImageView coin = new ImageView(coinSheet);
            coin.setViewport(new Rectangle2D(0, 0, COIN_W * 2, COIN_H * 2));
            coin.setFitWidth(COIN_W);
            coin.setFitHeight(COIN_H);
            coin.relocate(start[0], start[1]);
            coin.setVisible(false);
            coins.add(coin);
            artLayer.getChildren().add(coin);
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

    // ------------------------------------------------------------------ following the simulation

    /** Turns all the frame animation on or off. Off: the frame stays still. */
    public void setAnimated(boolean animated) {
        this.animated = animated;
        if (!animated) {
            reset();
        }
    }

    public boolean isAnimated() {
        return animated;
    }

    /** Start of a run: every creature twitches and starts playing, one after another; ink runs along the vine. */
    public void wake() {
        reset();
        if (!animated) {
            return;
        }
        awake = true;

        // number i in wake order (FrameSprite order) starts after 0.3 + 0.085 * i seconds
        for (FrameSprite sprite : FrameSprite.values()) {
            Flipbook book = flipbooks.get(sprite);
            book.setRate(RATE_BY_WAITING[0]);
            book.wake(0.3 + 0.085 * sprite.ordinal());
        }

        vineLoop.playFromStart();
        inkRun.playFromStart();
        for (Timeline loop : shootLoops) {
            loop.playFromStart();
        }
    }

    /** A patient came in: the grinning moon hops up 3, 5, 2 px and back. */
    public void patientEntered() {
        if (!awake || (hop != null && hop.getStatus() == Animation.Status.RUNNING)) {
            return;
        }
        ImageView moon = flipbooks.get(MOON).getView();
        hop = new Timeline(
                new KeyFrame(Duration.seconds(0.0), e -> moon.setTranslateY(-3)),
                new KeyFrame(Duration.seconds(0.2), e -> moon.setTranslateY(-5)),
                new KeyFrame(Duration.seconds(0.4), e -> moon.setTranslateY(-2)),
                new KeyFrame(Duration.seconds(0.6), e -> moon.setTranslateY(0)),
                new KeyFrame(Duration.seconds(0.8)));
        hop.play();
    }

    /** A patient paid and left: five coins fly up about 80 px in the right margin. */
    public void patientPaid() {
        if (!awake || (coinBurst != null && coinBurst.getStatus() == Animation.Status.RUNNING)) {
            return;
        }
        coinBurst = new Timeline();
        for (int i = 0; i < coins.size(); i++) {
            ImageView coin = coins.get(i);
            double start = i * 0.06;                  // a little after each other
            double rise = 70 + (i % 3) * 8;           // not all the same height
            coinBurst.getKeyFrames().addAll(
                    new KeyFrame(Duration.seconds(start), e -> coin.setVisible(true),
                            new KeyValue(coin.translateYProperty(), 0),
                            new KeyValue(coin.opacityProperty(), 1)),
                    new KeyFrame(Duration.seconds(start + 0.75),
                            new KeyValue(coin.opacityProperty(), 1)),
                    new KeyFrame(Duration.seconds(start + 0.95),
                            new KeyValue(coin.translateYProperty(), -rise, Interpolator.EASE_OUT),
                            new KeyValue(coin.opacityProperty(), 0)));
            // the coins spin: a new pose every 0.1 s, no smoothing
            for (int step = 0; step * 0.1 < 0.95; step++) {
                int pose = (step + i) % COIN_POSES;
                coinBurst.getKeyFrames().add(new KeyFrame(Duration.seconds(start + step * 0.1),
                        e -> coin.setViewport(new Rectangle2D(pose * COIN_W * 2, 0, COIN_W * 2, COIN_H * 2))));
            }
        }
        coinBurst.setOnFinished(e -> hideCoins());
        coinBurst.play();
    }

    /** How many patients wait in all the queues together: more waiting, faster creatures. */
    public void setWaiting(int waiting) {
        double rate = RATE_BY_WAITING[Math.max(0, Math.min(waiting, RATE_BY_WAITING.length - 1))];
        for (Flipbook book : flipbooks.values()) {
            book.setRate(rate);
        }
    }

    /** End of the run: slow down, finish the current round, stop on pose 0. Then it looks like before Start. */
    public void settle() {
        awake = false;
        for (Flipbook book : flipbooks.values()) {
            book.settle();
        }
        stopExtras();
    }

    /** Everything still at once, exactly like before Start. */
    private void reset() {
        awake = false;
        for (Flipbook book : flipbooks.values()) {
            book.stop();
        }
        stopExtras();
    }

    /** Stops the vine, ink, shoots, hop and coins, and puts them back where they were. */
    private void stopExtras() {
        vineLoop.stop();
        vine.setImage(vineImages[0]);

        inkRun.stop();
        ink.setOpacity(0);

        for (int i = 0; i < shoots.size(); i++) {
            shootLoops.get(i).stop();
            SVGPath shoot = shoots.get(i);
            shoot.setStrokeDashOffset(shoot.getStrokeDashArray().get(0));
        }

        if (hop != null) {
            hop.stop();
        }
        flipbooks.get(MOON).getView().setTranslateY(0);

        if (coinBurst != null) {
            coinBurst.stop();
        }
        hideCoins();
    }

    private void hideCoins() {
        for (ImageView coin : coins) {
            coin.setVisible(false);
            coin.setTranslateY(0);
            coin.setOpacity(1);
        }
    }

    // ------------------------------------------------------------------ vine ink and shoots

    /** Ink that runs once along the whole vine (about 2.5 s), then dries away. */
    private void buildInk() {
        String path = readText("/images/frame/vine-path.txt").trim();
        double length = pathLength(path);
        styleStroke(ink, path, 2.0, length);
        ink.setOpacity(0);
        artLayer.getChildren().add(ink);

        inkRun = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(ink.strokeDashOffsetProperty(), length),
                        new KeyValue(ink.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(2.5),
                        new KeyValue(ink.strokeDashOffsetProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(ink.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(3.3),
                        new KeyValue(ink.opacityProperty(), 0, Interpolator.EASE_IN)));
    }

    /** Little curls on the vine: each grows, stays a moment and shrinks (about 7 s), then rests. */
    private void buildShoots() {
        Random random = new Random(7);   // fixed seed: the same rhythm every run
        for (String line : readText("/images/frame/vine-shoots.txt").split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            SVGPath shoot = new SVGPath();
            double length = pathLength(line.trim());
            styleStroke(shoot, line.trim(), 1.6, length);
            shoots.add(shoot);
            artLayer.getChildren().add(shoot);

            double rest = 2 + random.nextDouble() * 6;
            Timeline loop = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(shoot.strokeDashOffsetProperty(), length)),
                    new KeyFrame(Duration.seconds(2.5), new KeyValue(shoot.strokeDashOffsetProperty(), 0, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.seconds(4.5), new KeyValue(shoot.strokeDashOffsetProperty(), 0)),
                    new KeyFrame(Duration.seconds(7.0), new KeyValue(shoot.strokeDashOffsetProperty(), length, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.seconds(7.0 + rest)));
            loop.setCycleCount(Animation.INDEFINITE);
            loop.setDelay(Duration.seconds(1.0 + random.nextDouble() * 6));   // not all at once
            shootLoops.add(loop);
        }
    }

    /** An ink line along an SVG path, hidden: one dash as long as the path, moved by strokeDashOffset. */
    private static void styleStroke(SVGPath shape, String content, double width, double length) {
        shape.setContent(content);
        shape.setFill(null);
        shape.setStroke(INK);
        shape.setStrokeWidth(width);
        shape.setStrokeLineCap(StrokeLineCap.BUTT);
        shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
        shape.getStrokeDashArray().setAll(length, length);
        shape.setStrokeDashOffset(length);
    }

    /** Length of a path made only of M, L and Z with straight lines (as in vine-path.txt). */
    private static double pathLength(String path) {
        Matcher m = Pattern.compile("-?\\d+(?:\\.\\d+)?").matcher(path);
        List<Double> numbers = new ArrayList<>();
        while (m.find()) {
            numbers.add(Double.parseDouble(m.group()));
        }
        double length = 0;
        for (int i = 2; i + 1 < numbers.size(); i += 2) {
            length += Math.hypot(numbers.get(i) - numbers.get(i - 2), numbers.get(i + 1) - numbers.get(i - 1));
        }
        if (path.trim().endsWith("Z") && numbers.size() >= 4) {
            int last = numbers.size() - 2;
            length += Math.hypot(numbers.get(0) - numbers.get(last), numbers.get(1) - numbers.get(last + 1));
        }
        return length;
    }

    private static String readText(String path) {
        try (InputStream stream = IllustratedFrame.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalArgumentException("File not found: " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }
}
