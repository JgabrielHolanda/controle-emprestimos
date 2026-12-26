package laboratorio.ui;

import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import laboratorio.modelo.Emprestimo;
import laboratorio.modelo.Item;
import laboratorio.modelo.ItemJaEmprestadoException;
import laboratorio.persistencia.ArquivoDadosException;
import laboratorio.servico.ServicoEmprestimo;

/**
 * Janela principal: lista do acervo, lista dos empréstimos em aberto, botões
 * das operações e rodapé com os totais.
 *
 * Esta classe NÃO calcula nada e NÃO altera listas: ela pede ao serviço e
 * mostra o resultado. É aqui (a camada que fala com o usuário) que as
 * exceções viram caixas de diálogo.
 */
public class JanelaPrincipal {

    private final ServicoEmprestimo servico;
    private final Stage palco;

    private final ListView<Item> listaAcervo = new ListView<>();
    private final ListView<Emprestimo> listaEmprestimos = new ListView<>();
    private final Label rodape = new Label();

    public JanelaPrincipal(ServicoEmprestimo servico, Stage palco) {
        this.servico = servico;
        this.palco = palco;
    }

    public void mostrar() {
        Button botaoCadastrar = new Button("Cadastrar item");
        botaoCadastrar.setOnAction(evento -> cadastrarItem());
        Button botaoEmprestar = new Button("Novo emprestimo");
        botaoEmprestar.setOnAction(evento -> registrarEmprestimo());
        Button botaoDevolver = new Button("Registrar devolucao");
        botaoDevolver.setOnAction(evento -> registrarDevolucao());

        HBox barraOperacoes = new HBox(10, botaoCadastrar, botaoEmprestar, botaoDevolver);
        VBox.setVgrow(listaAcervo, Priority.ALWAYS);
        VBox.setVgrow(listaEmprestimos, Priority.ALWAYS);

        VBox raiz = new VBox(8,
                new Label("Acervo"), listaAcervo,
                new Label("Emprestimos em aberto"), listaEmprestimos,
                barraOperacoes, rodape);
        raiz.setPadding(new Insets(12));

        palco.setTitle("Controle de Emprestimos do Laboratorio");
        palco.setScene(new Scene(raiz, 720, 560));
        palco.show();

        carregarDados();
    }

    /** Lê os arquivos da pasta dados; se der problema, avisa em vez de deixar o programa cair. */
    private void carregarDados() {
        try {
            servico.carregarDados();
        } catch (ArquivoDadosException erro) {
            Avisos.mostrarErro(erro.getMessage());
        }
        List<String> avisos = servico.getAvisosCarregamento();
        if (!avisos.isEmpty()) {
            Avisos.mostrarAtencao("Algumas linhas dos arquivos foram ignoradas:\n" + String.join("\n", avisos));
        }
        atualizarTela();
    }

    private void cadastrarItem() {
        JanelaCadastroItem janelaCadastro = new JanelaCadastroItem(palco, servico.listarTiposDeItem());
        if (!janelaCadastro.mostrarEEsperar()) {
            return;
        }
        try {
            Item novoItem = servico.cadastrarItem(janelaCadastro.getTipo(),
                    janelaCadastro.getPatrimonio(), janelaCadastro.getDescricao());
            atualizarTela();
            Avisos.mostrarInformacao("Item cadastrado e gravado no acervo:\n" + novoItem);
        } catch (IllegalArgumentException erro) {
            Avisos.mostrarErro("Dados invalidos: " + erro.getMessage());
        } catch (ArquivoDadosException erro) {
            Avisos.mostrarErro(erro.getMessage());
        }
    }

    private void registrarEmprestimo() {
        Item itemSelecionado = listaAcervo.getSelectionModel().getSelectedItem();
        JanelaNovoEmprestimo janelaEmprestimo = new JanelaNovoEmprestimo(palco,
                servico.listarAcervo(), servico.listarPessoas(), itemSelecionado);
        if (!janelaEmprestimo.mostrarEEsperar()) {
            return;
        }
        try {
            Emprestimo emprestimo = servico.registrarEmprestimo(
                    janelaEmprestimo.getItemEscolhido(), janelaEmprestimo.getPessoaEscolhida());
            atualizarTela();
            Avisos.mostrarInformacao("Emprestimo registrado:\n" + emprestimo);
        } catch (ItemJaEmprestadoException erro) {
            Avisos.mostrarErro(erro.getMessage());
        } catch (IllegalArgumentException erro) {
            Avisos.mostrarErro("Dados invalidos: " + erro.getMessage());
        }
    }

    private void registrarDevolucao() {
        Emprestimo emprestimo = listaEmprestimos.getSelectionModel().getSelectedItem();
        if (emprestimo == null) {
            Avisos.mostrarAtencao("Selecione na lista o emprestimo que esta sendo devolvido.");
            return;
        }
        if (!Avisos.confirmar("Confirmar a devolucao de " + emprestimo.getDescricaoItem()
                + " por " + emprestimo.getNomePessoa() + "?\nEsta operacao nao pode ser desfeita.")) {
            return;
        }
        try {
            double multa = servico.registrarDevolucao(emprestimo);
            atualizarTela();
            Avisos.mostrarInformacao(String.format("Devolucao registrada.%nMulta: R$ %.2f", multa));
        } catch (IllegalArgumentException | IllegalStateException erro) {
            Avisos.mostrarErro(erro.getMessage());
        }
    }

    /** Recarrega as listas e o rodapé com o que o serviço informa. */
    private void atualizarTela() {
        listaAcervo.getItems().setAll(servico.listarAcervo());
        listaEmprestimos.getItems().setAll(servico.listarEmprestimosEmAberto());
        listaAcervo.refresh();
        rodape.setText(String.format("%d item(ns) disponivel(is) | total de multas: R$ %.2f",
                servico.contarItensDisponiveis(), servico.calcularTotalMultas()));
    }
}
