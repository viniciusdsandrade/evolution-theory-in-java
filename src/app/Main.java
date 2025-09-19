package app;

import domain.*;
import infra.SplittableRandomGenerator;
import ui.SwingHistogramPanel;

import javax.swing.*;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final int MAX_BARRAS_EXATAS = 2000;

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
        int k = lerInt(in, "Digite o tamanho do grupo k (>0): ");
        while (k <= 0) {
            System.out.println("Erro: k deve ser > 0.");
            k = lerInt(in, "Digite o tamanho do grupo k (>0): ");
        }
        SumRequest req = new SumRequest(minimo, maximo, k, repeticoes);

        RandomIntGenerator rng = new SplittableRandomGenerator();
        RandomSumSampler sampler = new RandomSumSampler(rng);

        BinningStrategy exact = new ExactBins(MAX_BARRAS_EXATAS);
        BinningStrategy binned = new RangeBinning(800);

        HistogramService service = new HistogramService(
                sampler,
                List.of(exact, binned)
        );

        BarFrequencies bars = service.gerar(req);
        String titulo = String.format(
                "Soma (BigInteger) de %d inteiros uniformes em [%d, %d] — repetições=%d — barras=%d%s",
                req.k(), req.min(), req.max(), req.repeticoes(),
                bars.values().length,
                bars.binned() ? " (binning)" : " (exato)"
        );

        SwingUtilities.invokeLater(() -> {
            SwingHistogramPanel panel = new SwingHistogramPanel();
            panel.setModel(bars, req.range(), titulo);

            JFrame f = new JFrame("Histograma da Soma de Uniformes (BigInteger)");
            f.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            f.setContentPane(panel);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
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
}
