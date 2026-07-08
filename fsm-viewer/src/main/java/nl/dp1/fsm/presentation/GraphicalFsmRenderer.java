package nl.dp1.fsm.presentation;

import nl.dp1.fsm.model.*;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GraphicalFsmRenderer implements IFsmRenderer {

    @Override
    public String render(StateMachine fsm) {
        SwingUtilities.invokeLater(() -> openWindow("FSM — " + fsm.getName(), new FsmDiagramPanel(fsm)));
        return "";
    }

    @Override
    public String render(IFsmElement element) {
        String text = new ConsoleTextRenderer().render(element);
        SwingUtilities.invokeLater(() -> {
            JTextArea area = new JTextArea(text);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            openWindow("FSM Element", new JScrollPane(area));
        });
        return "";
    }

    private static void openWindow(String title, JComponent content) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(content instanceof JScrollPane ? content : new JScrollPane(content));
        frame.setPreferredSize(new Dimension(1050, 750));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ── Diagram panel ─────────────────────────────────────────────────────────

    private static final class FsmDiagramPanel extends JPanel implements IFsmVisitor {

        private static final int MARGIN      = 30;
        private static final int LEAF_W      = 155;
        private static final int LEAF_H      = 55;
        private static final int CIRCLE_SIZE = 44;
        private static final int H_GAP       = 35;
        private static final int COMP_PAD    = 22;
        private static final int COMP_HEADER = 30;

        private static final Color BG_COMPOUND = new Color(220, 233, 255);
        private static final Color BG_SIMPLE   = new Color(250, 252, 255);
        private static final Color BORDER_COMP = new Color(70, 110, 200);
        private static final Color LABEL_COMP  = new Color(50,  90, 180);
        private static final Color ARROW_COL   = new Color(60,  60,  60);
        private static final Color LABEL_TRANS = new Color(30,  30, 160);

        private final StateMachine          fsm;
        private final Map<String, Rectangle> bounds = new LinkedHashMap<>();
        private final Map<String, Dimension> dims   = new LinkedHashMap<>();
        private Graphics2D g2;

        FsmDiagramPanel(StateMachine fsm) {
            this.fsm = fsm;
            setBackground(Color.WHITE);
            computeLayout();
        }

        // ── Layout ───────────────────────────────────────────────────────────

        private void computeLayout() {
            fsm.getTopLevelStates().forEach(this::computeSize);

            int x = MARGIN;
            for (State s : fsm.getTopLevelStates()) {
                assignPositions(s, x, MARGIN);
                x += dims.get(s.getId()).width + H_GAP;
            }

            int maxX = MARGIN, maxY = MARGIN;
            for (Rectangle r : bounds.values()) {
                maxX = Math.max(maxX, r.x + r.width);
                maxY = Math.max(maxY, r.y + r.height);
            }
            setPreferredSize(new Dimension(maxX + MARGIN, maxY + MARGIN + 40));
        }

        private Dimension computeSize(State state) {
            Dimension d;
            if (state instanceof CompoundState cs && !cs.getChildren().isEmpty()) {
                int totalW = 0, maxH = 0;
                for (State child : cs.getChildren()) {
                    Dimension cd = computeSize(child);
                    totalW += cd.width + H_GAP;
                    maxH = Math.max(maxH, cd.height);
                }
                totalW -= H_GAP;
                d = new Dimension(
                    Math.max(totalW + 2 * COMP_PAD, LEAF_W),
                    maxH + COMP_HEADER + 2 * COMP_PAD
                );
            } else if (state instanceof InitialState || state instanceof FinalState) {
                d = new Dimension(CIRCLE_SIZE, CIRCLE_SIZE);
            } else {
                d = new Dimension(LEAF_W, LEAF_H);
            }
            dims.put(state.getId(), d);
            return d;
        }

        private void assignPositions(State state, int x, int y) {
            Dimension d = dims.get(state.getId());
            bounds.put(state.getId(), new Rectangle(x, y, d.width, d.height));
            if (state instanceof CompoundState cs) {
                int cx = x + COMP_PAD;
                int cy = y + COMP_HEADER + COMP_PAD;
                for (State child : cs.getChildren()) {
                    assignPositions(child, cx, cy);
                    cx += dims.get(child.getId()).width + H_GAP;
                }
            }
        }

        // ── Painting ─────────────────────────────────────────────────────────

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            try {
                fsm.getTopLevelStates().forEach(s -> s.accept(this));
                fsm.getAllTransitions().forEach(t -> t.accept(this));
            } finally {
                g2.dispose();
            }
        }

        // ── IFsmVisitor — drawing ─────────────────────────────────────────────

        @Override
        public void visit(InitialState state) {
            Rectangle r = bounds.get(state.getId());
            int cx = r.x + r.width / 2, cy = r.y + r.height / 2, rad = 16;
            g2.setColor(Color.BLACK);
            g2.fillOval(cx - rad, cy - rad, rad * 2, rad * 2);
        }

        @Override
        public void visit(SimpleState state) {
            Rectangle r = bounds.get(state.getId());
            g2.setColor(BG_SIMPLE);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            drawCenteredLabel(state.getName(), r, Font.PLAIN, 12, Color.BLACK);
            drawStateActions(state, r);
        }

        @Override
        public void visit(CompoundState state) {
            Rectangle r = bounds.get(state.getId());
            g2.setColor(BG_COMPOUND);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g2.setColor(BORDER_COMP);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g2.setColor(new Color(180, 205, 245));
            g2.drawLine(r.x + 1, r.y + COMP_HEADER, r.x + r.width - 1, r.y + COMP_HEADER);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(LABEL_COMP);
            g2.drawString(state.getName(), r.x + 9, r.y + COMP_HEADER - 9);
            // children drawn via visitor
            state.getChildren().forEach(c -> c.accept(this));
        }

        @Override
        public void visit(FinalState state) {
            Rectangle r = bounds.get(state.getId());
            int cx = r.x + r.width / 2, cy = r.y + r.height / 2;
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 20, cy - 20, 40, 40);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(cx - 20, cy - 20, 40, 40);
            g2.fillOval(cx - 13, cy - 13, 26, 26);
        }

        @Override
        public void visit(Transition t) {
            Rectangle src = bounds.get(t.getSource().getId());
            Rectangle dst = bounds.get(t.getTarget().getId());
            if (src == null || dst == null) return;

            g2.setColor(ARROW_COL);
            g2.setStroke(new BasicStroke(1.5f));

            if (t.isSelfTransition()) {
                drawSelfLoop(src);
            } else {
                Point p1 = edgePoint(src, center(dst));
                Point p2 = edgePoint(dst, center(src));
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                drawArrowHead(p1, p2);
                drawTransitionLabel(t, p1, p2);
            }
        }

        // ── Drawing helpers ───────────────────────────────────────────────────

        private void drawSelfLoop(Rectangle r) {
            int cx = r.x + r.width / 2;
            int top = r.y;
            g2.draw(new Arc2D.Double(cx - 22, top - 30, 44, 44, 0, 190, Arc2D.OPEN));
            drawArrowHead(new Point(cx - 22, top + 2), new Point(cx, top));
        }

        private void drawTransitionLabel(Transition t, Point p1, Point p2) {
            String label = buildLabel(t);
            if (label.isEmpty()) return;
            Font font = new Font("SansSerif", Font.PLAIN, 10);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics(font);
            int mx = (p1.x + p2.x) / 2 - fm.stringWidth(label) / 2;
            int my = (p1.y + p2.y) / 2 - 4;
            g2.setColor(Color.WHITE);
            g2.fillRect(mx - 2, my - fm.getAscent(), fm.stringWidth(label) + 4, fm.getHeight() + 2);
            g2.setColor(LABEL_TRANS);
            g2.drawString(label, mx, my);
        }

        private void drawStateActions(State state, Rectangle r) {
            List<Action> entries = state.getEntryActions();
            List<Action> exits   = state.getExitActions();
            if (entries.isEmpty() && exits.isEmpty()) return;
            Font f = new Font("SansSerif", Font.ITALIC, 9);
            g2.setFont(f);
            g2.setColor(new Color(90, 90, 90));
            FontMetrics fm = g2.getFontMetrics(f);
            int lineH = fm.getHeight();
            int y = r.y + r.height - lineH * (exits.isEmpty() ? 1 : 2) - 2;
            if (!entries.isEmpty())
                g2.drawString("entry/ " + entries.get(0).getDescription(), r.x + 5, y);
            if (!exits.isEmpty())
                g2.drawString("exit/ "  + exits.get(0).getDescription(),   r.x + 5, y + lineH);
        }

        private void drawCenteredLabel(String text, Rectangle r, int style, int size, Color color) {
            Font font = new Font("SansSerif", style, size);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics(font);
            int x = r.x + (r.width  - fm.stringWidth(text)) / 2;
            int y = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(color);
            g2.drawString(text, x, y);
        }

        private void drawArrowHead(Point from, Point to) {
            double angle = Math.atan2(to.y - from.y, to.x - from.x);
            int sz = 10;
            int x1 = (int)(to.x - sz * Math.cos(angle - Math.PI / 6));
            int y1 = (int)(to.y - sz * Math.sin(angle - Math.PI / 6));
            int x2 = (int)(to.x - sz * Math.cos(angle + Math.PI / 6));
            int y2 = (int)(to.y - sz * Math.sin(angle + Math.PI / 6));
            g2.setColor(ARROW_COL);
            g2.fillPolygon(new int[]{to.x, x1, x2}, new int[]{to.y, y1, y2}, 3);
        }

        // ── Geometry ──────────────────────────────────────────────────────────

        private static Point center(Rectangle r) {
            return new Point(r.x + r.width / 2, r.y + r.height / 2);
        }

        // Returns the point on the boundary of r that lies on the segment center(r) → other.
        private static Point edgePoint(Rectangle r, Point other) {
            int cx = r.x + r.width  / 2;
            int cy = r.y + r.height / 2;
            double dx = other.x - cx;
            double dy = other.y - cy;
            if (dx == 0 && dy == 0) return new Point(cx, cy);
            double scaleX = (r.width  / 2.0) / Math.abs(dx);
            double scaleY = (r.height / 2.0) / Math.abs(dy);
            double scale  = Math.min(scaleX, scaleY);
            return new Point((int)(cx + dx * scale), (int)(cy + dy * scale));
        }

        private static String buildLabel(Transition t) {
            StringBuilder sb = new StringBuilder();
            if (t.getTrigger() != null) sb.append(t.getTrigger().getDescription());
            if (t.hasGuard())           sb.append(" [").append(t.getGuard()).append("]");
            return sb.toString();
        }
    }
}
