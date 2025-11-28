package cliente;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.border.EmptyBorder;

public class InterfacePrincipal extends JFrame {

    private DefaultListModel<String> modeloListaContatos;
    private JList<String> listaContatos;
    private String usuarioAtual;

    private Timer timerPoller;
    private GerenciadorAudio audioManager;

    public InterfacePrincipal(String usuarioLogado) {
        this.usuarioAtual = usuarioLogado;

        setTitle("Contatos");
        setSize(400, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Cabeçalho
        JPanel painelCabecalho = new JPanel(new BorderLayout());
        painelCabecalho.setBackground(Tema.COR_PRIMARIA);
        painelCabecalho.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel rotuloTitulo = new JLabel("Meus Contatos");
        rotuloTitulo.setFont(Tema.FONTE_TITULO);
        rotuloTitulo.setForeground(Tema.BRANCO);

        JLabel rotuloUsuario = new JLabel("Logado como: " + usuarioAtual);
        rotuloUsuario.setFont(Tema.FONTE_PEQUENA);
        rotuloUsuario.setForeground(new Color(220, 220, 220));

        painelCabecalho.add(rotuloTitulo, BorderLayout.CENTER);
        painelCabecalho.add(rotuloUsuario, BorderLayout.SOUTH);

        // Lista de Contatos
        modeloListaContatos = new DefaultListModel<>();
        listaContatos = new JList<>(modeloListaContatos);
        listaContatos.setFont(Tema.FONTE_REGULAR);
        listaContatos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaContatos.setCellRenderer(new RenderizadorContato());
        listaContatos.setBorder(new EmptyBorder(10, 10, 10, 10));

        carregarContatos();

        JScrollPane painelRolagem = new JScrollPane(listaContatos);
        painelRolagem.setBorder(null);

        // Botões
        JButton botaoAdicionar = Tema.criarBotao("Adicionar");
        botaoAdicionar.addActionListener(e -> adicionarContato());

        JButton botaoChat = Tema.criarBotao("Chat");
        botaoChat.setBackground(Tema.COR_DESTAQUE);
        botaoChat.addActionListener(e -> abrirChat());

        // Botão Ligar (agora funcional)
        JButton botaoLigar = Tema.criarBotao("Ligar");
        botaoLigar.setBackground(new Color(40, 167, 69)); // Verde
        botaoLigar.addActionListener(e -> iniciarChamada());

        // Botão Sair
        JButton botaoSair = Tema.criarBotao("Sair");
        botaoSair.setBackground(new Color(220, 53, 69)); // Vermelho
        botaoSair.setForeground(Color.WHITE);
        botaoSair.addActionListener(e -> {
            dispose();
            if (audioManager != null)
                audioManager.parar();
            if (timerPoller != null)
                timerPoller.stop();
            new TelaLogin();
        });

        JPanel painelInferior = new JPanel(new GridLayout(2, 2, 10, 10)); // Grid 2x2
        painelInferior.setBorder(new EmptyBorder(20, 20, 20, 20));
        painelInferior.setBackground(Tema.COR_FUNDO);
        painelInferior.add(botaoAdicionar);
        painelInferior.add(botaoChat);
        painelInferior.add(botaoLigar);
        painelInferior.add(botaoSair);

        setLayout(new BorderLayout());
        add(painelCabecalho, BorderLayout.NORTH);
        add(painelRolagem, BorderLayout.CENTER);
        add(painelInferior, BorderLayout.SOUTH);

        setVisible(true);

        // Inicia Polling de Chamadas
        iniciarPolling();
    }

    private void iniciarPolling() {
        timerPoller = new Timer(2000, e -> verificarChamadas());
        timerPoller.start();
    }

    private void verificarChamadas() {
        if (audioManager != null)
            return; // Já em chamada

        try {
            String resposta = ClienteServico.verificarChamadas(usuarioAtual);
            if (resposta.startsWith("CHAMADA_DE")) {
                // CHAMADA_DE <remetente> <ip> <porta>
                String[] partes = resposta.split(" ");
                String remetente = partes[1];
                String ipRemoto = partes[2];
                int portaRemota = Integer.parseInt(partes[3]);

                timerPoller.stop(); // Para polling enquanto decide

                int escolha = JOptionPane.showConfirmDialog(this,
                        "Recebendo chamada de " + remetente + ".\nAceitar?",
                        "Chamada Entrante", JOptionPane.YES_NO_OPTION);

                if (escolha == JOptionPane.YES_OPTION) {
                    aceitarChamada(remetente, ipRemoto, portaRemota);
                } else {
                    ClienteServico.rejeitar(usuarioAtual, remetente);
                    timerPoller.start();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void aceitarChamada(String solicitante, String ipRemoto, int portaRemota) {
        try {
            audioManager = new GerenciadorAudio();
            int portaLocal = audioManager.getPortaLocal();

            // Tenta descobrir o IP local real
            String meuIp = "127.0.0.1";
            try {
                java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface
                        .getNetworkInterfaces();
                while (interfaces.hasMoreElements()) {
                    java.net.NetworkInterface iface = interfaces.nextElement();
                    if (iface.isLoopback() || !iface.isUp())
                        continue;

                    java.util.Enumeration<java.net.InetAddress> addresses = iface.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        java.net.InetAddress addr = addresses.nextElement();
                        if (addr instanceof java.net.Inet4Address) {
                            meuIp = addr.getHostAddress();
                            break;
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            ClienteServico.aceitar(usuarioAtual, solicitante, meuIp, portaLocal);

            audioManager.iniciar(ipRemoto, portaRemota);

            mostrarJanelaChamada(solicitante);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao aceitar chamada: " + e.getMessage());
            timerPoller.start();
        }
    }

    private void iniciarChamada() {
        String destinatario = listaContatos.getSelectedValue();
        if (destinatario == null) {
            JOptionPane.showMessageDialog(this, "Selecione um contato para ligar.");
            return;
        }

        try {
            audioManager = new GerenciadorAudio();
            int portaLocal = audioManager.getPortaLocal();

            // Tenta descobrir o IP local real
            String meuIp = "127.0.0.1";
            try {
                java.util.Enumeration<java.net.NetworkInterface> interfaces = java.net.NetworkInterface
                        .getNetworkInterfaces();
                while (interfaces.hasMoreElements()) {
                    java.net.NetworkInterface iface = interfaces.nextElement();
                    if (iface.isLoopback() || !iface.isUp())
                        continue;

                    java.util.Enumeration<java.net.InetAddress> addresses = iface.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        java.net.InetAddress addr = addresses.nextElement();
                        if (addr instanceof java.net.Inet4Address) {
                            meuIp = addr.getHostAddress();
                            break;
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            // Envia solicitação com o IP descoberto
            ClienteServico.ligar(usuarioAtual, destinatario, meuIp, portaLocal);

            // Abre diálogo de espera
            JDialog dialogEspera = new JDialog(this, "Chamando...", true);
            dialogEspera.setLayout(new FlowLayout());
            dialogEspera.setSize(300, 100);
            dialogEspera.setLocationRelativeTo(this);
            dialogEspera.add(new JLabel("Ligando para " + destinatario + "..."));

            Timer timerEspera = new Timer(1000, e -> {
                try {
                    String status = ClienteServico.verificarStatusChamada(usuarioAtual);
                    System.out.println("Status recebido: " + status); // Debug
                    if (status.startsWith("STATUS ACEITO")) {
                        // STATUS ACEITO <IP> <PORTA>
                        String[] partes = status.split(" ");
                        String ipRemoto = partes[2];
                        int portaRemota = Integer.parseInt(partes[3]);

                        audioManager.iniciar(ipRemoto, portaRemota);
                        ((Timer) e.getSource()).stop();
                        dialogEspera.dispose();
                        mostrarJanelaChamada(destinatario);
                    } else if (status.startsWith("STATUS REJEITADO")) {
                        ((Timer) e.getSource()).stop();
                        dialogEspera.dispose();
                        JOptionPane.showMessageDialog(this, "Chamada rejeitada.");
                        audioManager.parar();
                        audioManager = null;
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            timerEspera.start();

            dialogEspera.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                    timerEspera.stop();
                    if (audioManager != null) {
                        audioManager.parar();
                        audioManager = null;
                    }
                }
            });

            dialogEspera.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao iniciar chamada: " + e.getMessage());
            if (audioManager != null)
                audioManager.parar();
            audioManager = null;
        }
    }

    private void mostrarJanelaChamada(String outroUsuario) {
        JDialog dialogChamada = new JDialog(this, "Em Chamada", false);
        dialogChamada.setSize(300, 150);
        dialogChamada.setLayout(new BorderLayout());
        dialogChamada.setLocationRelativeTo(this);

        JLabel label = new JLabel("Falando com " + outroUsuario, SwingConstants.CENTER);
        label.setFont(Tema.FONTE_TITULO);
        dialogChamada.add(label, BorderLayout.CENTER);

        // Timer para verificar se o outro lado desligou
        Timer timerChamada = new Timer(2000, e -> {
            try {
                String resposta = ClienteServico.verificarChamadas(usuarioAtual);
                if (resposta.startsWith("CHAMADA_DE")) {
                    String[] partes = resposta.split(" ");
                    String remetente = partes[1];
                    // Se receber DESLIGAR do usuário atual da chamada
                    if (remetente.equals("DESLIGAR") && partes[2].equals(outroUsuario)) {
                        if (audioManager != null) {
                            audioManager.parar();
                            audioManager = null;
                        }
                        dialogChamada.dispose();
                        timerPoller.start();
                        JOptionPane.showMessageDialog(this, "Chamada encerrada pelo outro usuário.");
                        ((Timer) e.getSource()).stop();
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        timerChamada.start();

        JButton btnDesligar = new JButton("Desligar");
        btnDesligar.setBackground(Color.RED);
        btnDesligar.setForeground(Color.WHITE);
        btnDesligar.addActionListener(e -> {
            try {
                ClienteServico.desligar(usuarioAtual, outroUsuario);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            if (audioManager != null) {
                audioManager.parar();
                audioManager = null;
            }
            timerChamada.stop();
            dialogChamada.dispose();
            timerPoller.start(); // Retoma polling
        });

        dialogChamada.add(btnDesligar, BorderLayout.SOUTH);

        // Se fechar a janela, desliga
        dialogChamada.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                try {
                    ClienteServico.desligar(usuarioAtual, outroUsuario);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                if (audioManager != null) {
                    audioManager.parar();
                    audioManager = null;
                }
                timerChamada.stop();
                timerPoller.start();
            }
        });

        dialogChamada.setVisible(true);
    }

    private void adicionarContato() {
        String apelido = JOptionPane.showInputDialog(this, "Digite o apelido do contato:");
        if (apelido != null && !apelido.trim().isEmpty()) {
            String contato = apelido.trim();
            try {
                String resp = ClienteServico.adicionarContato(usuarioAtual, contato);
                if ("OK".equals(resp)) {
                    carregarContatos(); // recarrega do servidor para garantir que salvou
                } else if ("EXISTE_OU_INVALIDO".equals(resp)) {
                    JOptionPane.showMessageDialog(this, "Contato já existe ou é inválido.", "Erro",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Não foi possível salvar o contato.", "Erro",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Não foi possível conectar ao servidor.", "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirChat() {
        String selecionado = listaContatos.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um contato primeiro.", "Dica",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new JanelaChat(usuarioAtual, selecionado);
    }

    private void carregarContatos() {
        try {
            List<String> contatos = ClienteServico.listarContatos(usuarioAtual);
            modeloListaContatos.clear();
            for (String c : contatos) {
                modeloListaContatos.addElement(c);
            }
        } catch (Exception e) {
            // Se não conseguir carregar, mantém lista vazia
            System.out.println("Nao foi possivel carregar contatos: " + e.getMessage());
        }
    }

    // Renderizador customizado para itens da lista mais bonitos
    private static class RenderizadorContato extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(10, 10, 10, 10));
            label.setIcon(UIManager.getIcon("FileView.fileIcon")); // Ícone placeholder
            if (isSelected) {
                label.setBackground(Tema.COR_PRIMARIA);
                label.setForeground(Tema.BRANCO);
            } else {
                label.setBackground(Color.WHITE);
                label.setForeground(Tema.COR_TEXTO);
            }
            return label;
        }
    }
}
