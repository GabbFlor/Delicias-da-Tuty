package com.example.projetodeliciasdatuty;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Favoritos extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_favoritos);
        findViewById(R.id.logo).setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        findViewById(R.id.carrinho).setOnClickListener(v -> startActivity(new Intent(this, Carrinho.class)));
        findViewById(R.id.txtProdutos).setOnClickListener(v -> startActivity(new Intent(this, TelaProdutos.class)));
        LinksExternos.configurarFooter(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessaoManager.configurarIcone(this);
        mostrar();
    }

    private void mostrar() {
        LinearLayout l = findViewById(R.id.lista);
        l.removeAllViews();
        linha(l, Dados.favoritos(this).isEmpty() ? "Nenhum favorito ainda." : "Toque para remover");
        for (String nome : Dados.favoritos(this)) {
            linha(l, "♥ " + nome).setOnClickListener(v -> {
                Dados.alternarFavorito(this, nome);
                mostrar();
            });
        }
    }

    private TextView linha(LinearLayout l, String texto) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(16);
        t.setPadding(0, 24, 0, 24);
        t.setTextColor(getColor(R.color.rosa_texto));
        l.addView(t);
        return t;
    }
}