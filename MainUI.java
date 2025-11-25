import javax.swing.*;
import java.awt.*;
import java.util.List;


public class MainUI extends JFrame {

    private DefaultListModel<String> contactListModel;
    private JList<String> contactList;
    private String currentUser;

    public MainUI(String loggedUser) {
        this.currentUser = loggedUser;

        setTitle("My Contacts - Logged as: " + currentUser);
        setSize(400, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contactListModel = new DefaultListModel<>();
        contactList = new JList<>(contactListModel);

        loadContacts();

        JScrollPane scrollPane = new JScrollPane(contactList);

        JButton addButton = new JButton("Add Contact");
        addButton.addActionListener(e -> addContact());

        JButton textButton = new JButton("Text Contact");
        textButton.addActionListener(e -> openChat());

        JButton videoButton = new JButton("Start Virtual Meet");
        videoButton.addActionListener(e -> startVideoCall());

        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 5, 5));
        bottomPanel.add(addButton);
        bottomPanel.add(textButton);
        bottomPanel.add(videoButton);

        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void addContact() {
        String nickname = JOptionPane.showInputDialog(this, "Enter contact nickname:");
        if (nickname != null && !nickname.trim().isEmpty()) {
            String contact = nickname.trim();
            try {
                String resp = Client.addContact(currentUser, contact);
                if ("OK".equals(resp)) {
                    loadContacts(); // recarrega do servidor para garantir que salvou
                } else if ("EXISTS_OR_INVALID".equals(resp)) {
                    JOptionPane.showMessageDialog(this, "Contact already exists or invalid.");
                } else {
                    JOptionPane.showMessageDialog(this, "Could not save contact.");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Unable to connect to server.");
            }
        }
    }

    private void openChat() {
        String selected = contactList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a contact first.");
            return;
        }
        new ChatWindow(currentUser, selected);
    }

    private void startVideoCall() {
        String selected = contactList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a contact first.");
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Starting virtual meet with " + selected + "...");
    }

    private void loadContacts() {
        try {
            List<String> contatos = Client.listContacts(currentUser);
            contactListModel.clear();
            for (String c : contatos) {
                contactListModel.addElement(c);
            }
        } catch (Exception e) {
            // Se não conseguir carregar, mantém lista vazia
            System.out.println("Nao foi possivel carregar contatos: " + e.getMessage());
        }
    }
}
