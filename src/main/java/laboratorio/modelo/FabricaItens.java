package laboratorio.modelo;

import java.util.List;

/**
 * Cria itens a partir do nome do tipo (texto vindo do arquivo ou do
 * ComboBox da tela). É interface para que o serviço e o repositório dependam
 * do contrato, e não da classe concreta.
 */
public interface FabricaItens {

    Item criar(String tipo, String patrimonio, String descricao);

    List<String> listarTipos();
}
