package laboratorio.ui;

import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Janela MODAL de cadastro de item. O tipo é um ComboBox com os tipos que o
 * serviço conhece, o que evita digitação livre e erro de tipo. A janela só
 * devolve os dados preenchidos; quem valida e cadastra é o serviço.
 */
public class JanelaCadastroItem {

    private static final double LARGURA_ROTULOS = 90;

    private final Stage janela = new Stage();
    private final ComboBox<String> escolhaTipo = new ComboBox<>();
    private final TextField campoPatrimonio = new TextField();
    private final TextField campoDescricao = new TextField();
    private boolean confirmado = false;

    public JanelaCadastroItem(Window dona, List<String> tipos) {
        janela.initOwner(dona);
        janela.initModality(Modality.APPLICATION_MODAL);
        janela.setTitle("Cadastrar item");

        escolhaTipo.getItems().setAll(tipos);
        escolhaTipo.setMaxWidth(Double.MAX_VALUE);
        campoPatrimonio.setPromptText("PAT-0000");
        campoDescricao.setPromptText("marca e modelo");

        GridPane formulario = new GridPane();
        formulario.setHgap(10);
        formulario.setVgap(10);
        ColumnConstraints colunaRotulos = new ColumnConstraints(LARGURA_ROTULOS);
        ColumnConstraints colunaCampos = new ColumnConstraints();
        colunaCampos.setHgrow(Priority.ALWAYS);
        formulario.getColumnConstraints().addAll(colunaRotulos, colunaCampos);
        formulario.add(new Label("Tipo:"), 0, 0);
        formulario.add(escolhaTipo, 1, 0);
        formulario.add(new Label("Patrimonio:"), 0, 1);
        formulario.add(campoPatrimonio, 1, 1);
        formulario.add(new Label("Descricao:"), 0, 2);
        formulario.add(campoDescricao, 1, 2);

        Button botaoSalvar = new Button("Salvar");
        botaoSalvar.setDefaultButton(true);
        botaoSalvar.setOnAction(evento -> salvar());
        Button botaoCancelar = new Button("Cancelar");
        botaoCancelar.setCancelButton(true);
        botaoCancelar.setOnAction(evento -> janela.close());

        HBox botoes = new HBox(10, botaoSalvar, botaoCancelar);
        VBox raiz = new VBox(15, formulario, botoes);
        raiz.setPadding(new Insets(15));
        janela.setScene(new Scene(raiz, 420, 180));
    }

    /** Abre a janela e espera o usuário fechar. Devolve true se ele salvou. */
    public boolean mostrarEEsperar() {
        janela.showAndWait();
        return confirmado;
    }

    public String getTipo() {
        return escolhaTipo.getValue();
    }

    public String getPatrimonio() {
        return campoPatrimonio.getText();
    }

    public String getDescricao() {
        return campoDescricao.getText();
    }

    private void salvar() {
        if (escolhaTipo.getValue() == null) {
            Avisos.mostrarAtencao("Escolha o tipo do item.");
            return;
        }
        confirmado = true;
        janela.close();
    }
}
