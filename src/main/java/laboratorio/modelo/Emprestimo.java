package laboratorio.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Um empréstimo TEM UM item e TEM UMA pessoa (composição). Não herda de
 * nenhum dos dois.
 */
public class Emprestimo {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Item item;
    private final Pessoa pessoa;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevista;
    private LocalDate dataDevolucao;
    private double multa;

    /** Construtor curto: empresta hoje. Delega para o construtor completo. */
    public Emprestimo(Item item, Pessoa pessoa) {
        this(item, pessoa, LocalDate.now());
    }

    public Emprestimo(Item item, Pessoa pessoa, LocalDate dataEmprestimo) {
        if (item == null || pessoa == null || dataEmprestimo == null) {
            throw new IllegalArgumentException("Emprestimo precisa de item, pessoa e data.");
        }
        this.item = item;
        this.pessoa = pessoa;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = item.calcularDataPrevista(dataEmprestimo);
        this.dataDevolucao = null;
        this.multa = 0.0;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public double getMulta() {
        return multa;
    }

    public boolean estaEmAberto() {
        return dataDevolucao == null;
    }

    /** Pergunta direta ao empréstimo, para quem está fora não precisar de getItem().getPatrimonio(). */
    public boolean ehDoItem(Item outroItem) {
        return item == outroItem;
    }

    public String getDescricaoItem() {
        return item.getDescricao();
    }

    public String getNomePessoa() {
        return pessoa.getNome();
    }

    /** Dias de atraso se o item for devolvido na data informada. */
    public int calcularDiasAtraso(LocalDate dataReferencia) {
        long dias = ChronoUnit.DAYS.between(dataPrevista, dataReferencia);
        return dias > 0 ? (int) dias : 0;
    }

    /**
     * Fecha o empréstimo: devolve o item e calcula a multa. O empréstimo não
     * sabe qual regra de multa usar; pergunta ao item, que responde com a sua.
     */
    public double registrarDevolucao(LocalDate dataDevolucao) {
        if (!estaEmAberto()) {
            throw new IllegalStateException("Este emprestimo ja foi devolvido.");
        }
        if (dataDevolucao == null || dataDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("A data de devolucao nao pode ser anterior ao emprestimo.");
        }
        item.devolver();
        this.dataDevolucao = dataDevolucao;
        this.multa = item.calcularMulta(calcularDiasAtraso(dataDevolucao));
        return multa;
    }

    @Override
    public String toString() {
        return item.getDescricao() + " (" + item.getPatrimonio() + ") com " + pessoa.getNome()
                + ", previsto para " + dataPrevista.format(FORMATO_DATA);
    }
}
