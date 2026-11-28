package view.clinic;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineJoin;

/** A small tooth drawn with shapes. The crown gets the colour of the visit reason. */
public class ToothIcon extends Group {

    private static final String ROOTS = "M4.6 17 C4.4 23 5.4 35 8.4 38.4 C10.8 40 12 31 13.6 26 "
            + "C14.4 23.2 17.6 23.2 18.4 26 C20 31 21.2 40 23.6 38.4 C26.6 35 27.6 23 27.4 17 Z";

    private static final String CROWN = "M16 6 C13.5 3.4 10 2 7 3 C3 4.3 1.9 8.5 2.4 12.5 "
            + "C2.8 15.6 4 18.2 5.6 19 C9 20.6 12.6 18.4 16 19.8 C19.4 18.4 23 20.6 26.4 19 "
            + "C28 18.2 29.2 15.6 29.6 12.5 C30.1 8.5 29 4.3 25 3 C22 2 18.5 3.4 16 6 Z";

    /** The little dots on the roots, as x, y pairs. */
    private static final double[] DOTS = {
        6.4, 22, 8.6, 22.6, 10.8, 22.2, 7.3, 25, 9.6, 25.4, 6.8, 28, 8.6, 28.4, 10.6, 28.2,
        7.6, 31, 9.4, 31.6, 8.3, 34, 9.4, 35.6, 13.2, 22.4, 21.2, 22.2, 23.4, 22.6, 25.4, 22,
        22.6, 25.2, 24.8, 25, 21.6, 28.2, 23.6, 28.4, 25.3, 28, 22.8, 31.4, 24.5, 31, 23.8, 34,
        22.6, 35.6, 18.8, 22.4, 25.8, 25.6, 26, 20.6, 24.3, 35
    };

    private final SVGPath crown = shape(CROWN, "#FFFDF3", 1.7);
    private final Group drawing = new Group();
    private String color = "#FFFDF3";
    private double scale = 1;

    public ToothIcon() {
        drawing.getChildren().add(shape(ROOTS, "#FBF6E6", 1.5)); // roots first, so the crown is on top
        for (int i = 0; i < DOTS.length; i += 2) {
            drawing.getChildren().add(new Circle(DOTS[i], DOTS[i + 1], 0.55, Color.web("#1B1714")));
        }
        drawing.getChildren().add(crown);
        getChildren().add(drawing);
    }

    public ToothIcon(String color, double scale) {
        this();
        setColor(color);
        setScale(scale);
    }

    /** The crown's colour, the colour of the visit reason. */
    public String getColor() { return color; }
    public void setColor(String color) {
        this.color = color;
        crown.setFill(Color.web(color));
    }

    public double getScale() { return scale; }
    public void setScale(double scale) {
        this.scale = scale;
        drawing.setScaleX(scale);
        drawing.setScaleY(scale);
    }


    private static SVGPath shape(String content, String fill, double lineWidth) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(Color.web(fill));
        path.setStroke(Color.web("#1B1714"));
        path.setStrokeWidth(lineWidth);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return path;
    }
}
