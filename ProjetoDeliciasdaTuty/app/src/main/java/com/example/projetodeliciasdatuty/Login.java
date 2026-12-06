package com.example.projetodeliciasdatuty;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Login extends AppCompatActivity {

    private TextView abaSignIn, abaSignUp;
    private View layoutSignIn, layoutSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView logo = findViewById(R.id.logo);
        logo.setOnClickListener(v -> startActivity(new Intent(Login.this, MainActivity.class)));

        // ---- Abas ----
        abaSignIn = findViewById(R.id.abaSignIn);
        abaSignUp = findViewById(R.id.abaSignUp);
        layoutSignIn = findViewById(R.id.layoutSignIn);
        layoutSignUp = findViewById(R.id.layoutSignUp);

        abaSignIn.setOnClickListener(v -> mostrarAba(true));
        abaSignUp.setOnClickListener(v -> mostrarAba(false));

        // ---- Sign in (Firebase Authentication) ----
        EditText edtEmailLogin = findViewById(R.id.edtEmailLogin);
        EditText edtSenhaLogin = findViewById(R.id.edtSenhaLogin);
        CheckBox cbLembrar = findViewById(R.id.cbLembrar);

        // "Lembrar" agora guarda só o e-mail; o Firebase já mantém a sessão aberta
        String emailLembrado = UsuarioManager.getEmailLembrado(this);
        if (!emailLembrado.isEmpty()) {
            edtEmailLogin.setText(emailLembrado);
            cbLembrar.setChecked(true);
        }

        TextView btnSignIn = findViewById(R.id.btnSignIn);
        btnSignIn.setOnClickListener(v -> {
            String email = edtEmailLogin.getText().toString().trim();
            String senha = edtSenhaLogin.getText().toString();

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha e-mail e senha", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSignIn.setEnabled(false); // evita clique duplo enquanto espera o Firebase
            UsuarioManager.entrar(email, senha, new UsuarioManager.Callback<String>() {
                @Override
                public void sucesso(String nome) {
                    btnSignIn.setEnabled(true);
                    if (cbLembrar.isChecked()) {
                        UsuarioManager.lembrarEmail(Login.this, email);
                    } else {
                        UsuarioManager.esquecer(Login.this);
                    }
                    Toast.makeText(Login.this,
                            "Bem-vindo(a), " + (nome.isEmpty() ? email : nome) + "!",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void erro(String mensagem) {
                    btnSignIn.setEnabled(true);
                    Toast.makeText(Login.this, mensagem, Toast.LENGTH_SHORT).show();
                }
            });
        });

        // ---- Sign up (cria a conta no Auth e o perfil no Firestore) ----
        EditText edtNome = findViewById(R.id.edtNome);
        EditText edtEmailCadastro = findViewById(R.id.edtEmailCadastro);
        EditText edtTelefone = findViewById(R.id.edtTelefone);
        EditText edtSenhaCadastro = findViewById(R.id.edtSenhaCadastro);

        TextView btnSignUp = findViewById(R.id.btnSignUp);
        btnSignUp.setOnClickListener(v -> {
            String nome = edtNome.getText().toString().trim();
            String email = edtEmailCadastro.getText().toString().trim();
            String telefone = edtTelefone.getText().toString().trim();
            String senha = edtSenhaCadastro.getText().toString();

            if (nome.isEmpty() || email.isEmpty() || telefone.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "E-mail inválido", Toast.LENGTH_SHORT).show();
                return;
            }
            if (senha.length() < 6) {
                Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSignUp.setEnabled(false);
            UsuarioManager.cadastrar(nome, email, telefone, senha, new UsuarioManager.Callback<Void>() {
                @Override
                public void sucesso(Void r) {
                    btnSignUp.setEnabled(true);
                    Toast.makeText(Login.this, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void erro(String mensagem) {
                    btnSignUp.setEnabled(true);
                    Toast.makeText(Login.this, mensagem, Toast.LENGTH_SHORT).show();
                }
            });
        });

        LinksExternos.configurarFooter(this);
    }

    private void mostrarAba(boolean signIn) {
        layoutSignIn.setVisibility(signIn ? View.VISIBLE : View.GONE);
        layoutSignUp.setVisibility(signIn ? View.GONE : View.VISIBLE);

        abaSignIn.setBackgroundResource(signIn ? R.drawable.bg_aba_ativa : 0);
        abaSignIn.setTextColor(signIn ? 0xFFFFFFFF : 0xFF333333);

        abaSignUp.setBackgroundResource(signIn ? 0 : R.drawable.bg_aba_ativa);
        abaSignUp.setTextColor(signIn ? 0xFF333333 : 0xFFFFFFFF);
    }
}