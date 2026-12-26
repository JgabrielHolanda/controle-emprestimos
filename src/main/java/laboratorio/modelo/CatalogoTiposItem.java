package laboratorio.modelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementação da fábrica: um mapa "nome do tipo" -> "quem sabe criar".
 * Não há if nem switch perguntando o tipo: o programa principal registra
 * cada tipo uma vez, já com a sua regra de multa.
 */
public class CatalogoTiposItem implements FabricaItens {

    private final Map<String, CriadorItem> criadoresPorTipo = new LinkedHashMap<>();

    public void registrar(String tipo, CriadorItem criador) {
        if (tipo == null || tipo.isBlank() || criador == null) {
            throw new IllegalArgumentException("Tipo e criador sao obrigatorios.");
        }
        criadoresPorTipo.put(tipo.trim(), criador);
    }

    @Override
    public Item criar(String tipo, String patrimonio, String descricao) {
        if (tipo == null || !criadoresPorTipo.containsKey(tipo.trim())) {
            throw new IllegalArgumentException("Tipo de item desconhecido: " + tipo);
        }
        CriadorItem criador = criadoresPorTipo.get(tipo.trim());
        return criador.criar(patrimonio, descricao);
    }

    @Override
    public List<String> listarTipos() {
        return new ArrayList<>(criadoresPorTipo.keySet());
    }
}
