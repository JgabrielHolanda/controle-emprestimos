package laboratorio.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import laboratorio.modelo.FabricaItens;
import laboratorio.modelo.Item;
import laboratorio.modelo.Pessoa;

/**
 * Lê e grava os arquivos de texto da pasta dados, com BufferedReader,
 * split(";") e BufferedWriter. Linhas em branco e iniciadas por # são
 * ignoradas. Linhas fora do formato também são ignoradas, mas ficam
 * registradas como aviso para a tela mostrar ao usuário.
 */
public class RepositorioArquivoTexto implements Repositorio {

    private static final String SEPARADOR = ";";
    private static final String MARCADOR_COMENTARIO = "#";
    private static final int CAMPOS_ACERVO = 3;
    private static final int CAMPOS_PESSOA = 2;

    private final String caminhoAcervo;
    private final String caminhoPessoas;
    private final FabricaItens fabricaItens;
    private final List<String> avisos = new ArrayList<>();

    public RepositorioArquivoTexto(String caminhoAcervo, String caminhoPessoas, FabricaItens fabricaItens) {
        if (caminhoAcervo == null || caminhoPessoas == null || fabricaItens == null) {
            throw new IllegalArgumentException("Caminhos dos arquivos e fabrica de itens sao obrigatorios.");
        }
        this.caminhoAcervo = caminhoAcervo;
        this.caminhoPessoas = caminhoPessoas;
        this.fabricaItens = fabricaItens;
    }

    @Override
    public List<Item> carregarAcervo() throws ArquivoDadosException {
        avisos.clear();
        List<Item> acervo = new ArrayList<>();
        for (LinhaArquivo linha : lerLinhasUteis(caminhoAcervo)) {
            String[] campos = linha.texto.split(SEPARADOR);
            if (campos.length != CAMPOS_ACERVO) {
                registrarAviso(caminhoAcervo, linha, "esperados 3 campos (tipo;patrimonio;descricao)");
                continue;
            }
            try {
                acervo.add(fabricaItens.criar(campos[0], campos[1], campos[2]));
            } catch (IllegalArgumentException erro) {
                registrarAviso(caminhoAcervo, linha, erro.getMessage());
            }
        }
        return acervo;
    }

    @Override
    public List<Pessoa> carregarPessoas() throws ArquivoDadosException {
        List<Pessoa> pessoas = new ArrayList<>();
        for (LinhaArquivo linha : lerLinhasUteis(caminhoPessoas)) {
            String[] campos = linha.texto.split(SEPARADOR);
            if (campos.length != CAMPOS_PESSOA) {
                registrarAviso(caminhoPessoas, linha, "esperados 2 campos (matricula;nome)");
                continue;
            }
            try {
                pessoas.add(new Pessoa(campos[0], campos[1]));
            } catch (IllegalArgumentException erro) {
                registrarAviso(caminhoPessoas, linha, erro.getMessage());
            }
        }
        return pessoas;
    }

    @Override
    public void salvarAcervo(List<Item> acervo) throws ArquivoDadosException {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(caminhoAcervo, StandardCharsets.UTF_8))) {
            escritor.write("# Acervo do laboratorio");
            escritor.newLine();
            escritor.write("# Uma linha por item, com os campos separados por ponto e virgula.");
            escritor.newLine();
            escritor.write("# Linhas que comecam com # sao comentarios e devem ser ignoradas pelo programa.");
            escritor.newLine();
            escritor.write("#");
            escritor.newLine();
            escritor.write("# tipo;patrimonio;descricao");
            escritor.newLine();
            for (Item item : acervo) {
                escritor.write(item.paraLinhaArquivo());
                escritor.newLine();
            }
        } catch (IOException erro) {
            throw new ArquivoDadosException("Nao foi possivel gravar o arquivo " + caminhoAcervo
                    + ": " + erro.getMessage(), erro);
        }
    }

    @Override
    public List<String> getAvisosUltimaLeitura() {
        return new ArrayList<>(avisos);
    }

    /** Lê o arquivo e devolve só as linhas que têm dados, com o número de cada uma. */
    private List<LinhaArquivo> lerLinhasUteis(String caminho) throws ArquivoDadosException {
        List<LinhaArquivo> linhas = new ArrayList<>();
        try (BufferedReader leitor = new BufferedReader(new FileReader(caminho, StandardCharsets.UTF_8))) {
            String texto;
            int numero = 0;
            while ((texto = leitor.readLine()) != null) {
                numero++;
                String limpo = texto.strip();
                if (limpo.isEmpty() || limpo.startsWith(MARCADOR_COMENTARIO)) {
                    continue;
                }
                linhas.add(new LinhaArquivo(numero, limpo));
            }
        } catch (FileNotFoundException erro) {
            throw new ArquivoDadosException("Arquivo de dados nao encontrado: " + caminho
                    + ". Verifique se a pasta dados esta junto do projeto.", erro);
        } catch (IOException erro) {
            throw new ArquivoDadosException("Erro ao ler o arquivo " + caminho + ": " + erro.getMessage(), erro);
        }
        return linhas;
    }

    private void registrarAviso(String caminho, LinhaArquivo linha, String motivo) {
        avisos.add(caminho + ", linha " + linha.numero + " ignorada (" + motivo + "): " + linha.texto);
    }

    /** Uma linha lida do arquivo, guardando o número para a mensagem de aviso. */
    private static class LinhaArquivo {
        private final int numero;
        private final String texto;

        private LinhaArquivo(int numero, String texto) {
            this.numero = numero;
            this.texto = texto;
        }
    }
}
