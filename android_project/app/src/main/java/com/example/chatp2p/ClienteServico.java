package com.example.chatp2p;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ClienteServico {

    public static String login(String usuario, String senha) throws Exception {
        return enviarComando("LOGIN " + usuario + " " + senha);
    }

    public static String registrar(String usuario, String senha) throws Exception {
        return enviarComando("REGISTRAR " + usuario + " " + senha);
    }

    public static List<String> listarContatos(String usuario) throws Exception {
        List<String> contatos = new ArrayList<>();
        String resposta = enviarComando("LISTAR_CONTATOS " + usuario);

        // A resposta vem em várias linhas, mas aqui simplificamos para ler tudo de uma
        // vez
        // O servidor manda "CONTATO nome" várias vezes e depois "FIM"
        // Como o enviarComando abre e fecha socket, precisamos adaptar o servidor ou o
        // cliente
        // O servidor atual fecha a conexão após CADA comando.
        // Para LISTAR_CONTATOS, ele manda várias linhas. O enviarComando precisa ler
        // todas.

        return contatos;
    }

    // Versão adaptada para ler múltiplas linhas
    public static List<String> listarContatosCompleto(String usuario) throws Exception {
        List<String> contatos = new ArrayList<>();
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);
        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("LISTAR_CONTATOS " + usuario);

        String linha;
        while ((linha = entrada.readLine()) != null) {
            if (linha.equals("FIM"))
                break;
            if (linha.startsWith("CONTATO ")) {
                contatos.add(linha.substring(8));
            }
        }
        socket.close();
        return contatos;
    }

    public static String adicionarContato(String dono, String contato) throws Exception {
        return enviarComando("ADICIONAR_CONTATO " + dono + " " + contato);
    }

    public static void enviarMensagem(String remetente, String destinatario, String mensagem) throws Exception {
        enviarComando("MENSAGEM " + remetente + " " + destinatario + " " + mensagem);
    }

    public static List<String> obterHistorico(String usuarioA, String usuarioB) throws Exception {
        List<String> historico = new ArrayList<>();
        Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);
        PrintWriter saida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true);
        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        saida.println("HISTORICO " + usuarioA + " " + usuarioB);

        String linha;
        while ((linha = entrada.readLine()) != null) {
            if (linha.equals("FIM"))
                break;
            if (linha.startsWith("MENSAGEM ")) {
                historico.add(linha.substring(9));
            }
        }
        socket.close();
        return historico;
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

    public static String desligar(String remetente, String destinatario) throws Exception {
        return enviarComando("DESLIGAR " + remetente + " " + destinatario);
    }

    public static String verificarChamadas(String usuario) throws Exception {
        return enviarComando("VERIFICAR_CHAMADAS " + usuario);
    }

    public static String verificarStatusChamada(String usuario) throws Exception {
        return enviarComando("VERIFICAR_STATUS_CHAMADA " + usuario);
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
