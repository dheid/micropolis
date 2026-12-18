package micropolisj.presentation.painter;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.UIManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.graph.GraphCurve;
import micropolisj.presentation.client.graph.GraphData;
import micropolisj.presentation.client.graph.GraphView;
import micropolisj.presentation.client.graph.LegendLayout;
import micropolisj.presentation.client.graph.PlotArea;
import micropolisj.presentation.client.graph.YearMark;
import micropolisj.presentation.client.text.GuiStrings;

/** The plot of the graphs for the playtest: axes, years, curves and labels, without the buttons. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class GraphsPicture extends JComponent {
  private static final int MARGIN = 4;
  private static final int LEGEND_PADDING = 6;
  private static final BasicStroke CURVE_STROKE = new BasicStroke(2);

  private final transient GraphView view;

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D gr = (Graphics2D) g.create();
    gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    gr.setColor(UIManager.getColor("Micropolis.graph.background"));
    gr.fillRect(0, 0, getWidth(), getHeight());
    FontMetrics fm = gr.getFontMetrics();
    PlotArea area = plotArea(fm);
    gr.setColor(UIManager.getColor("Micropolis.graph.axis"));
    gr.drawLine((int) area.left(), (int) area.top(), (int) area.right(), (int) area.top());
    gr.drawLine((int) area.left(), (int) area.bottom(), (int) area.right(), (int) area.bottom());
    drawYears(gr, area);
    drawCurves(gr, area);
    gr.dispose();
  }

  private PlotArea plotArea(FontMetrics fm) {
    int widest = 0;
    for (GraphData data : GraphData.values()) {
      widest = Math.max(widest, fm.stringWidth(label(data)));
    }
    return new PlotArea(
        MARGIN,
        MARGIN + fm.getHeight() * 2.0,
        getWidth() - MARGIN - LEGEND_PADDING - widest,
        getHeight() - MARGIN);
  }

  private static String label(GraphData data) {
    return GuiStrings.STRINGS.getString("graph_label." + data.name());
  }

  private void drawYears(Graphics2D gr, PlotArea area) {
    FontMetrics fm = gr.getFontMetrics();
    for (YearMark mark : view.years()) {
      int x = (int) Math.round(area.xOf(mark.step()));
      int y = MARGIN + mark.row() * fm.getHeight() + fm.getAscent();
      gr.drawString(Integer.toString(mark.year()), x, y);
      gr.drawLine(x, (int) area.top(), x, (int) area.bottom());
    }
  }

  private void drawCurves(Graphics2D gr, PlotArea area) {
    FontMetrics fm = gr.getFontMetrics();
    List<GraphCurve> curves = view.curves();
    List<Double> ends = curves.stream().map(curve -> area.yOf(curve.latest())).toList();
    List<Integer> baselines = LegendLayout.baselines(ends, fm.getAscent(), (int) area.bottom());
    for (int i = 0; i < curves.size(); i++) {
      GraphCurve curve = curves.get(i);
      Color color = UIManager.getColor("Micropolis.graph." + curve.data().name());
      gr.setColor(color);
      gr.setStroke(CURVE_STROKE);
      gr.draw(path(curve, area));
      gr.drawString(label(curve.data()), (int) area.right() + LEGEND_PADDING, baselines.get(i));
    }
  }

  private static Path2D.Double path(GraphCurve curve, PlotArea area) {
    Path2D.Double path = new Path2D.Double();
    List<Double> heights = curve.heights();
    for (int step = 0; step < heights.size(); step++) {
      double x = area.xOf(step);
      double y = area.yOf(heights.get(step));
      if (step == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    return path;
  }
}
