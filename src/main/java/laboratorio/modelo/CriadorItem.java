package laboratorio.modelo;

/** Sabe criar um tipo específico de item. Cada tipo registrado no catálogo tem o seu. */
public interface CriadorItem {

    Item criar(String patrimonio, String descricao);
}
