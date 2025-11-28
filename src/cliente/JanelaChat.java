package cliente;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import javax.swing.border.EmptyBorder;

class JanelaChat extends JFrame {

    private JPanel painelChat;
    private JTextField campoEntrada;
    private String usuarioAtual;
    private String nomeContato;
    private int tamanhoUltimoHistorico = 0;

    public JanelaChat(String usuarioAtual, String nomeContato) {
        this.usuarioAtual = usuarioAtual;
        this.nomeContato = nomeContato;
        setTitle("Chat com " + nomeContato);
        setSize(450, 600);
        setLocationRelativeTo(null);

        // Cabeçalho
        JPanel painelCabecalho = new JPanel(new BorderLayout());
        painelCabecalho.setBackground(Tema.COR_PRIMARIA);
        painelCabecalho.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel rotuloTitulo = new JLabel(nomeContato);
        rotuloTitulo.setFont(Tema.FONTE_CABECALHO);
        rotuloTitulo.setForeground(Tema.BRANCO);
        painelCabecalho.add(rotuloTitulo, BorderLayout.CENTER);

        // Área do Chat (usando JPanel com BoxLayout para bolhas)
        painelChat = new JPanel();
        painelChat.setLayout(new BoxLayout(painelChat, BoxLayout.Y_AXIS));
        painelChat.setBackground(Tema.COR_FUNDO);
        painelChat.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane rolagem = new JScrollPane(painelChat);
        rolagem.setBorder(null);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);

        // Área de Entrada
        JPanel painelEntrada = new JPanel(new BorderLayout(10, 10));
        painelEntrada.setBorder(new EmptyBorder(10, 10, 10, 10));
        painelEntrada.setBackground(Color.WHITE);

        campoEntrada = Tema.criarCampoTexto();
        campoEntrada.addActionListener(e -> enviarMensagem());

        JButton botaoEnviar = Tema.criarBotao("Enviar");
        botaoEnviar.setBackground(Tema.COR_DESTAQUE);
        botaoEnviar.addActionListener(e -> enviarMensagem());

        painelEntrada.add(campoEntrada, BorderLayout.CENTER);
        painelEntrada.add(botaoEnviar, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(painelCabecalho, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(painelEntrada, BorderLayout.SOUTH);

        atualizarMensagens();
        new Timer(2000, e -> atualizarMensagens()).start();

        setVisible(true);
    }

    private void atualizarMensagens() {
        try {
            List<String> historico = ClienteServico.buscarHistorico(usuarioAtual, nomeContato);
            if (historico.size() > tamanhoUltimoHistorico) {
                for (int i = tamanhoUltimoHistorico; i < historico.size(); i++) {
                    adicionarBolhaMensagem(historico.get(i));
                }
                tamanhoUltimoHistorico = historico.size();

                // Rolar para o fim
                SwingUtilities.invokeLater(() -> {
                    JScrollBar vertical = ((JScrollPane) painelChat.getParent().getParent()).getVerticalScrollBar();
                    vertical.setValue(vertical.getMaximum());
                });
            }
        } catch (Exception e) {
            System.out.println("Nao foi possivel carregar historico: " + e.getMessage());
        }
    }

    private void adicionarBolhaMensagem(String mensagemCompleta) {
        // Parse "Remetente: Mensagem"
        String[] partes = mensagemCompleta.split(": ", 2);
        if (partes.length < 2)
            return;

        String remetente = partes[0];
        String texto = partes[1];
        boolean souEu = remetente.equals(usuarioAtual);

        JPanel bolha = new JPanel();
        bolha.setLayout(new BoxLayout(bolha, BoxLayout.Y_AXIS));
        bolha.setBorder(new EmptyBorder(8, 12, 8, 12));
        bolha.setMaximumSize(new Dimension(300, Integer.MAX_VALUE)); // Largura máxima para bolha

        if (souEu) {
            bolha.setBackground(new Color(220, 248, 198)); // Verde Claro
            bolha.setAlignmentX(Component.RIGHT_ALIGNMENT);
        } else {
            bolha.setBackground(Color.WHITE);
            bolha.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        // Borda arredondada (borda simples por enquanto)
        bolha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel rotuloTexto = new JLabel("<html><body style='width: 200px'>" + texto + "</body></html>");
        rotuloTexto.setFont(Tema.FONTE_REGULAR);
        bolha.add(rotuloTexto);

        // Container para alinhamento
        JPanel linha = new JPanel();
        linha.setLayout(new BoxLayout(linha, BoxLayout.X_AXIS));
        linha.setBackground(Tema.COR_FUNDO);
        linha.setBorder(new EmptyBorder(5, 0, 5, 0)); // Espaçamento entre mensagens

        if (souEu) {
            linha.add(Box.createHorizontalGlue());
            linha.add(bolha);
        } else {
            linha.add(bolha);
            linha.add(Box.createHorizontalGlue());
        }

        painelChat.add(linha);
        painelChat.revalidate();
    }

    private void enviarMensagem() {
        String msg = campoEntrada.getText();
        if (msg.trim().isEmpty())
            return;

        campoEntrada.setText("");

        try {
            String comando = "MENSAGEM " + usuarioAtual + " " + nomeContato + " " + msg;
            ClienteServico.enviarMensagemServidor(comando);
            // Polling vai pegar a mensagem
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao enviar mensagem ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
