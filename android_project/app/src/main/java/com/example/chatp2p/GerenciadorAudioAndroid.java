package com.example.chatp2p;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class GerenciadorAudioAndroid {

    private static final int TAXA_AMOSTRAGEM = 16000;
    private static final int TAMANHO_PACOTE = 1024;

    // Configuração de Áudio
    private int minBufferSizeRec = AudioRecord.getMinBufferSize(TAXA_AMOSTRAGEM,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
    private int minBufferSizeTrack = AudioTrack.getMinBufferSize(TAXA_AMOSTRAGEM,
            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);

    private DatagramSocket socket;
    private boolean rodando = false;
    private String ipDestino;
    private int portaDestino;

    private AudioRecord audioRecord;
    private AudioTrack audioTrack;

    public GerenciadorAudioAndroid() throws Exception {
        this.socket = new DatagramSocket(0);
    }

    public int getPortaLocal() {
        return socket.getLocalPort();
    }

    public void iniciar(String ipDestino, int portaDestino) throws Exception {
        this.ipDestino = ipDestino;
        this.portaDestino = portaDestino;
        this.rodando = true;

        // Inicializa AudioRecord
        try {
            audioRecord = new AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    TAXA_AMOSTRAGEM, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, Math.max(minBufferSizeRec, TAMANHO_PACOTE * 4));
            audioRecord.startRecording();
        } catch (SecurityException e) {
            throw new Exception("Permissão de áudio negada");
        }

        // Inicializa AudioTrack
        audioTrack = new AudioTrack(AudioManager.STREAM_VOICE_CALL,
                TAXA_AMOSTRAGEM, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT, Math.max(minBufferSizeTrack, TAMANHO_PACOTE * 4),
                AudioTrack.MODE_STREAM);
        audioTrack.play();

        new Thread(this::capturarEEnviar).start();
        new Thread(this::receberEReproduzir).start();
    }

    public void parar() {
        rodando = false;
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
        }
        if (audioTrack != null) {
            audioTrack.stop();
            audioTrack.release();
        }
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    private void capturarEEnviar() {
        byte[] buffer = new byte[TAMANHO_PACOTE];
        try {
            InetAddress enderecoDestino = InetAddress.getByName(ipDestino);
            while (rodando) {
                int lidos = audioRecord.read(buffer, 0, buffer.length);
                if (lidos > 0) {
                    DatagramPacket pacote = new DatagramPacket(buffer, lidos, enderecoDestino, portaDestino);
                    socket.send(pacote);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void receberEReproduzir() {
        byte[] buffer = new byte[TAMANHO_PACOTE];
        try {
            while (rodando) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote);
                audioTrack.write(pacote.getData(), 0, pacote.getLength());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
