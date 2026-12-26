package laboratorio.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

/** Caixas de diálogo (Alert) usadas pelas janelas: informação, atenção, erro e confirmação. */
public final class Avisos {

    private Avisos() {
        // só métodos estáticos
    }

    public static void mostrarInformacao(String mensagem) {
        mostrar(AlertType.INFORMATION, "Operacao concluida", mensagem);
    }

    public static void mostrarAtencao(String mensagem) {
        mostrar(AlertType.WARNING, "Atencao", mensagem);
    }

    public static void mostrarErro(String mensagem) {
        mostrar(AlertType.ERROR, "Erro", mensagem);
    }

    /** Pergunta antes de uma ação que não pode ser desfeita. Devolve true se o usuário confirmou. */
    public static boolean confirmar(String pergunta) {
        Alert alerta = new Alert(AlertType.CONFIRMATION, pergunta, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmacao");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(resposta -> resposta == ButtonType.OK).isPresent();
    }

    private static void mostrar(AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
