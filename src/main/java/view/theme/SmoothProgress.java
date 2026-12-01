package view.theme;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;

/**
 * Moves a ProgressBar to a new value with a short animation instead of jumping.
 *
 *   SmoothProgress.animateTo(bar, 0.75);   // glides from where it is now to 75 %
 *   SmoothProgress.set(bar, 0);            // jumps at once (for a reset)
 *
 * A new value while the bar is still moving stops the old animation and
 * continues from where the bar is, so fast updates stay smooth.
 * Call it on the JavaFX thread (the controller already uses Platform.runLater).
 */
public final class SmoothProgress {

    /** How long one move takes. Shorter = snappier, longer = softer. */
    private static final Duration DURATION = Duration.millis(300);

    /** Where the running animation of a bar is kept (in the bar's own properties map). */
    private static final String KEY = "smoothProgress.timeline";

    private SmoothProgress() { }

    public static void animateTo(ProgressBar bar, double target) {
        stop(bar);
        Timeline timeline = new Timeline(new KeyFrame(DURATION,
                new KeyValue(bar.progressProperty(), clamp(target), Interpolator.EASE_OUT)));
        bar.getProperties().put(KEY, timeline);
        timeline.play();
    }

    public static void set(ProgressBar bar, double value) {
        stop(bar);
        bar.setProgress(clamp(value));
    }

    private static void stop(ProgressBar bar) {
        Object running = bar.getProperties().remove(KEY);
        if (running instanceof Timeline) {
            ((Timeline) running).stop();
        }
    }

    private static double clamp(double v) {
        return Math.min(1.0, Math.max(0.0, v));
    }
}
