package util;

import java.util.Scanner;
import java.util.function.IntPredicate;

public final class ConsoleUtils {
    private ConsoleUtils() {}

    public static int lerInt(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String linha = in.nextLine().trim();
            try { return Integer.parseInt(linha); }
            catch (NumberFormatException e) { System.out.println("Valor inválido. Digite um inteiro."); }
        }
    }

    public static int lerInt(Scanner in, String prompt, IntPredicate valido, String msgErro) {
        while (true) {
            int v = lerInt(in, prompt);
            if (valido.test(v)) return v;
            System.out.println(msgErro);
        }
    }
}

