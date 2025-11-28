package com.example.chatp2p;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private String usuarioAtual;
    private RecyclerView rvContatos;
    private ContactAdapter adapter;
    private List<String> listaContatos = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable poller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usuarioAtual = getIntent().getStringExtra("USUARIO");
        TextView tvUsuario = findViewById(R.id.tvUsuarioLogado);
        tvUsuario.setText("Logado como: " + usuarioAtual);

        rvContatos = findViewById(R.id.rvContatos);
        rvContatos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(listaContatos, contato -> {
            Intent intent = new Intent(MainActivity.this, ChatActivity.class);
            intent.putExtra("USUARIO", usuarioAtual);
            intent.putExtra("DESTINATARIO", contato);
            startActivity(intent);
        });
        rvContatos.setAdapter(adapter);

        Button btnAdicionar = findViewById(R.id.btnAdicionar);
        btnAdicionar.setOnClickListener(v -> adicionarContato());

        carregarContatos();
        iniciarPolling();
    }

    private void carregarContatos() {
        new Thread(() -> {
            try {
                // Usando a versão completa que criamos
                List<String> novos = ClienteServico.listarContatosCompleto(usuarioAtual);
                runOnUiThread(() -> {
                    listaContatos.clear();
                    listaContatos.addAll(novos);
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void adicionarContato() {
        // Implementar diálogo simples
    }

    private void iniciarPolling() {
        poller = new Runnable() {
            @Override
            public void run() {
                verificarChamadas();
                handler.postDelayed(this, 2000);
            }
        };
        handler.post(poller);
    }

    private void verificarChamadas() {
        new Thread(() -> {
            try {
                String resp = ClienteServico.verificarChamadas(usuarioAtual);
                if (resp.startsWith("CHAMADA_DE")) {
                    String[] partes = resp.split(" ");
                    String remetente = partes[1];
                    String ip = partes[2];
                    int porta = Integer.parseInt(partes[3]);

                    runOnUiThread(() -> mostrarDialogoChamada(remetente, ip, porta));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void mostrarDialogoChamada(String remetente, String ip, int porta) {
        handler.removeCallbacks(poller); // Pausa polling
        new AlertDialog.Builder(this)
                .setTitle("Chamada Recebida")
                .setMessage("Recebendo chamada de " + remetente)
                .setPositiveButton("Aceitar", (d, w) -> {
                    aceitarChamada(remetente, ip, porta);
                })
                .setNegativeButton("Rejeitar", (d, w) -> {
                    rejeitarChamada(remetente);
                    iniciarPolling();
                })
                .setCancelable(false)
                .show();
    }

    private void aceitarChamada(String remetente, String ipRemoto, int portaRemota) {
        // Lógica de aceitar e iniciar CallActivity
        // Precisamos descobrir IP local (Android tem API especifica, mas vamos tentar
        // simplificar)
        new Thread(() -> {
            try {
                // IP local fixo ou detectado
                String meuIp = "10.0.2.15"; // IP padrão do emulador
                int minhaPorta = 0; // GerenciadorAudio vai definir

                // Inicia Activity de Chamada (ela vai iniciar o audio)
                Intent intent = new Intent(MainActivity.this, CallActivity.class);
                intent.putExtra("USUARIO", usuarioAtual);
                intent.putExtra("OUTRO_USUARIO", remetente);
                intent.putExtra("IP_REMOTO", ipRemoto);
                intent.putExtra("PORTA_REMOTA", portaRemota);
                intent.putExtra("MODO", "ACEITAR"); // Indica que estamos aceitando
                startActivity(intent);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void rejeitarChamada(String remetente) {
        new Thread(() -> {
            try {
                ClienteServico.rejeitar(usuarioAtual, remetente);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(poller);
    }
}
