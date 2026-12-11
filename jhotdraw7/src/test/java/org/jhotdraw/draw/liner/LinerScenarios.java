package org.jhotdraw.draw.liner;

import org.jhotdraw.draw.LineConnectionFigure;
import org.jhotdraw.draw.RectangleFigure;
import org.jhotdraw.draw.connector.ChopRectangleConnector;
import org.jhotdraw.draw.ConnectionFigure;
import org.jhotdraw.draw.Figure;
import org.jhotdraw.draw.connector.AbstractConnector;
import org.jhotdraw.draw.connector.Connector;
import org.jhotdraw.draw.locator.RelativeLocator;
import org.jhotdraw.geom.BezierPath;

import java.awt.geom.Point2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Test fixture shared by the characterization (golden master) test and its generator.
 * It builds a LineConnectionFigure between two rectangles in many different positions,
 * lets a liner lay out the path and turns the resulting path into a text snapshot.
 */
public final class LinerScenarios {

    private LinerScenarios() {
    }

    /** The three concrete strategies that are tested. */
    public static Map<String, Supplier<Liner>> liners() {
        Map<String, Supplier<Liner>> liners = new LinkedHashMap<>();
        liners.put("Elbow", ElbowLiner::new);
        liners.put("Curved", CurvedLiner::new);
        liners.put("Slanted", SlantedLiner::new);
        liners.put("Elbow(35)", () -> new ElbowLiner(35));
        liners.put("Slanted(8)", () -> new SlantedLiner(8));
        liners.put("Curved(12)", () -> new CurvedLiner(12));
        return liners;
    }

    /** Positions of the end rectangle relative to the start rectangle at (100,100,80,50). */
    public static Map<String, double[]> endPositions() {
        Map<String, double[]> p = new LinkedHashMap<>();
        p.put("right", new double[]{300, 100, 80, 50});
        p.put("left", new double[]{-150, 110, 80, 50});
        p.put("above", new double[]{110, -120, 60, 40});
        p.put("below", new double[]{90, 300, 100, 60});
        p.put("upper-right", new double[]{320, -90, 50, 50});
        p.put("lower-right", new double[]{280, 260, 70, 40});
        p.put("upper-left", new double[]{-100, -80, 60, 60});
        p.put("lower-left", new double[]{-130, 290, 90, 30});
        p.put("aligned-x", new double[]{100, 260, 80, 50});
        p.put("overlapping", new double[]{150, 120, 80, 50});
        return p;
    }

    /** Connection between two different rectangles. */
    public static LineConnectionFigure connect(Liner liner, double[] end) {
        RectangleFigure a = new RectangleFigure(100, 100, 80, 50);
        RectangleFigure b = new RectangleFigure(end[0], end[1], end[2], end[3]);
        LineConnectionFigure cf = new LineConnectionFigure();
        cf.setLiner(liner);
        cf.setStartConnector(new ChopRectangleConnector(a));
        cf.setEndConnector(new ChopRectangleConnector(b));
        cf.lineout();
        return cf;
    }

    /** Connection that starts and ends on the same rectangle (a "self loop"). */
    public static LineConnectionFigure selfLoop(Liner liner, double relStartX, double relStartY,
                                                double relEndX, double relEndY) {
        RectangleFigure a = new RectangleFigure(100, 100, 80, 50);
        LineConnectionFigure cf = new LineConnectionFigure();
        cf.setLiner(liner);
        cf.setStartConnector(pointConnector(a, relStartX, relStartY));
        cf.setEndConnector(pointConnector(a, relEndX, relEndY));
        cf.lineout();
        return cf;
    }

    /**
     * Connector that attaches to a fixed point relative to its owner, but (unlike
     * LocatorConnector) reports the bounds of the owner figure, like the real
     * connectors used in the JHotDraw editors do.
     */
    static Connector pointConnector(Figure owner, double relX, double relY) {
        return new AbstractConnector(owner) {
            private static final long serialVersionUID = 1L;

            private Point2D.Double point() {
                Point2D.Double p = new RelativeLocator(relX, relY).locate(getOwner());
                return new Point2D.Double(p.x, p.y);
            }

            @Override
            public Point2D.Double findStart(ConnectionFigure connection) {
                return point();
            }

            @Override
            public Point2D.Double findEnd(ConnectionFigure connection) {
                return point();
            }
        };
    }

    /** Self-loop variants: {startX, startY, endX, endY} relative to the rectangle. */
    public static Map<String, double[]> selfLoops() {
        Map<String, double[]> s = new LinkedHashMap<>();
        // slightly outside the rectangle, so that each side of the figure is exercised
        s.put("self east->north", new double[]{1.1, 0.5, 0.5, -0.1});
        s.put("self north->west", new double[]{0.5, -0.1, -0.1, 0.5});
        s.put("self west->south", new double[]{-0.1, 0.5, 0.5, 1.1});
        s.put("self south->east", new double[]{0.5, 1.1, 1.1, 0.5});
        s.put("self on-edge", new double[]{1.0, 0.5, 0.5, 0.0});
        s.put("self center->center", new double[]{0.5, 0.5, 0.5, 0.5});
        return s;
    }

    /** Exact text snapshot of every node (mask and all three control points). */
    public static String snapshot(BezierPath path) {
        StringBuilder sb = new StringBuilder();
        sb.append(path.size()).append(" nodes");
        for (BezierPath.Node n : path) {
            sb.append(" | m").append(n.getMask());
            for (int i = 0; i < 3; i++) {
                sb.append(' ').append(n.x[i]).append(',').append(n.y[i]);
            }
        }
        return sb.toString();
    }

    /** All scenarios as "name = snapshot" lines, in a stable order. */
    public static Map<String, String> allSnapshots() {
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, Supplier<Liner>> l : liners().entrySet()) {
            for (Map.Entry<String, double[]> e : endPositions().entrySet()) {
                LineConnectionFigure cf = connect(l.getValue().get(), e.getValue());
                out.put(l.getKey() + " " + e.getKey(), snapshot(cf.getBezierPath()));
            }
            for (Map.Entry<String, double[]> s : selfLoops().entrySet()) {
                double[] r = s.getValue();
                LineConnectionFigure cf = selfLoop(l.getValue().get(), r[0], r[1], r[2], r[3]);
                out.put(l.getKey() + " " + s.getKey(), snapshot(cf.getBezierPath()));
            }
        }
        return out;
    }
}
