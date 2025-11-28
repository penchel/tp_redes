package cliente;

import javax.sound.sampled.*;
import java.net.*;

public class GerenciadorAudio {

    private static final int TAMANHO_PACOTE = 1024;
    private static final int TAXA_AMOSTRAGEM = 16000; // 16kHz é bom para voz

    private DatagramSocket socket;
    private boolean rodando = false;
    private String ipDestino;
    private int portaDestino;

    private TargetDataLine microfone;
    private SourceDataLine altoFalante;

    public GerenciadorAudio() throws SocketException {
        // Porta 0 = sistema escolhe uma porta livre
        this.socket = new DatagramSocket(0);
    }

    public int getPortaLocal() {
        return socket.getLocalPort();
    }

    public void iniciar(String ipDestino, int portaDestino) throws Exception {
        this.ipDestino = ipDestino;
        this.portaDestino = portaDestino;
        this.rodando = true;

        // Formato de Áudio
        AudioFormat formato = new AudioFormat(TAXA_AMOSTRAGEM, 16, 1, true, true);
        DataLine.Info infoMic = new DataLine.Info(TargetDataLine.class, formato);
        DataLine.Info infoSpeaker = new DataLine.Info(SourceDataLine.class, formato);

        if (!AudioSystem.isLineSupported(infoMic) || !AudioSystem.isLineSupported(infoSpeaker)) {
            throw new Exception("Hardware de áudio não suportado");
        }

        // Configura Microfone
        microfone = (TargetDataLine) AudioSystem.getLine(infoMic);
        microfone.open(formato);
        microfone.start();

        // Configura Alto-falante
        altoFalante = (SourceDataLine) AudioSystem.getLine(infoSpeaker);
        altoFalante.open(formato);
        altoFalante.start();

        // Inicia Threads
        new Thread(this::capturarEEnviar).start();
        new Thread(this::receberEReproduzir).start();

        System.out.println("Audio iniciado. Enviando para " + ipDestino + ":" + portaDestino);
    }

    public void parar() {
        rodando = false;
        if (microfone != null)
            microfone.close();
        if (altoFalante != null)
            altoFalante.close();
        if (socket != null && !socket.isClosed())
            socket.close();
    }

    private void capturarEEnviar() {
        byte[] buffer = new byte[TAMANHO_PACOTE];
        try {
            InetAddress enderecoDestino = InetAddress.getByName(ipDestino);
            while (rodando) {
                int lidos = microfone.read(buffer, 0, buffer.length);
                if (lidos > 0) {
                    DatagramPacket pacote = new DatagramPacket(buffer, lidos, enderecoDestino, portaDestino);
                    socket.send(pacote);
                }
            }
        } catch (Exception e) {
            if (rodando)
                e.printStackTrace();
        }
    }

    private void receberEReproduzir() {
        byte[] buffer = new byte[TAMANHO_PACOTE];
        try {
            while (rodando) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);
                altoFalante.write(pacote.getData(), 0, pacote.getLength());
            }
        } catch (Exception e) {
            if (rodando)
                e.printStackTrace();
        }
    }
}
