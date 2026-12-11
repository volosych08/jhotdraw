/* @(#)SlantedLiner.java
 * Copyright © The authors and contributors of JHotDraw. MIT License.
 */

package org.jhotdraw.draw.liner;

import org.jhotdraw.draw.ConnectionFigure;
import org.jhotdraw.draw.LineConnectionFigure;
import org.jhotdraw.draw.connector.Connector;
import org.jhotdraw.geom.BezierPath;
import org.jhotdraw.geom.Geom;
import org.jhotdraw.xml.DOMInput;
import org.jhotdraw.xml.DOMOutput;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * SlantedLiner.
 *
 *
 * @author Werner Randelshofer
 * @version $Id$
 */
public class SlantedLiner extends AbstractLiner {

    /** Creates a new instance. */
    public SlantedLiner() {
        this(20);
    }

    public SlantedLiner(double slantSize) {
        super(slantSize);
    }

    @Override
    public void lineout(ConnectionFigure figure) {
        BezierPath path = ((LineConnectionFigure) figure).getBezierPath();
        Connector start = figure.getStartConnector();
        Connector end = figure.getEndConnector();
        if (start == null || end == null || path == null) {
            return;
        }

        // Special treatment if the connection connects the same figure
        if (figure.getStartFigure() == figure.getEndFigure()) {
            lineoutStraightSelfConnection(figure, path, start, end);

            // Regular treatment if the connection connects to two different figures
        } else {
            // Ensure path has exactly four nodes
            while (path.size() < 4) {
                path.add(1, new BezierPath.Node(0,0));
            }
            while (path.size() > 4) {
                path.remove(1);
            }
            Point2D.Double sp = start.findStart(figure);
            Point2D.Double ep = end.findEnd(figure);
            Rectangle2D.Double sb = start.getBounds();
            Rectangle2D.Double eb = end.getBounds();
            int soutcode = sb.outcode(sp);
            if (soutcode == 0) {
                if (sp.x <= sb.x) {
                    soutcode = Geom.OUT_LEFT;
                } else if (sp.y <= sb.y) {
                    soutcode = Geom.OUT_TOP;
                } else if (sp.x >= sb.x + sb.width) {
                    soutcode = Geom.OUT_RIGHT;
                } else if (sp.y >= sb.y + sb.height) {
                    soutcode = Geom.OUT_BOTTOM;
                } else {
                    soutcode = Geom.outcode(sb, eb);
                }
            }
            int eoutcode = eb.outcode(ep);
            if (eoutcode == 0) {
                if (ep.x <= eb.x) {
                    eoutcode = Geom.OUT_LEFT;
                } else if (ep.y <= eb.y) {
                    eoutcode = Geom.OUT_TOP;
                } else if (ep.x >= eb.x + eb.width) {
                    eoutcode = Geom.OUT_RIGHT;
                } else if (ep.y >= eb.y + eb.height) {
                    eoutcode = Geom.OUT_BOTTOM;
                } else {
                    eoutcode = Geom.outcode(sb, eb);
                }
            }

            path.get(0).moveTo(sp);
            path.get(path.size() - 1).moveTo(ep);
            path.get(1).moveTo(offset(sp, soutcode, shoulderSize));
            path.get(2).moveTo(offset(ep, eoutcode, shoulderSize));
        }

        // Ensure all path nodes are straight
        for (BezierPath.Node node : path) {
            node.setMask(BezierPath.C0_MASK);
        }


        path.invalidatePath();

    }

    @Override
    public void read(DOMInput in) {
        shoulderSize = in.getAttribute("slant", 20d);
    }

    @Override
    public void write(DOMOutput out) {
        out.addAttribute("slant", shoulderSize);
    }
}
