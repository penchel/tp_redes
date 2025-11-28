package cliente;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ClienteServico {

    public static void enviarMensagemServidor(String msg) throws Exception {

        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

        OutputStreamWriter escritor = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
        escritor.write(msg + "\n");
        escritor.flush();

        socket.close();
    }

    public static List<String> buscarHistorico(String usuarioA, String usuarioB) throws Exception {
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("HISTORICO " + usuarioA + " " + usuarioB);

        List<String> mensagens = new ArrayList<>();
        String linha;
        while ((linha = entrada.readLine()) != null) {
            if (linha.equals("FIM"))
                break;
            if (linha.startsWith("MENSAGEM ")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String remetente = partes[1];
                    String conteudo = partes[2];
                    mensagens.add(remetente + ": " + conteudo);
                }
            }
        }

        socket.close();
        return mensagens;
    }

    public static String registrar(String usuario, String senha) throws Exception {
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("REGISTRAR " + usuario + " " + senha);

        String resposta = entrada.readLine();
        socket.close();
        return resposta;
    }

    public static String adicionarContato(String dono, String contato) throws Exception {
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("ADICIONAR_CONTATO " + dono + " " + contato);

        String resposta = entrada.readLine();
        socket.close();
        return resposta;
    }

    public static List<String> listarContatos(String dono) throws Exception {
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("LISTAR_CONTATOS " + dono);

        List<String> contatos = new ArrayList<>();
        String linha;
        while ((linha = entrada.readLine()) != null) {
            if (linha.equals("FIM"))
                break;
            if (linha.startsWith("CONTATO ")) {
                contatos.add(linha.substring("CONTATO ".length()));
            }
        }

        socket.close();
        return contatos;
    }

    public static String ligar(String remetente, String destinatario, String ip, int porta) throws Exception {
        return enviarComando("LIGAR " + remetente + " " + destinatario + " " + ip + " " + porta);
    }

    public static String aceitar(String aceitante, String solicitante, String ip, int porta) throws Exception {
        return enviarComando("ACEITAR " + aceitante + " " + solicitante + " " + ip + " " + porta);
    }

    public static String rejeitar(String rejeitante, String solicitante) throws Exception {
        return enviarComando("REJEITAR " + rejeitante + " " + solicitante);
    }

    public static String verificarChamadas(String usuario) throws Exception {
        return enviarComando("VERIFICAR_CHAMADAS " + usuario);
    }

    public static String verificarStatusChamada(String usuario) throws Exception {
        return enviarComando("VERIFICAR_STATUS_CHAMADA " + usuario);
    }

    public static String desligar(String remetente, String destinatario) throws Exception {
        return enviarComando("DESLIGAR " + remetente + " " + destinatario);
    }

    private static String enviarComando(String comando) throws Exception {
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);
        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println(comando);
        String resposta = entrada.readLine();

        socket.close();
        return resposta;
    }
}
