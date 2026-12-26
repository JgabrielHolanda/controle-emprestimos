package laboratorio;

import javafx.application.Application;

/**
 * Ponto de entrada da interface gráfica. Fica numa classe que NÃO estende
 * Application para evitar o erro "JavaFX runtime components are missing"
 * quando o projeto roda sem module-info.
 */
public class Lancador {

    public static void main(String[] args) {
        Application.launch(AplicacaoGrafica.class, args);
    }
}
