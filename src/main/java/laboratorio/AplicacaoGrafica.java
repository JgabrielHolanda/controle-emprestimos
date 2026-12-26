package laboratorio;

import javafx.application.Application;
import javafx.stage.Stage;
import laboratorio.servico.ServicoEmprestimo;
import laboratorio.ui.JanelaPrincipal;

/** Entrega 2: monta o sistema e abre a janela principal JavaFX. */
public class AplicacaoGrafica extends Application {

    @Override
    public void start(Stage palco) {
        ServicoEmprestimo servico = MontadorSistema.montar();
        new JanelaPrincipal(servico, palco).mostrar();
    }
}
