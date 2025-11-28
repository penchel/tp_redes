package cliente;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TelaLogin extends JFrame {

    private JTextField campoUsuario;
    private JPasswordField campoSenha;

    public TelaLogin() {
        setTitle("Login");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Painel Principal com padding
        JPanel painelPrincipal = new JPanel();
        painelPrincipal.setLayout(new BoxLayout(painelPrincipal, BoxLayout.Y_AXIS));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        painelPrincipal.setBackground(Tema.COR_FUNDO);
        setContentPane(painelPrincipal);

        // Título
        JLabel rotuloTitulo = new JLabel("Bem-vindo de volta");
        rotuloTitulo.setFont(Tema.FONTE_TITULO);
        rotuloTitulo.setForeground(Tema.COR_PRIMARIA);
        rotuloTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campos
        JLabel rotuloUsuario = new JLabel("Usuário");
        rotuloUsuario.setFont(Tema.FONTE_REGULAR);
        rotuloUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);

        campoUsuario = Tema.criarCampoTexto();
        campoUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JLabel rotuloSenha = new JLabel("Senha");
        rotuloSenha.setFont(Tema.FONTE_REGULAR);
        rotuloSenha.setAlignmentX(Component.CENTER_ALIGNMENT);

        campoSenha = Tema.criarCampoSenha();
        campoSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        // Botões
        JButton botaoLogin = Tema.criarBotao("Entrar");
        botaoLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoLogin.addActionListener(e -> tentarLogin());

        JButton botaoRegistrar = new JButton("Criar Conta");
        botaoRegistrar.setFont(Tema.FONTE_PEQUENA);
        botaoRegistrar.setForeground(Tema.COR_PRIMARIA);
        botaoRegistrar.setBorderPainted(false);
        botaoRegistrar.setContentAreaFilled(false);
        botaoRegistrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoRegistrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        botaoRegistrar.addActionListener(e -> tentarRegistrar());

        // Adicionar componentes com espaçamento
        painelPrincipal.add(rotuloTitulo);
        painelPrincipal.add(Box.createRigidArea(new Dimension(0, 30)));

        // Agrupar campos para melhor alinhamento
        JPanel painelCampos = new JPanel();
        painelCampos.setLayout(new BoxLayout(painelCampos, BoxLayout.Y_AXIS));
        painelCampos.setBackground(Tema.COR_FUNDO);
        painelCampos.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Helper para alinhar à esquerda dentro do painel centralizado
        rotuloUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        rotuloSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

        painelCampos.add(rotuloUsuario);
        painelCampos.add(Box.createRigidArea(new Dimension(0, 5)));
        painelCampos.add(campoUsuario);
        painelCampos.add(Box.createRigidArea(new Dimension(0, 15)));
        painelCampos.add(rotuloSenha);
        painelCampos.add(Box.createRigidArea(new Dimension(0, 5)));
        painelCampos.add(campoSenha);

        painelPrincipal.add(painelCampos);
        painelPrincipal.add(Box.createRigidArea(new Dimension(0, 30)));
        painelPrincipal.add(botaoLogin);
        painelPrincipal.add(Box.createRigidArea(new Dimension(0, 10)));
        painelPrincipal.add(botaoRegistrar);

        setVisible(true);
    }

    private void tentarLogin() {
        String usuario = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword());

        boolean ok = autenticarComServidor(usuario, senha);

        if (ok) {
            // Fecha tela de login
            dispose();

            // Abre tela principal
            new InterfacePrincipal(usuario);
        } else {
            JOptionPane.showMessageDialog(this, "Credenciais inválidas.", "Erro de Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tentarRegistrar() {
        String usuario = campoUsuario.getText().trim();
        String senha = new String(campoSenha.getPassword());

        if (usuario.isEmpty() || senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha usuário e senha.", "Erro de Registro",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String resposta = ClienteServico.registrar(usuario, senha);
            if ("OK".equals(resposta)) {
                JOptionPane.showMessageDialog(this, "Usuário registrado! Você pode entrar agora.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
            } else if ("USUARIO_EXISTE".equals(resposta)) {
                JOptionPane.showMessageDialog(this, "Usuário já existe.", "Erro de Registro",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Não foi possível registrar o usuário.", "Erro de Registro",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao servidor.", "Erro de Conexão",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean autenticarComServidor(String usuario, String senha) {
        try {
            Socket socket = new Socket(Configuracao.IP_SERVIDOR, Configuracao.PORTA_SERVIDOR);

            PrintWriter saida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            // enviar credenciais
            saida.println("LOGIN " + usuario + " " + senha);

            // esperar resposta
            String resposta = entrada.readLine();

            socket.close();

            return resposta.equals("OK");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível conectar ao servidor.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
