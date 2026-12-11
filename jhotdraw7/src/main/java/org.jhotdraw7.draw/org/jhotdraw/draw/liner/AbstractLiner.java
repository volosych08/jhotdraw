/* @(#)AbstractLiner.java
 * Copyright © The authors and contributors of JHotDraw. MIT License.
 */

package org.jhotdraw.draw.liner;

import org.jhotdraw.draw.ConnectionFigure;
import org.jhotdraw.draw.connector.Connector;
import org.jhotdraw.draw.handle.Handle;
import org.jhotdraw.geom.BezierPath;
import org.jhotdraw.geom.Geom;
import org.jhotdraw.xml.DOMInput;
import org.jhotdraw.xml.DOMOutput;
import org.jhotdraw.xml.DOMStorable;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.Collection;
import java.util.Collections;

/**
 * Base class for the concrete {@link Liner} strategies.
 * <p>
 * Holds the code that {@link ElbowLiner}, {@link CurvedLiner} and
 * {@link SlantedLiner} used to duplicate: the shoulder size, the default
 * implementations of {@code createHandles}, {@code clone}, {@code read} and
 * {@code write}, the computation of an offset point, and the lay-out of a
 * straight self connection.
 */
public abstract class AbstractLiner implements Liner, DOMStorable {

    /** Length of the straight piece that leaves (or enters) a figure. */
    protected double shoulderSize;

    protected AbstractLiner(double shoulderSize) {
        this.shoulderSize = shoulderSize;
    }

    @Override
    public Collection<Handle> createHandles(BezierPath path) {
        return Collections.emptyList();
    }

    /**
     * Returns the point that lies {@code distance} away from {@code p} in the
     * direction of {@code outcode}. If the outcode contains more than one
     * direction, right wins over left, and left wins over bottom. Any other
     * outcode (top or none) moves the point upwards.
     */
    protected static Point2D.Double offset(
            Point2D.Double p, int outcode, double distance) {
        if ((outcode & Geom.OUT_RIGHT) != 0) {
            return new Point2D.Double(p.x + distance, p.y);
        } else if ((outcode & Geom.OUT_LEFT) != 0) {
            return new Point2D.Double(p.x - distance, p.y);
        } else if ((outcode & Geom.OUT_BOTTOM) != 0) {
            return new Point2D.Double(p.x, p.y + distance);
        } else {
            return new Point2D.Double(p.x, p.y - distance);
        }
    }

    /**
     * Lays out a connection that starts and ends at the same figure with
     * five straight nodes. Used by {@link ElbowLiner} and {@link SlantedLiner}.
     */
    protected void lineoutStraightSelfConnection(ConnectionFigure figure, BezierPath path,
                                                 Connector start, Connector end) {
        // Ensure path has exactly five nodes
        while (path.size() < 5) {
            path.add(1, new BezierPath.Node(0, 0));
        }
        while (path.size() > 5) {
            path.remove(1);
        }
        Point2D.Double sp = start.findStart(figure);
        Point2D.Double ep = end.findEnd(figure);
        Rectangle2D.Double sb = start.getBounds();
        Rectangle2D.Double eb = end.getBounds();
        int soutcode = sb.outcode(sp);
        if (soutcode == 0) {
            soutcode = Geom.outcode(sb, eb);
        }
        int eoutcode;

        path.get(0).moveTo(sp);
        path.get(path.size() - 1).moveTo(ep);

        switch (soutcode) {
            case Geom.OUT_TOP : eoutcode = Geom.OUT_LEFT; break;
            case Geom.OUT_RIGHT : eoutcode = Geom.OUT_TOP; break;
            case Geom.OUT_BOTTOM : eoutcode = Geom.OUT_RIGHT; break;
            case Geom.OUT_LEFT : eoutcode = Geom.OUT_BOTTOM; break;
            default :
                eoutcode = Geom.OUT_TOP;
                soutcode = Geom.OUT_RIGHT;
                break;
        }
        path.get(1).moveTo(offset(sp, soutcode, shoulderSize));
        path.get(3).moveTo(offset(ep, eoutcode, shoulderSize));

        switch (soutcode) {
            case Geom.OUT_RIGHT :
            case Geom.OUT_LEFT :
                path.get(2).moveTo(path.get(1).x[0], path.get(3).y[0]);
                break;
            case Geom.OUT_TOP :
            case Geom.OUT_BOTTOM :
            default :
                // NOTE: x and y look swapped here. This is existing behaviour and
                // is kept on purpose: a refactoring must not change behaviour.
                path.get(2).moveTo(path.get(1).y[0], path.get(3).x[0]);
                break;
        }
    }

    /** Liners without settings have nothing to read. */
    @Override
    public void read(DOMInput in) {
    }

    /** Liners without settings have nothing to write. */
    @Override
    public void write(DOMOutput out) {
    }

    @Override
    public Liner clone() {
        try {
            return (Liner) super.clone();
        } catch (CloneNotSupportedException ex) {
            InternalError error = new InternalError(ex.getMessage());
            error.initCause(ex);
            throw error;
        }
    }
}
