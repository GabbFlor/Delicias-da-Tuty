package com.example.projetodeliciasdatuty;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class TelaProdutos extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_produtos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView logo = findViewById(R.id.logo);

        logo.setOnClickListener(v -> {
            Intent intent = new Intent(TelaProdutos.this, MainActivity.class);
            startActivity(intent);
        });

        ImageView login = findViewById(R.id.login);

        login.setOnClickListener(v -> {
            Intent intent = new Intent(TelaProdutos.this, Login.class);
            startActivity(intent);
        });

        ImageView carrinho = findViewById(R.id.carrinho);

        carrinho.setOnClickListener(v -> {
            Intent intent = new Intent(TelaProdutos.this, Carrinho.class);
            startActivity(intent);
        });

        // ---- Grade de produtos (2 por linha) ----
        List<ProdutoCard> lista = new ArrayList<>();
        lista.add(new ProdutoCard("Bolo de Pote", 12.00, R.drawable.bolodepote));            // TROCAR preço
        lista.add(new ProdutoCard("Brigadeiro Gourmet de Chocolate", 2.50, R.drawable.brigadeiro));
        lista.add(new ProdutoCard("Brownie", 8.00, R.drawable.brownie));                      // TROCAR preço
        lista.add(new ProdutoCard("Mousse de Chocolate", 40.00, R.drawable.mousse));
        lista.add(new ProdutoCard("Orçamento para Festas", 0, R.drawable.orcamento, true));
        lista.add(new ProdutoCard("Palha Italiana Artesanal", 6.00, R.drawable.palhasemfundo));
        lista.add(new ProdutoCard("Pão de Mel Gourmet", 6.00, R.drawable.paosemfundo));
        lista.add(new ProdutoCard("Quiche", 10.00, R.drawable.quiche));                       // TROCAR preço
        lista.add(new ProdutoCard("Torta de Frango", 55.00, R.drawable.tortafrango));         // TROCAR preço
        lista.add(new ProdutoCard("Torta de Limão", 60.00, R.drawable.tortalimao));
        lista.add(new ProdutoCard("Torta de Morango", 65.00, R.drawable.tortamorango));       // TROCAR preço
        lista.add(new ProdutoCard("Trufas Gourmet", 5.00, R.drawable.trufa));

        RecyclerView recycler = findViewById(R.id.recyclerProdutos);
        recycler.setLayoutManager(new GridLayoutManager(this, 2));
        ProdutoCardAdapter adapter = new ProdutoCardAdapter(lista);
        recycler.setAdapter(adapter);

        // ---- Pesquisa (lupa do header) ----
        EditText edtBusca = findViewById(R.id.edtBusca);
        ImageView lupa = findViewById(R.id.imageView7);
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

        lupa.setOnClickListener(v -> {
            if (edtBusca.getVisibility() == View.VISIBLE) {
                edtBusca.setText("");
                edtBusca.setVisibility(View.GONE);
                imm.hideSoftInputFromWindow(edtBusca.getWindowToken(), 0);
            } else {
                edtBusca.setVisibility(View.VISIBLE);
                edtBusca.requestFocus();
                imm.showSoftInput(edtBusca, InputMethodManager.SHOW_IMPLICIT);
            }
        });

        edtBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && adapter.getQuantidadeExibida() == 0) {
                    Toast.makeText(TelaProdutos.this, "Nenhum produto encontrado", Toast.LENGTH_SHORT).show();
                }
            }
        });

        edtBusca.setOnEditorActionListener((tv, actionId, event) -> {
            imm.hideSoftInputFromWindow(edtBusca.getWindowToken(), 0);
            return true;
        });

        // ---- Footer (ícones e links do rodapé) ----
        LinksExternos.configurarFooter(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessaoManager.configurarIcone(this);
    }
}