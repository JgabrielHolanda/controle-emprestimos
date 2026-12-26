package laboratorio.servico;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import laboratorio.modelo.Emprestimo;
import laboratorio.modelo.FabricaItens;
import laboratorio.modelo.Item;
import laboratorio.modelo.ItemJaEmprestadoException;
import laboratorio.modelo.Pessoa;
import laboratorio.persistencia.ArquivoDadosException;
import laboratorio.persistencia.Repositorio;

/**
 * Regras de uso do laboratório. É a única porta de entrada para a interface
 * (terminal ou JavaFX): a tela não mexe em listas nem calcula multa.
 *
 * Recebe as dependências pelo construtor e depende só de interfaces
 * (Repositorio e FabricaItens). Quem escolhe as implementações é o programa
 * principal (MontadorSistema).
 */
public class ServicoEmprestimo {

    private final Repositorio repositorio;
    private final FabricaItens fabricaItens;

    private final List<Item> acervo = new ArrayList<>();
    private final List<Pessoa> pessoas = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<String> avisosCarregamento = new ArrayList<>();

    public ServicoEmprestimo(Repositorio repositorio, FabricaItens fabricaItens) {
        if (repositorio == null || fabricaItens == null) {
            throw new IllegalArgumentException("Repositorio e fabrica de itens sao obrigatorios.");
        }
        this.repositorio = repositorio;
        this.fabricaItens = fabricaItens;
    }

    // ------------------------------------------------------------------ dados

    /** Lê acervo e pessoas da pasta dados. Linhas inválidas viram avisos. */
    public void carregarDados() throws ArquivoDadosException {
        acervo.clear();
        pessoas.clear();
        avisosCarregamento.clear();

        acervo.addAll(repositorio.carregarAcervo());
        avisosCarregamento.addAll(repositorio.getAvisosUltimaLeitura());

        pessoas.addAll(repositorio.carregarPessoas());
        avisosCarregamento.addAll(repositorio.getAvisosUltimaLeitura());
    }

    public List<String> getAvisosCarregamento() {
        return new ArrayList<>(avisosCarregamento);
    }

    public List<String> listarTiposDeItem() {
        return fabricaItens.listarTipos();
    }

    // -------------------------------------------------------------- listagens
    // As listas internas nunca saem cruas: quem chama recebe uma versão
    // somente leitura ou uma cópia, e não consegue alterar o serviço por fora.

    public List<Item> listarAcervo() {
        return Collections.unmodifiableList(acervo);
    }

    public List<Pessoa> listarPessoas() {
        return Collections.unmodifiableList(pessoas);
    }

    /** Filtro: só os itens que podem ser emprestados agora. */
    public List<Item> listarItensDisponiveis() {
        List<Item> disponiveis = new ArrayList<>();
        for (Item item : acervo) {
            if (item.estaDisponivel()) {
                disponiveis.add(item);
            }
        }
        return disponiveis;
    }

