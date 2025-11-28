package cliente;

public class App {

    public static void main(String[] args) {
        // Tenta ler do arquivo primeiro
        try {
            java.io.File file = new java.io.File("server_ip.txt");
            if (file.exists()) {
                java.util.Scanner scanner = new java.util.Scanner(file);
                if (scanner.hasNextLine()) {
                    String ip = scanner.nextLine().trim();
                    if (!ip.isEmpty()) {
                        Configuracao.IP_SERVIDOR = ip;
                        System.out.println("Lendo IP do arquivo: " + Configuracao.IP_SERVIDOR);
                    }
                }
                scanner.close();
            }
        } catch (Exception e) {
            System.out.println("Erro ao ler server_ip.txt: " + e.getMessage());
        }

        // Se passar argumento, sobrescreve
        if (args.length > 0) {
            Configuracao.IP_SERVIDOR = args[0];
            System.out.println("Conectando ao servidor em (via args): " + Configuracao.IP_SERVIDOR);
        } else if (Configuracao.IP_SERVIDOR.equals("127.0.0.1")) {
            System.out.println("Usando IP padrao: " + Configuracao.IP_SERVIDOR);
        }

        // Inicia somente a tela de login
        new TelaLogin();
    }
}
