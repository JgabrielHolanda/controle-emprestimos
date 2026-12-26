package laboratorio;

import laboratorio.modelo.CatalogoTiposItem;
import laboratorio.modelo.IsencaoMulta;
import laboratorio.modelo.KitComponentes;
import laboratorio.modelo.MultaFixaPorDia;
import laboratorio.modelo.MultaProgressiva;
import laboratorio.modelo.Notebook;
import laboratorio.modelo.Projetor;
import laboratorio.modelo.RegraMulta;
import laboratorio.persistencia.Repositorio;
import laboratorio.persistencia.RepositorioArquivoTexto;
import laboratorio.servico.ServicoEmprestimo;

/**
 * Monta o sistema: é o ÚNICO lugar que escolhe as implementações concretas
 * (qual regra de multa cada tipo usa, qual repositório, quais arquivos).
 * Terminal e interface gráfica usam este mesmo montador.
 */
public final class MontadorSistema {

    private static final String ARQUIVO_ACERVO = "dados/acervo.csv";
    private static final String ARQUIVO_PESSOAS = "dados/pessoas.csv";

    private static final double MULTA_NOTEBOOK_POR_DIA = 5.0;
    private static final double MULTA_PROJETOR_PRIMEIRO_DIA = 10.0;
    private static final double MULTA_PROJETOR_INCREMENTO = 5.0;

    private MontadorSistema() {
        // classe só com método estático; não precisa ser instanciada
    }

    public static ServicoEmprestimo montar() {
        RegraMulta multaNotebook = new MultaFixaPorDia(MULTA_NOTEBOOK_POR_DIA);
        RegraMulta multaProjetor = new MultaProgressiva(MULTA_PROJETOR_PRIMEIRO_DIA, MULTA_PROJETOR_INCREMENTO);
        RegraMulta semMulta = new IsencaoMulta();

        // Cada tipo é registrado uma vez, já com a sua regra de multa.
        CatalogoTiposItem catalogo = new CatalogoTiposItem();
        catalogo.registrar(Notebook.TIPO,
                (patrimonio, descricao) -> new Notebook(patrimonio, descricao, multaNotebook));
        catalogo.registrar(Projetor.TIPO,
                (patrimonio, descricao) -> new Projetor(patrimonio, descricao, multaProjetor));
        catalogo.registrar(KitComponentes.TIPO,
                (patrimonio, descricao) -> new KitComponentes(patrimonio, descricao, semMulta));

        Repositorio repositorio = new RepositorioArquivoTexto(ARQUIVO_ACERVO, ARQUIVO_PESSOAS, catalogo);
        return new ServicoEmprestimo(repositorio, catalogo);
    }
}
