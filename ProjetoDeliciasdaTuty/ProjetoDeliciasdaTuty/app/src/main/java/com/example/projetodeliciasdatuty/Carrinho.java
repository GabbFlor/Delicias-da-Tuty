package com.example.projetodeliciasdatuty;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

public class Carrinho extends AppCompatActivity {

    private carrinhoAdapter adapter;
    private TextView txtTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_carrinho);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView logo = findViewById(R.id.logo);

        logo.setOnClickListener(v -> {
            Intent intent = new Intent(Carrinho.this, MainActivity.class);
            startActivity(intent);
        });

        ImageView login = findViewById(R.id.login);

        login.setOnClickListener(v -> {
            Intent intent = new Intent(Carrinho.this, Login.class);
            startActivity(intent);
        });

        ImageView carrinho = findViewById(R.id.carrinho);

        carrinho.setOnClickListener(v -> {
            Intent intent = new Intent(Carrinho.this, Carrinho.class);
            startActivity(intent);
        });

        // ---- Lista, total e finalizar ----
        txtTotal = findViewById(R.id.txtTotal);

        RecyclerView recycler = findViewById(R.id.recyclerCarrinho);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new carrinhoAdapter(CarrinhoManager.getProdutos(), this::atualizarTotal);
        recycler.setAdapter(adapter);

        TextView btnFinalizar = findViewById(R.id.btnFinalizar);
        btnFinalizar.setOnClickListener(v -> {
            if (CarrinhoManager.getProdutos().isEmpty()) {
                Toast.makeText(Carrinho.this, "Seu carrinho está vazio", Toast.LENGTH_SHORT).show();
            } else if (!SessaoManager.estaLogado()) {
                Toast.makeText(Carrinho.this, "Faça login para finalizar a compra", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Carrinho.this, Login.class));
            } else {
                startActivity(new Intent(Carrinho.this, Pagamento.class));
            }
        });

        atualizarTotal();

        LinksExternos.configurarFooter(this);
    }

    private void atualizarTotal() {
        txtTotal.setText(String.format(new Locale("pt", "BR"),
                "Total: R$ %.2f", CarrinhoManager.getTotal()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessaoManager.configurarIcone(this);
        adapter.notifyDataSetChanged();
        atualizarTotal();
    }
}