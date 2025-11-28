package servidor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

class ManipuladorCliente implements Runnable {

    private Socket socket;

    public ManipuladorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            // Lê a linha enviada pelo cliente
            String linha = entrada.readLine();
            System.out.println("Recebido: " + linha);

            if (linha != null && linha.startsWith("LOGIN")) {

                String[] partes = linha.split(" ");

                if (partes.length == 3) {
                    String usuario = partes[1];
                    String senha = partes[2];

                    if (Servidor.autenticar(usuario, senha)) {
                        saida.println("OK");
                    } else {
                        saida.println("FALHA");
                    }
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("MENSAGEM")) {

                // formato esperado: MENSAGEM remetente destinatario mensagem...
                String[] partes = linha.split(" ", 4);

                if (partes.length == 4) {
                    String remetente = partes[1];
                    String destinatario = partes[2];
                    String mensagem = partes[3];

                    System.out.println("Mensagem recebida de " + remetente + " para " + destinatario + ": " + mensagem);

                    // salva a mensagem em memória na conversa dos dois usuários
                    Servidor.salvarMensagem(remetente, destinatario, mensagem);

                    saida.println("MENSAGEM_RECEBIDA");
                } else {
                    saida.println("ERRO_FORMATO_MSG");
                }
            } else if (linha != null && linha.startsWith("ADICIONAR_CONTATO")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String dono = partes[1];
                    String contato = partes[2];
                    boolean adicionado = Servidor.adicionarContato(dono, contato);
                    saida.println(adicionado ? "OK" : "EXISTE_OU_INVALIDO");
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("LISTAR_CONTATOS")) {
                String[] partes = linha.split(" ", 2);
                if (partes.length == 2) {
                    String dono = partes[1];
                    for (String contato : Servidor.listarContatos(dono)) {
                        saida.println("CONTATO " + contato);
                    }
                    saida.println("FIM");
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("REGISTRAR")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String usuario = partes[1];
                    String senha = partes[2];
                    if (Servidor.registrar(usuario, senha)) {
                        saida.println("OK");
                    } else {
                        saida.println("USUARIO_EXISTE");
                    }
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("HISTORICO")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String usuarioA = partes[1];
                    String usuarioB = partes[2];

                    for (Mensagem m : Servidor.obterMensagens(usuarioA, usuarioB)) {
                        saida.println("MENSAGEM " + m.getRemetente() + " " + m.getConteudo());
                    }
                    saida.println("FIM");
                } else {
                    saida.println("ERRO_FORMATO_HISTORICO");
                }
            } else if (linha != null && linha.startsWith("LIGAR")) {
                String[] partes = linha.split(" ", 5);
                if (partes.length == 5) {
                    String remetente = partes[1];
                    String destinatario = partes[2];
                    String ip = partes[3];
                    String porta = partes[4];

                    // Armazena a intenção de chamada para o destinatário ver
                    Servidor.chamadasPendentes.put(destinatario, remetente + ":" + ip + ":" + porta);
                    // Limpa qualquer resposta anterior
                    Servidor.respostasChamada.remove(remetente);

                    saida.println("OK_AGUARDANDO");
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("ACEITAR")) {
                String[] partes = linha.split(" ", 5);
                if (partes.length == 5) {
                    String aceitante = partes[1]; // Quem aceitou (B)
                    String solicitante = partes[2]; // Quem chamou (A)
                    String ip = partes[3];
                    String porta = partes[4];

                    // Remove a pendência
                    Servidor.chamadasPendentes.remove(aceitante);
                    // Avisa o solicitante que foi aceito
                    Servidor.respostasChamada.put(solicitante, "ACEITO:" + ip + ":" + porta);

                    saida.println("OK");
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("REJEITAR")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String rejeitante = partes[1];
                    String solicitante = partes[2];

                    Servidor.chamadasPendentes.remove(rejeitante);
                    Servidor.respostasChamada.put(solicitante, "REJEITADO:0:0");

                    saida.println("OK");
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("VERIFICAR_CHAMADAS")) {
                String[] partes = linha.split(" ", 2);
                if (partes.length == 2) {
                    String usuario = partes[1];
                    String info = Servidor.chamadasPendentes.get(usuario);
                    if (info != null) {
                        // info = "Remetente:IP:Porta"
                        String[] dados = info.split(":");
                        saida.println("CHAMADA_DE " + dados[0] + " " + dados[1] + " " + dados[2]);
                    } else {
                        saida.println("NENHUMA");
                    }
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("VERIFICAR_STATUS_CHAMADA")) {
                String[] partes = linha.split(" ", 2);
                if (partes.length == 2) {
                    String usuario = partes[1];
                    String info = Servidor.respostasChamada.get(usuario);
                    if (info != null) {
                        // info = "Status:IP:Porta"
                        String[] dados = info.split(":");
                        saida.println("STATUS " + dados[0] + " " + dados[1] + " " + dados[2]);
                        // Se já leu o resultado final, pode limpar?
                        // Melhor limpar só se for REJEITADO ou se o cliente confirmar.
                        // Por simplicidade, mantemos por enquanto ou limpamos se for REJEITADO.
                        if (dados[0].equals("REJEITADO")) {
                            Servidor.respostasChamada.remove(usuario);
                        }
                    } else {
                        saida.println("AGUARDANDO");
                    }
                } else {
                    saida.println("FALHA");
                }
            } else if (linha != null && linha.startsWith("DESLIGAR")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String remetente = partes[1];
                    String destinatario = partes[2];

                    // Avisa o destinatário que foi desligado
                    Servidor.chamadasPendentes.put(destinatario, "DESLIGAR:" + remetente + ":0");
                    // Limpa status
                    Servidor.respostasChamada.remove(remetente);
                    Servidor.respostasChamada.remove(destinatario);

                    saida.println("OK");
                } else {
                    saida.println("FALHA");
                }
            } else {
                saida.println("FALHA");
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