    /** Filtro: só os empréstimos que ainda não foram devolvidos. */
    public List<Emprestimo> listarEmprestimosEmAberto() {
        List<Emprestimo> emAberto = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaEmAberto()) {
                emAberto.add(emprestimo);
            }
        }
        return emAberto;
    }

    public int contarItensDisponiveis() {
        return listarItensDisponiveis().size();
    }

    // ----------------------------------------------------------------- buscas

    /** Busca por critério: o item com aquele patrimônio. */
    public Item buscarItemPorPatrimonio(String patrimonio) {
        for (Item item : acervo) {
            if (item.getPatrimonio().equalsIgnoreCase(patrimonio.trim())) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nenhum item com o patrimonio " + patrimonio + ".");
    }

    public Pessoa buscarPessoaPorMatricula(String matricula) {
        for (Pessoa pessoa : pessoas) {
            if (pessoa.getMatricula().equals(matricula.trim())) {
                return pessoa;
            }
        }
        throw new IllegalArgumentException("Nenhuma pessoa com a matricula " + matricula + ".");
    }

    public Emprestimo buscarEmprestimoEmAbertoDoItem(Item item) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaEmAberto() && emprestimo.ehDoItem(item)) {
                return emprestimo;
            }
        }
        throw new IllegalArgumentException("Nao ha emprestimo em aberto para o item " + item.getPatrimonio() + ".");
    }

    private boolean existePatrimonio(String patrimonio) {
        for (Item item : acervo) {
            if (item.getPatrimonio().equalsIgnoreCase(patrimonio.trim())) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------- operações

    /** Cadastra um item novo e grava o acervo de volta no arquivo. */
    public Item cadastrarItem(String tipo, String patrimonio, String descricao) throws ArquivoDadosException {
        if (patrimonio == null || patrimonio.isBlank()) {
            throw new IllegalArgumentException("Informe o patrimonio do item.");
        }
        if (existePatrimonio(patrimonio)) {
            throw new IllegalArgumentException("Ja existe um item com o patrimonio " + patrimonio.trim() + ".");
        }
        Item novoItem = fabricaItens.criar(tipo, patrimonio, descricao);
        acervo.add(novoItem);
        try {
            repositorio.salvarAcervo(acervo);
        } catch (ArquivoDadosException erro) {
            acervo.remove(novoItem); // não deixa a memória diferente do arquivo
            throw erro;
        }
        return novoItem;
    }

    /** Registra o empréstimo. Se o item já estiver emprestado, o próprio item lança a exceção. */
    public Emprestimo registrarEmprestimo(Item item, Pessoa pessoa) throws ItemJaEmprestadoException {
        if (item == null) {
            throw new IllegalArgumentException("Escolha o item a ser emprestado.");
        }
        if (pessoa == null) {
            throw new IllegalArgumentException("Escolha a pessoa responsavel pelo emprestimo.");
        }
        item.emprestar();
        Emprestimo emprestimo = new Emprestimo(item, pessoa);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    /** Sobrecarga: empréstimo a partir dos códigos (patrimônio e matrícula), usada no terminal. */
    public Emprestimo registrarEmprestimo(String patrimonio, String matricula) throws ItemJaEmprestadoException {
        return registrarEmprestimo(buscarItemPorPatrimonio(patrimonio), buscarPessoaPorMatricula(matricula));
    }

    /** Devolução hoje. Devolve o valor da multa (zero se não houve atraso). */
    public double registrarDevolucao(Emprestimo emprestimo) {
        return registrarDevolucao(emprestimo, LocalDate.now());
    }

    /** Sobrecarga com a data de devolução, útil para demonstrar a multa com atraso. */
    public double registrarDevolucao(Emprestimo emprestimo, LocalDate dataDevolucao) {
        if (emprestimo == null) {
            throw new IllegalArgumentException("Selecione o emprestimo que esta sendo devolvido.");
        }
        return emprestimo.registrarDevolucao(dataDevolucao);
    }

    // ----------------------------------------------------------------- totais

    /** Total acumulado: soma das multas de todos os empréstimos já devolvidos. */
    public double calcularTotalMultas() {
        double total = 0.0;
        for (Emprestimo emprestimo : emprestimos) {
            total += emprestimo.getMulta();
        }
        return total;
    }

    /**
     * Polimorfismo: a MESMA chamada (getPrazoDias, calcularMulta) sobre itens
     * de tipos diferentes produz resultados diferentes, sem nenhum if
     * perguntando o tipo.
     */
    public List<String> simularMultas(int diasAtraso) {
        List<String> linhas = new ArrayList<>();
        for (Item item : acervo) {
            linhas.add(String.format("%-35s prazo %2d dias | %d dia(s) de atraso = R$ %6.2f (%s)",
                    item.getTipo() + " " + item.getPatrimonio(),
                    item.getPrazoDias(),
                    diasAtraso,
                    item.calcularMulta(diasAtraso),
                    item.descreverRegraMulta()));
        }
        return linhas;
    }
}
