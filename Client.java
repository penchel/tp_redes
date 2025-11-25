import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Client {

    public static void sendMessagetoServer(String msg) throws Exception {

        Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

        OutputStreamWriter writer = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
        writer.write(msg + "\n");
        writer.flush();

        socket.close();
    }

    public static List<String> fetchHistory(String userA, String userB) throws Exception {
        Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        out.println("HISTORY " + userA + " " + userB);

        List<String> mensagens = new ArrayList<>();
        String linha;
        while ((linha = in.readLine()) != null) {
            if (linha.equals("END")) break;
            if (linha.startsWith("MSG ")) {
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

    public static String register(String user, String pass) throws Exception {
        Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        out.println("REGISTER " + user + " " + pass);

        String response = in.readLine();
        socket.close();
        return response;
    }

    public static String addContact(String owner, String contato) throws Exception {
        Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        out.println("ADD_CONTACT " + owner + " " + contato);

        String response = in.readLine();
        socket.close();
        return response;
    }

    public static List<String> listContacts(String owner) throws Exception {
        Socket socket = new Socket(Config.IP_SERVIDOR, Config.PORTA_SERVIDOR);

        PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

        out.println("LIST_CONTACTS " + owner);

        List<String> contatos = new ArrayList<>();
        String linha;
        while ((linha = in.readLine()) != null) {
            if (linha.equals("END")) break;
            if (linha.startsWith("CONTACT ")) {
                contatos.add(linha.substring("CONTACT ".length()));
            }
        }

        socket.close();
        return contatos;
    }
}
