package laboratorio.ui;

import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import laboratorio.modelo.Item;
import laboratorio.modelo.Pessoa;

/**
 * Janela MODAL para escolher item e pessoa do empréstimo. Ela não registra
 * nada: só devolve o que foi escolhido para a janela que a abriu, que chama
 * o serviço.
 *
 * O ComboBox mostra o acervo inteiro (com a situação de cada item), para que
 * o roteiro possa tentar emprestar um item já emprestado e ver a exceção.
 */
public class JanelaNovoEmprestimo {

    private static final double LARGURA_ROTULOS = 90;

    private final Stage janela = new Stage();
    private final ComboBox<Item> escolhaItem = new ComboBox<>();
    private final ComboBox<Pessoa> escolhaPessoa = new ComboBox<>();
    private boolean confirmado = false;

    public JanelaNovoEmprestimo(Window dona, List<Item> itens, List<Pessoa> pessoas, Item itemSugerido) {
        janela.initOwner(dona);
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Novo emprestimo");

        escolhaItem.getItems().setAll(itens);
        escolhaItem.setValue(itemSugerido);
        escolhaItem.setMaxWidth(Double.MAX_VALUE);
        escolhaPessoa.getItems().setAll(pessoas);
        escolhaPessoa.setMaxWidth(Double.MAX_VALUE);

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        // Coluna dos rótulos com largura mínima: evita os rótulos cortados com "..."
        ColumnConstraints colunaRotulos = new ColumnConstraints(LARGURA_ROTULOS);
        ColumnConstraints colunaCampos = new ColumnConstraints();
        colunaCampos.setHgrow(Priority.ALWAYS);
        formulario.getColumnConstraints().addAll(colunaRotulos, colunaCampos);
        formulario.add(new Label("Item:"), 0, 0);
        formulario.add(escolhaItem, 1, 0);
        formulario.add(new Label("Pessoa:"), 0, 1);
        formulario.add(escolhaPessoa, 1, 1);

        Button botaoConfirmar = new Button("Confirmar");
        botaoConfirmar.setDefaultButton(true);
        botaoConfirmar.setOnAction(evento -> confirmar());
        Button botaoCancelar = new Button("Cancelar");
        botaoCancelar.setCancelButton(true);
        botaoCancelar.setOnAction(evento -> janela.close());

        HBox botoes = new HBox(10, botaoConfirmar, botaoCancelar);
        VBox raiz = new VBox(15, formulario, botoes);
        raiz.setPadding(new Insets(15));
        janela.setScene(new Scene(raiz, 560, 140));
    }

    /** Abre a janela e espera o usuário fechar. Devolve true se ele confirmou. */
    public boolean mostrarEEsperar() {
        janela.showAndWait();
        return confirmado;
    }

    public Item getItemEscolhido() {
        return escolhaItem.getValue();
    }

    public Pessoa getPessoaEscolhida() {
        return escolhaPessoa.getValue();
    }

    private void confirmar() {
        if (escolhaItem.getValue() == null || escolhaPessoa.getValue() == null) {
            Avisos.mostrarAtencao("Escolha o item e a pessoa responsavel.");
            return;
        }
        confirmado = true;
        janela.close();
    }
}
