package com.example.chatp2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private String usuarioAtual;
    private String destinatario;
    private TextView tvHistorico;
    private EditText etMensagem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        usuarioAtual = getIntent().getStringExtra("USUARIO");
        destinatario = getIntent().getStringExtra("DESTINATARIO");

        tvHistorico = findViewById(R.id.tvHistorico);
        etMensagem = findViewById(R.id.etMensagem);
        Button btnEnviar = findViewById(R.id.btnEnviar);
        Button btnLigar = findViewById(R.id.btnLigar);

        btnEnviar.setOnClickListener(v -> enviarMensagem());
        btnLigar.setOnClickListener(v -> iniciarChamada());

        carregarHistorico();
    }

    private void carregarHistorico() {
        new Thread(() -> {
            try {
                List<String> msgs = ClienteServico.obterHistorico(usuarioAtual, destinatario);
                StringBuilder sb = new StringBuilder();
                for (String m : msgs) {
                    sb.append(m).append("\n");
                }
                runOnUiThread(() -> tvHistorico.setText(sb.toString()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void enviarMensagem() {
        String msg = etMensagem.getText().toString();
        if (msg.isEmpty())
            return;

        new Thread(() -> {
            try {
                ClienteServico.enviarMensagem(usuarioAtual, destinatario, msg);
                runOnUiThread(() -> {
                    etMensagem.setText("");
                    carregarHistorico();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void iniciarChamada() {
        Intent intent = new Intent(ChatActivity.this, CallActivity.class);
        intent.putExtra("USUARIO", usuarioAtual);
        intent.putExtra("OUTRO_USUARIO", destinatario);
        intent.putExtra("MODO", "LIGAR");
        startActivity(intent);
    }
}
