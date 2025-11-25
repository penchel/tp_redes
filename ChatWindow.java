import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

class ChatWindow extends JFrame {

    private JTextArea chatArea;
    private JTextField inputField;
    private String currentUser;
    private String contactName;
    public ChatWindow(String currentUser, String contactName) {
        this.currentUser =currentUser;
        this.contactName = contactName;
        setTitle("Chat with " + contactName);
        setSize(400, 500);
        setLocationRelativeTo(null);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(chatArea);

        inputField = new JTextField();
        inputField.addActionListener(e -> sendMessage());

        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
        add(inputField, BorderLayout.SOUTH);

        loadHistory();

        setVisible(true);
    }

    private void loadHistory() {
        try {
            List<String> historico = Client.fetchHistory(currentUser, contactName);
            for (String linha : historico) {
                chatArea.append(linha + "\n");
            }
        } catch (Exception e) {
            // Se nao conseguir carregar historico, segue sem travar a UI
            System.out.println("Nao foi possivel carregar historico: " + e.getMessage());
        }
    }

    private void sendMessage() {
        String msg = inputField.getText();
        if (msg.trim().isEmpty()) return;

        // mostra na interface do cliente
        chatArea.append(currentUser + ": " + msg + "\n");
        inputField.setText("");

        try {
            // ENVIA o comando corretamente formatado (remetente + destinatário + texto):
            String comando = "MSG " + currentUser + " " + contactName + " " + msg;
            Client.sendMessagetoServer(comando);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao enviar mensagem ao servidor.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
