package com.example.chatp2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario, etSenha;
    private Button btnLogin, btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etSenha = findViewById(R.id.etSenha);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnLogin.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString();
            String senha = etSenha.getText().toString();
            new Thread(() -> {
                try {
                    String resp = ClienteServico.login(usuario, senha);
                    runOnUiThread(() -> {
                        if ("OK".equals(resp)) {
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("USUARIO", usuario);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "Falha no Login", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }).start();
        });

        btnRegistrar.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString();
            String senha = etSenha.getText().toString();
            new Thread(() -> {
                try {
                    String resp = ClienteServico.registrar(usuario, senha);
                    runOnUiThread(() -> {
                        if ("OK".equals(resp)) {
                            Toast.makeText(this, "Registrado! Faça login.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Erro ao registrar", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }).start();
        });
    }
}
