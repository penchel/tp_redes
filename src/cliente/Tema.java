package cliente;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Tema {
    // Cores
    public static final Color COR_PRIMARIA = new Color(75, 110, 175); // Azul Mudo
    public static final Color COR_DESTAQUE = new Color(255, 140, 0); // Laranja Escuro
    public static final Color COR_FUNDO = new Color(245, 245, 245); // Cinza Claro
    public static final Color COR_TEXTO = new Color(50, 50, 50); // Cinza Escuro
    public static final Color BRANCO = Color.WHITE;
    public static final Color COR_ERRO = new Color(220, 53, 69);

    // Fontes
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONTE_CABECALHO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONTE_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    public static void aplicar(Component comp) {
        if (comp instanceof JComponent) {
            ((JComponent) comp).setFont(FONTE_REGULAR);
        }
    }

    public static JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FONTE_CABECALHO);
        btn.setBackground(COR_PRIMARIA);
        btn.setForeground(BRANCO);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField criarCampoTexto() {
        JTextField campo = new JTextField();
        campo.setFont(FONTE_REGULAR);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return campo;
    }

    public static JPasswordField criarCampoSenha() {
        JPasswordField campo = new JPasswordField();
        campo.setFont(FONTE_REGULAR);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return campo;
    }
}
