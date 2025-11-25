import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    public static List<Usuario> usuarios = new ArrayList<>();
    public static Map<String, Conversa> conversas = new HashMap<>();
    public static Map<String, Set<String>> contatosPorUsuario = new HashMap<>();
    private static int porta = 6790;

    public static void main(String[] args) throws Exception {

        // Usuários cadastrados manualmente
        usuarios.add(new Usuario("admin", "1234"));
        usuarios.add(new Usuario("andre", "senha"));
        usuarios.add(new Usuario("maria", "abc"));

        ServerSocket server = new ServerSocket(porta);
        System.out.println("Servidor rodando na porta " + porta);

        while (true) {
            Socket conexao = server.accept();
            System.out.println("Cliente conectado!");

            new Thread(new ClientHandler(conexao)).start();
        }
    }

    // =====================================================
    // MÉTODO AUTHENTICATE
    // =====================================================
    public static boolean authenticate(String nickname, String senha) {
        for (Usuario u : usuarios) {
            if (u.getNickname().equals(nickname)) {
                return u.verifySenha(senha);
            }
        }
        return false;
    }

    // =====================================================
    // Armazenamento de mensagens em memória
    // =====================================================
    public static synchronized void saveMessage(String userA, String userB, String mensagem) {
        String key = buildConversationKey(userA, userB);
        Conversa conversa = conversas.get(key);
        if (conversa == null) {
            conversa = new Conversa();
            conversas.put(key, conversa);
        }
        conversa.enviarMensagem(userA, mensagem);
    }

    public static synchronized List<Mensagem> getMessages(String userA, String userB) {
        String key = buildConversationKey(userA, userB);
        Conversa conversa = conversas.get(key);
        if (conversa == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(conversa.getMensagens());
    }

    // =====================================================
    // Cadastro de usuário em memória
    // =====================================================
    public static synchronized boolean register(String nickname, String senha) {
        for (Usuario u : usuarios) {
            if (u.getNickname().equals(nickname)) {
                return false; // já existe
            }
        }
        usuarios.add(new Usuario(nickname, senha));
        return true;
    }

    // =====================================================
    // Contatos em memória
    // =====================================================
    public static synchronized boolean addContact(String owner, String contato) {
        if (owner == null || contato == null || owner.equals(contato)) return false;
        Set<String> contatos = contatosPorUsuario.get(owner);
        if (contatos == null) {
            contatos = new HashSet<>();
            contatosPorUsuario.put(owner, contatos);
        }
        return contatos.add(contato);
    }

    public static synchronized List<String> listContacts(String owner) {
        Set<String> contatos = contatosPorUsuario.get(owner);
        if (contatos == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(contatos);
    }

    private static String buildConversationKey(String userA, String userB) {
        // chave estável ordenada alfabeticamente: nickname1:nickname2
        return (userA.compareTo(userB) <= 0)
                ? userA + ":" + userB
                : userB + ":" + userA;
    }
}


class Usuario {
    private String nickname;
    private String senha;

    public Usuario(String nickname, String senha) {
        this.nickname = nickname;
        this.senha = senha;
    }

    public String getNickname() { return nickname; }
    public String getSenha() { return senha; }

    public boolean verifySenha(String senhaDigitada) {
        return this.senha.equals(senhaDigitada);
    }
}

class Mensagem {
    private String remetente;
    private String conteudo;
    private long timestamp;

    public Mensagem(String remetente, String conteudo) {
        this.remetente = remetente;
        this.conteudo = conteudo;
        this.timestamp = System.currentTimeMillis();
    }

    public String getRemetente() { return remetente; }
    public String getConteudo() { return conteudo; }
    public long getTimestamp() { return timestamp; }
}

class Conversa {
    private List<Mensagem> mensagens = new ArrayList<>();

    public void enviarMensagem(String remetente, String conteudo) {
        mensagens.add(new Mensagem(remetente, conteudo));
    }

    public List<Mensagem> getMensagens() {
        return mensagens;
    }
}
