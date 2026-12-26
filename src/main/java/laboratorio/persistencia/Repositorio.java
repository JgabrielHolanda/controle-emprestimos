package laboratorio.persistencia;

import java.util.List;

import laboratorio.modelo.Item;
import laboratorio.modelo.Pessoa;

/**
 * O que o serviço precisa da persistência. O serviço conhece só esta
 * interface; se um dia os dados forem para outro lugar, basta outra
 * implementação, sem mexer no serviço.
 */
public interface Repositorio {

    List<Item> carregarAcervo() throws ArquivoDadosException;

    List<Pessoa> carregarPessoas() throws ArquivoDadosException;

    void salvarAcervo(List<Item> acervo) throws ArquivoDadosException;

    /** Linhas ignoradas na última leitura, com o motivo, para avisar o usuário. */
    List<String> getAvisosUltimaLeitura();
}
