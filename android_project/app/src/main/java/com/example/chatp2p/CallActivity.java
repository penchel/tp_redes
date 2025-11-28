package com.example.chatp2p;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CallActivity extends AppCompatActivity {

    private String usuarioAtual;
    private String outroUsuario;
    private String modo; // LIGAR ou ACEITAR
    private GerenciadorAudioAndroid audioManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call);

        usuarioAtual = getIntent().getStringExtra("USUARIO");
        outroUsuario = getIntent().getStringExtra("OUTRO_USUARIO");
        modo = getIntent().getStringExtra("MODO");

        TextView tvStatus = findViewById(R.id.tvStatusChamada);
        tvStatus.setText("Falando com " + outroUsuario);

        Button btnDesligar = findViewById(R.id.btnDesligar);
        btnDesligar.setOnClickListener(v -> desligar());

        iniciarAudio();
    }

    private void iniciarAudio() {
        new Thread(() -> {
            try {
                audioManager = new GerenciadorAudioAndroid();
                int portaLocal = audioManager.getPortaLocal();
                String meuIp = "10.0.2.15"; // IP do emulador

                if ("LIGAR".equals(modo)) {
                    ClienteServico.ligar(usuarioAtual, outroUsuario, meuIp, portaLocal);
                    // Polling para esperar ACEITE (simplificado)
                    while (true) {
                        String status = ClienteServico.verificarStatusChamada(usuarioAtual);
                        if (status.startsWith("ACEITO")) { // STATUS ACEITO IP PORTA
                            String[] partes = status.split(" "); // STATUS ACEITO IP PORTA
                            // O servidor manda "STATUS ACEITO IP PORTA" ou só "ACEITO IP PORTA"?
                            // No servidor: "ACEITO:IP:PORTA"
                            // No ClienteServico.verificarStatus: retorna "STATUS ACEITO:IP:PORTA"

                            // Vamos ajustar o parser aqui
                            String[] dados = status.split(":"); // STATUS ACEITO : IP : PORTA
                            // Se o servidor manda "STATUS ACEITO:IP:PORTA"

                            String ipRemoto = dados[1];
                            int portaRemota = Integer.parseInt(dados[2]);

                            audioManager.iniciar(ipRemoto, portaRemota);
                            break;
                        }
                        Thread.sleep(1000);
                    }
                } else {
                    // MODO ACEITAR
                    String ipRemoto = getIntent().getStringExtra("IP_REMOTO");
                    int portaRemota = getIntent().getIntExtra("PORTA_REMOTA", 0);

                    ClienteServico.aceitar(usuarioAtual, outroUsuario, meuIp, portaLocal);
                    audioManager.iniciar(ipRemoto, portaRemota);
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(
                        () -> Toast.makeText(this, "Erro na chamada: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void desligar() {
        new Thread(() -> {
            try {
                ClienteServico.desligar(usuarioAtual, outroUsuario);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        if (audioManager != null) {
            audioManager.parar();
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioManager != null) {
            audioManager.parar();
        }
    }
}
