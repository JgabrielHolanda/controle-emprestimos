import laboratorio.MontadorSistema;

class Verificar {
    public static void main(String[] args) throws Exception {
        var sistema = MontadorSistema.montar();
        sistema.carregarDados();
        String pessoa = "202615029002";
        String[] itens = {"PAT-1001", "PAT-2001", "PAT-3001"};
        int[][] multas = {{0, 5, 10, 15}, {0, 10, 25, 45}, {0, 0, 0, 0}};
        for (int i = 0; i < itens.length; i++) {
            for (int dias = 0; dias <= 3; dias++) {
                var retirada = sistema.registrarEmprestimo(itens[i], pessoa);
                try {
                    sistema.registrarEmprestimo(itens[i], pessoa);
                    throw new AssertionError("Emprestimo duplicado aceito");
                } catch (laboratorio.modelo.ItemJaEmprestadoException esperado) {
                    // O equipamento continua emprestado.
                }
                var data = retirada.getDataPrevista().plusDays(dias);
                var valor = sistema.registrarDevolucao(retirada, data);
                if (valor != multas[i][dias])
                    throw new AssertionError(itens[i] + " atraso " + dias + " multa " + valor);
                try {
                    sistema.registrarDevolucao(retirada, data);
                    throw new AssertionError("Devolucao duplicada aceita");
                } catch (IllegalStateException esperado) {
                    // O equipamento ja foi devolvido.
                }
            }
        }
        if (!sistema.listarEmprestimosEmAberto().isEmpty())
            throw new AssertionError("Retiradas pendentes");
        System.out.println("OK - 12 cenarios de multa e bloqueios de duplicidade.");
    }
}
