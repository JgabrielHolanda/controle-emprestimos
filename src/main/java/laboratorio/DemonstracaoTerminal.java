package laboratorio;

import java.time.LocalDate;

import laboratorio.modelo.Emprestimo;
import laboratorio.modelo.Item;
import laboratorio.modelo.ItemJaEmprestadoException;
import laboratorio.persistencia.ArquivoDadosException;
import laboratorio.servico.ServicoEmprestimo;

/**
 * Entrega 1: executa no terminal o roteiro da seção 7 do enunciado.
 * Rode a partir da pasta do projeto (onde está a pasta dados).
 */
public class DemonstracaoTerminal {

    private static final String PATRIMONIO_DEMONSTRACAO = "PAT-1001";
    private static final String MATRICULA_DEMONSTRACAO = "202615029001";

    public static void main(String[] args) {
        ServicoEmprestimo servico = MontadorSistema.montar();

        // 1. Abrir o programa com acervo e pessoas carregados, e listar o acervo
        titulo("1. Carregando dados da pasta dados e listando o acervo");
        try {
            servico.carregarDados();
        } catch (ArquivoDadosException erro) {
            System.out.println("ERRO: " + erro.getMessage());
            return;
        }
        for (String aviso : servico.getAvisosCarregamento()) {
            System.out.println("AVISO: " + aviso);
        }
        System.out.println(servico.listarPessoas().size() + " pessoa(s) carregada(s).");
        listarAcervo(servico);

        // 2. Fazer um empréstimo
        titulo("2. Registrando emprestimo de " + PATRIMONIO_DEMONSTRACAO);
        try {
            Emprestimo emprestimo = servico.registrarEmprestimo(PATRIMONIO_DEMONSTRACAO, MATRICULA_DEMONSTRACAO);
            System.out.println("Emprestimo registrado: " + emprestimo);
        } catch (ItemJaEmprestadoException erro) {
            System.out.println("Recusado: " + erro.getMessage());
        }
        System.out.println("Situacao do item: " + servico.buscarItemPorPatrimonio(PATRIMONIO_DEMONSTRACAO));
        listarEmprestimosEmAberto(servico);

        // 3. Tentar emprestar o mesmo item de novo
        titulo("3. Tentando emprestar " + PATRIMONIO_DEMONSTRACAO + " de novo");
        try {
            servico.registrarEmprestimo(PATRIMONIO_DEMONSTRACAO, "202615029002");
            System.out.println("Isto nao deveria aparecer: o item ja estava emprestado.");
        } catch (ItemJaEmprestadoException erro) {
            System.out.println("Recusado: " + erro.getMessage());
        }

        // 4. Dar baixa no empréstimo
        titulo("4. Registrando a devolucao de " + PATRIMONIO_DEMONSTRACAO);
        Item item = servico.buscarItemPorPatrimonio(PATRIMONIO_DEMONSTRACAO);
        Emprestimo emAberto = servico.buscarEmprestimoEmAbertoDoItem(item);
        double multa = servico.registrarDevolucao(emAberto);
        System.out.printf("Devolucao registrada. Multa: R$ %.2f%n", multa);
        System.out.println("Situacao do item: " + item);
        listarEmprestimosEmAberto(servico);

        // Extra, fora do roteiro: a multa avaliada na leitura do código
        titulo("Extra: mesma chamada, comportamentos diferentes (3 dias de atraso)");
        for (String linha : servico.simularMultas(3)) {
            System.out.println(linha);
        }

        titulo("Extra: devolucao com atraso de um projetor");
        try {
            Emprestimo emprestimoProjetor = servico.registrarEmprestimo("PAT-2001", "202615029003");
            LocalDate devolucaoAtrasada = emprestimoProjetor.getDataPrevista().plusDays(3);
            double multaProjetor = servico.registrarDevolucao(emprestimoProjetor, devolucaoAtrasada);
            System.out.printf("%s devolvido em %s: multa de R$ %.2f%n",
                    emprestimoProjetor.getDescricaoItem(), devolucaoAtrasada, multaProjetor);
        } catch (ItemJaEmprestadoException erro) {
            System.out.println("Recusado: " + erro.getMessage());
        }
        System.out.printf("%d item(ns) disponivel(is) | total de multas: R$ %.2f%n",
                servico.contarItensDisponiveis(), servico.calcularTotalMultas());
    }

    private static void listarAcervo(ServicoEmprestimo servico) {
        // Cada item se apresenta sozinho: println chama o toString() sobreposto.
        for (Item item : servico.listarAcervo()) {
            System.out.println("  " + item);
        }
    }

    private static void listarEmprestimosEmAberto(ServicoEmprestimo servico) {
        System.out.println("Emprestimos em aberto:");
        if (servico.listarEmprestimosEmAberto().isEmpty()) {
            System.out.println("  (nenhum)");
        }
        for (Emprestimo emprestimo : servico.listarEmprestimosEmAberto()) {
            System.out.println("  " + emprestimo);
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }
}
