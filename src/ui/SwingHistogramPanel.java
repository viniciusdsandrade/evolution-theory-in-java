package ui;

import domain.BarFrequencies;
import domain.SumRange;

import javax.swing.*;
import java.awt.*;

public final class SwingHistogramPanel extends JPanel {
    private BarFrequencies data;
    private SumRange range;
    private String titulo;

    public SwingHistogramPanel() {
        setPreferredSize(new Dimension(980, 520));
        setBackground(Color.WHITE);
        setOpaque(true);
    }

    public void setModel(BarFrequencies data, SumRange range, String titulo) {
        this.data = data;
        this.range = range;
        this.titulo = titulo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        if (data == null || range == null) return;

        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int margem = 50;

        g.setColor(Color.DARK_GRAY);
        g.drawLine(margem, h - margem, w - margem, h - margem);
        g.drawLine(margem, margem, margem, h - margem);

        long[] bars = data.values();
        if (bars.length == 0) { g.dispose(); return; }

        long fMax = 0;
        for (long v : bars) if (v > fMax) fMax = v;
        if (fMax == 0) fMax = 1;

        g.setColor(new Color(220, 220, 220));
        for (int i = 1; i <= 5; i++) {
            int y = (int) (margem + i * (h - 2.0 * margem) / 5.0);
            g.drawLine(margem, y, w - margem, y);
        }

        int bins = bars.length;
        double larguraUtil = (w - 2.0 * margem);
        double larguraBarra = Math.max(1.0, larguraUtil / bins);

        g.setColor(new Color(60, 120, 216));
        for (int i = 0; i < bins; i++) {
            double frac = (double) bars[i] / (double) fMax;
            int barH = (int) Math.round(frac * (h - 2.0 * margem));
            int x = (int) Math.round(margem + i * larguraBarra);
            int y = (h - margem) - barH;
            int bw = (int) Math.max(1, Math.floor(larguraBarra * 0.98));
            g.fillRect(x, y, bw, barH);
        }

        g.setColor(Color.BLACK);
        String modo = data.binned() ? " (binning)" : " (exato)";
        String tituloFinal = (titulo != null && !titulo.isEmpty())
                ? titulo
                : String.format("Histograma — barras=%d%s", bins, modo);
        g.drawString(tituloFinal, margem, 20);
        g.drawString(range.somaMin().toString(), margem, h - margem + 15);
        g.drawString(range.somaMax().toString(), w - margem - 80, h - margem + 15);
        g.drawString("freq.", 10, margem - 5);

        g.dispose();
    }
}
