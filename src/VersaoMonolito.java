import javax.swing.*;
import java.awt.*;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.Scanner;


public class VersaoMonolito extends JPanel {

  private final int minimo;
  private final int maximo;
  private final int repeticoes;
  private final int tamanhoGrupo;

  private final BigInteger somaMinimaBI;
  private final BigInteger somaMaximaBI;
  private final BigInteger suporteBI;

  private final Map<BigInteger, Long> histograma = new HashMap<>();
  private long[] frequenciasBarras;
  private int numBarras;
  private boolean emBinning;

  private static final int MAX_BARRAS_EXATAS = 2000;
  private static final int MAX_BARRAS_BINNING = 800;

  public VersaoMonolito(int minimo, int maximo, int repeticoes, int tamanhoGrupo) {
    if (minimo > maximo) throw new IllegalArgumentException("min > max");
    if (repeticoes <= 0) throw new IllegalArgumentException("repetições deve ser > 0");
    if (tamanhoGrupo <= 0) throw new IllegalArgumentException("k deve ser > 0");

    this.minimo = minimo;
    this.maximo = maximo;
    this.repeticoes = repeticoes;
    this.tamanhoGrupo = tamanhoGrupo;

    BigInteger kBI = BigInteger.valueOf(tamanhoGrupo);
    this.somaMinimaBI = BigInteger.valueOf(minimo).multiply(kBI);
    this.somaMaximaBI = BigInteger.valueOf(maximo).multiply(kBI);
    this.suporteBI = somaMaximaBI.subtract(somaMinimaBI).add(BigInteger.ONE);

    gerarAmostrasComBigInteger();
    prepararFrequenciasParaPlot();

    setPreferredSize(new Dimension(980, 520));
    setBackground(Color.WHITE);
    setOpaque(true);
  }

  private void gerarAmostrasComBigInteger() {
    final SplittableRandom rng = new SplittableRandom();
    final int amplitude = (maximo - minimo + 1);

    for (int i = 0; i < repeticoes; i++) {
      BigInteger soma = BigInteger.ZERO;
      for (int g = 0; g < tamanhoGrupo; g++) {
        int valor = minimo + rng.nextInt(amplitude);
        soma = soma.add(BigInteger.valueOf(valor));
      }
      histograma.merge(soma, 1L, Long::sum);
    }
  }

  private void prepararFrequenciasParaPlot() {
    if (suporteBI.equals(BigInteger.ONE)) {
      numBarras = 1;
      frequenciasBarras = new long[1];
      frequenciasBarras[0] = histograma.getOrDefault(somaMinimaBI, 0L);
      emBinning = false;
      return;
    }

    try {
      long suporteLong = suporteBI.longValueExact();
      if (suporteLong <= MAX_BARRAS_EXATAS) {
        numBarras = (int) suporteLong;
        frequenciasBarras = new long[numBarras];
        for (Map.Entry<BigInteger, Long> e : histograma.entrySet()) {
          BigInteger pos = e.getKey().subtract(somaMinimaBI);
          int idx = pos.intValueExact();
          frequenciasBarras[idx] += e.getValue();
        }
        emBinning = false;
        return;
      }
    } catch (ArithmeticException ignore) {
    }

    emBinning = true;
    numBarras = MAX_BARRAS_BINNING;
    frequenciasBarras = new long[numBarras];

    for (Map.Entry<BigInteger, Long> e : histograma.entrySet()) {
      BigInteger pos = e.getKey().subtract(somaMinimaBI);
      int bin = pos.multiply(BigInteger.valueOf(numBarras))
              .divide(suporteBI)
              .intValue();
      if (bin >= numBarras) bin = numBarras - 1;
      frequenciasBarras[bin] += e.getValue();
    }
  }

  @Override
  protected void paintComponent(Graphics g0) {
    super.paintComponent(g0);
    Graphics2D g = (Graphics2D) g0.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int w = getWidth();
    int h = getHeight();
    int margem = 50;

    g.setColor(Color.DARK_GRAY);
    g.drawLine(margem, h - margem, w - margem, h - margem);
    g.drawLine(margem, margem, margem, h - margem);

    long fMax = 0;
    for (long f : frequenciasBarras) if (f > fMax) fMax = f;
    if (fMax == 0) fMax = 1;

    g.setColor(new Color(220, 220, 220));
    for (int i = 1; i <= 5; i++) {
      int y = (int) (margem + i * (h - 2.0 * margem) / 5.0);
      g.drawLine(margem, y, w - margem, y);
    }

    int bins = frequenciasBarras.length;
    double larguraUtil = (w - 2.0 * margem);
    double larguraBarra = Math.max(1.0, larguraUtil / bins);

    g.setColor(new Color(60, 120, 216));
    for (int i = 0; i < bins; i++) {
      double frac = (double) frequenciasBarras[i] / (double) fMax;
      int barH = (int) Math.round(frac * (h - 2.0 * margem));
      int x = (int) Math.round(margem + i * larguraBarra);
      int y = (h - margem) - barH;
      int bw = (int) Math.max(1, Math.floor(larguraBarra * 0.98));
      g.fillRect(x, y, bw, barH);
    }

    g.setColor(Color.BLACK);
    String modo = emBinning ? " (binning)" : " (exato)";
    String titulo = String.format(
            "Soma (BigInteger) de %d inteiros uniformes em [%d, %d] — repetições=%d — barras=%d%s",
            tamanhoGrupo, minimo, maximo, repeticoes, bins, modo
    );
    g.drawString(titulo, margem, 20);
    g.drawString(somaMinimaBI.toString(), margem, h - margem + 15);
    g.drawString(somaMaximaBI.toString(), w - margem - 80, h - margem + 15); // espaço de segurança
    g.drawString("freq.", 10, margem - 5);

    g.dispose();
  }

  private static int lerInt(Scanner in, String prompt) {
    while (true) {
      System.out.print(prompt);
      String linha = in.nextLine().trim();
      try {
        return Integer.parseInt(linha);
      } catch (NumberFormatException e) {
        System.out.println("Valor inválido. Digite um inteiro.");
      }
    }
  }

  public static void main(String[] args) {
    Scanner in = new Scanner(System.in);

    int minimo = lerInt(in, "Digite o mínimo (inteiro): ");
    int maximo = lerInt(in, "Digite o máximo (inteiro): ");
    while (maximo < minimo) {
      System.out.println("Erro: máximo deve ser >= mínimo.");
      maximo = lerInt(in, "Digite o máximo (inteiro): ");
    }

    int repeticoes = lerInt(in, "Digite o número de repetições (>0): ");
    while (repeticoes <= 0) {
      System.out.println("Erro: repetições deve ser > 0.");
      repeticoes = lerInt(in, "Digite o número de repetições (>0): ");
    }

    int tamanhoGrupo = lerInt(in, "Digite o tamanho do grupo k (>0): ");
    while (tamanhoGrupo <= 0) {
      System.out.println("Erro: k deve ser > 0.");
      tamanhoGrupo = lerInt(in, "Digite o tamanho do grupo k (>0): ");
    }

    VersaoMonolito panel = new VersaoMonolito(minimo, maximo, repeticoes, tamanhoGrupo);

    SwingUtilities.invokeLater(() -> {
      JFrame f = new JFrame("Histograma da Soma de Uniformes (BigInteger)");
      f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
      f.setContentPane(panel);
      f.pack();
      f.setLocationRelativeTo(null);
      f.setVisible(true);
    });
  }
}
