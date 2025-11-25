import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

class ClientHandler implements Runnable {

    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            // Lê a linha enviada pelo cliente
            String linha = in.readLine();
            System.out.println("Recebido: " + linha);

            if (linha != null && linha.startsWith("LOGIN")) {

                String[] partes = linha.split(" ");

                if (partes.length == 3) {
                    String user = partes[1];
                    String senha = partes[2];

                    if (Server.authenticate(user, senha)) {
                        out.println("OK");
                    } else {
                        out.println("FAIL");
                    }
                } else {
                    out.println("FAIL");
                }
            }
            else if (linha != null && linha.startsWith("MSG")) {

                // formato esperado: MSG remetente destinatario mensagem...
                String[] partes = linha.split(" ", 4);

                if (partes.length == 4) {
                    String remetente = partes[1];
                    String destinatario = partes[2];
                    String mensagem = partes[3];

                    System.out.println("Mensagem recebida de " + remetente + " para " + destinatario + ": " + mensagem);
                    
                    // salva a mensagem em memória na conversa dos dois usuários
                    Server.saveMessage(remetente, destinatario, mensagem);

                    out.println("MSG_RECEBIDA");
                } else {
                    out.println("ERROR_FORMATO_MSG");
                }
            }
            else if (linha != null && linha.startsWith("ADD_CONTACT")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String owner = partes[1];
                    String contato = partes[2];
                    boolean added = Server.addContact(owner, contato);
                    out.println(added ? "OK" : "EXISTS_OR_INVALID");
                } else {
                    out.println("FAIL");
                }
            }
            else if (linha != null && linha.startsWith("LIST_CONTACTS")) {
                String[] partes = linha.split(" ", 2);
                if (partes.length == 2) {
                    String owner = partes[1];
                    for (String contato : Server.listContacts(owner)) {
                        out.println("CONTACT " + contato);
                    }
                    out.println("END");
                } else {
                    out.println("FAIL");
                }
            }
            else if (linha != null && linha.startsWith("REGISTER")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String user = partes[1];
                    String senha = partes[2];
                    if (Server.register(user, senha)) {
                        out.println("OK");
                    } else {
                        out.println("USER_EXISTS");
                    }
                } else {
                    out.println("FAIL");
                }
            }
            else if (linha != null && linha.startsWith("HISTORY")) {
                String[] partes = linha.split(" ", 3);
                if (partes.length == 3) {
                    String userA = partes[1];
                    String userB = partes[2];

                    for (Mensagem m : Server.getMessages(userA, userB)) {
                        out.println("MSG " + m.getRemetente() + " " + m.getConteudo());
                    }
                    out.println("END");
                } else {
                    out.println("ERROR_FORMATO_HISTORY");
                }
            }
            else {
                out.println("FAIL");
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
