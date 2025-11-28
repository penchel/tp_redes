package servidor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import java.net.*;

public class Servidor {

    public static List<Usuario> usuarios = new ArrayList<>();
    public static Map<String, Conversa> conversas = new HashMap<>();
    public static Map<String, Set<String>> contatosPorUsuario = new HashMap<>();

    // Mapas para gerenciar chamadas (Sinalização)
    // Key: Destinatario, Value: "Remetente:IP:Porta"
    public static Map<String, String> chamadasPendentes = new HashMap<>();
    // Key: Remetente, Value: "Status:IP:Porta" (Status = ACEITO, REJEITADO)
    public static Map<String, String> respostasChamada = new HashMap<>();

    private static final String ARQUIVO_USUARIOS = "usuarios.txt";
    private static int porta = 6790;

    private static final String ARQUIVO_CONTATOS = "contatos.txt";

    public static void main(String[] args) throws Exception {

        // Carrega usuários e contatos
        carregarUsuarios();
        carregarContatos();

        // Se não tiver ninguém (primeira vez), cria os padrões
        if (usuarios.isEmpty()) {
            usuarios.add(new Usuario("admin", "1234"));
            usuarios.add(new Usuario("andre", "senha"));
            usuarios.add(new Usuario("maria", "abc"));
            salvarUsuarios();
        }

        try (ServerSocket server = new ServerSocket(porta)) {
            System.out.println("Servidor rodando na porta " + porta);

            while (true) {
                Socket conexao = server.accept();
                System.out.println("Cliente conectado!");

                new Thread(new ManipuladorCliente(conexao)).start();
            }
        }
    }

    // =====================================================
    // MÉTODO AUTENTICAR
    // =====================================================
    public static boolean autenticar(String apelido, String senha) {
        for (Usuario u : usuarios) {
            if (u.getApelido().equals(apelido)) {
                return u.verificarSenha(senha);
            }
        }
        return false;
    }

    // =====================================================
    // Armazenamento de mensagens em memória
    // =====================================================
    public static synchronized void salvarMensagem(String usuarioA, String usuarioB, String mensagem) {
        String chave = construirChaveConversa(usuarioA, usuarioB);
        Conversa conversa = conversas.get(chave);
        if (conversa == null) {
            conversa = new Conversa();
            conversas.put(chave, conversa);
        }
        conversa.enviarMensagem(usuarioA, mensagem);
    }

    public static synchronized List<Mensagem> obterMensagens(String usuarioA, String usuarioB) {
        String chave = construirChaveConversa(usuarioA, usuarioB);
        Conversa conversa = conversas.get(chave);
        if (conversa == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(conversa.getMensagens());
    }

    // =====================================================
    // Cadastro de usuário em memória
    // =====================================================
    public static synchronized boolean registrar(String apelido, String senha) {
        for (Usuario u : usuarios) {
            if (u.getApelido().equals(apelido)) {
                return false; // já existe
            }
        }
        usuarios.add(new Usuario(apelido, senha));
        salvarUsuarios(); // Salva no arquivo
        return true;
    }

    // =====================================================
    // Contatos em memória
    // =====================================================
    public static synchronized boolean adicionarContato(String dono, String contato) {
        if (dono == null || contato == null || dono.equals(contato))
            return false;
        Set<String> contatos = contatosPorUsuario.get(dono);
        if (contatos == null) {
            contatos = new HashSet<>();
            contatosPorUsuario.put(dono, contatos);
        }
        boolean adicionou = contatos.add(contato);
        if (adicionou) {
            salvarContatos();
        }
        return adicionou;
    }

    public static synchronized List<String> listarContatos(String dono) {
        Set<String> contatos = contatosPorUsuario.get(dono);
        if (contatos == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(contatos);
    }

    private static String construirChaveConversa(String usuarioA, String usuarioB) {
        // chave estável ordenada alfabeticamente: apelido1:apelido2
        return (usuarioA.compareTo(usuarioB) <= 0)
                ? usuarioA + ":" + usuarioB
                : usuarioB + ":" + usuarioA;
    }

    // =====================================================
    // PERSISTÊNCIA DE USUÁRIOS
    // =====================================================
    private static void carregarUsuarios() {
        java.io.File file = new java.io.File(ARQUIVO_USUARIOS);
        if (!file.exists())
            return;

        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();
                String[] partes = linha.split(":");
                if (partes.length == 2) {
                    usuarios.add(new Usuario(partes[0], partes[1]));
                }
            }
            System.out.println("Usuários carregados: " + usuarios.size());
        } catch (Exception e) {
            System.out.println("Erro ao carregar usuários: " + e.getMessage());
        }
    }

    private static void salvarUsuarios() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(ARQUIVO_USUARIOS)) {
            for (Usuario u : usuarios) {
                writer.println(u.getApelido() + ":" + u.getSenha());
            }
        } catch (Exception e) {
            System.out.println("Erro ao salvar usuários: " + e.getMessage());
        }
    }

    // =====================================================
    // PERSISTÊNCIA DE CONTATOS
    // =====================================================
    private static void carregarContatos() {
        java.io.File file = new java.io.File(ARQUIVO_CONTATOS);
        if (!file.exists())
            return;

        try (java.util.Scanner scanner = new java.util.Scanner(file)) {
            while (scanner.hasNextLine()) {
                String linha = scanner.nextLine();
                String[] partes = linha.split(":");
                if (partes.length == 2) {
                    String dono = partes[0];
                    String contato = partes[1];

                    Set<String> lista = contatosPorUsuario.get(dono);
                    if (lista == null) {
                        lista = new HashSet<>();
                        contatosPorUsuario.put(dono, lista);
                    }
                    lista.add(contato);
                }
            }
            System.out.println("Contatos carregados.");
        } catch (Exception e) {
            System.out.println("Erro ao carregar contatos: " + e.getMessage());
        }
    }

    private static void salvarContatos() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(ARQUIVO_CONTATOS)) {
            for (Map.Entry<String, Set<String>> entry : contatosPorUsuario.entrySet()) {
                String dono = entry.getKey();
                for (String contato : entry.getValue()) {
                    writer.println(dono + ":" + contato);
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao salvar contatos: " + e.getMessage());
        }
    }
}

class Usuario {
    private String apelido;
    private String senha;

    public Usuario(String apelido, String senha) {
        this.apelido = apelido;
        this.senha = senha;
    }

    public String getApelido() {
        return apelido;
    }

    public String getSenha() {
        return senha;
    }

    public boolean verificarSenha(String senhaDigitada) {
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

    public String getRemetente() {
        return remetente;
    }

    public String getConteudo() {
        return conteudo;
    }

    public long getTimestamp() {
        return timestamp;
    }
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
