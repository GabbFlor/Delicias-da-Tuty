
package com.example.projetodeliciasdatuty;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

public class MainActivity extends AppCompatActivity {

    // ---- Carrossel 1 (sem setas) ----
    private ViewPager2 viewPager;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private static final long INTERVALO = 5000L;

    private final int[] imagens = {
            R.drawable.carrossel1,
            R.drawable.carrossel2
    };

    private final Runnable autoScroll = new Runnable() {
        @Override
        public void run() {
            proximo();
            handler.postDelayed(this, INTERVALO);
        }
    };

    // ---- Carrossel 2 (com setas) ----
    private ViewPager2 viewPagerLancamentos;

    private final Handler handlerLancamentos =
            new Handler(Looper.getMainLooper());

    private final int[] imagensLancamentos = {
            R.drawable.lancamentos1,
            R.drawable.lancamentos2,
            R.drawable.lancamentos3,
            R.drawable.lancamentos4,
            R.drawable.lancamentos5,
            R.drawable.lancamentos6
    };

    private final Runnable autoScrollLancamentos = new Runnable() {
        @Override
        public void run() {
            proximoLancamento();
            handlerLancamentos.postDelayed(this, INTERVALO);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // ---- Texto Produtos ----
        TextView textoProdutos = findViewById(R.id.txtProdutos);

        textoProdutos.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    TelaProdutos.class
            );

            startActivity(intent);
        });

        // ---- Ícone Login ----
        ImageView login = findViewById(R.id.login);

        login.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    Login.class
            );

            startActivity(intent);
        });

        // ---- Ícone Carrinho ----
        ImageView carrinho = findViewById(R.id.carrinho);

        carrinho.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    Carrinho.class
            );

            startActivity(intent);
        });

        // ---- Botão carrinhoPao ----
        View carrinhoPao = findViewById(R.id.carrinhoPao);

        carrinhoPao.setOnClickListener(v -> {

            CarrinhoManager.adicionar(
                    "Pão de Mel Gourmet",
                    6.00
            );

            Toast.makeText(
                    MainActivity.this,
                    "Produto adicionado!",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // ---- Botão carrinhoBrig ----
        View carrinhoBrig = findViewById(R.id.carrinhoBrig);

        carrinhoBrig.setOnClickListener(v -> {

            CarrinhoManager.adicionar(
                    "Brigadeiro Gourmet de Chocolate",
                    2.50
            );

            Toast.makeText(
                    MainActivity.this,
                    "Produto adicionado!",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // ---- Botão carrinhoPalha ----
        View carrinhoPalha = findViewById(R.id.carrinhoPalha);

        carrinhoPalha.setOnClickListener(v -> {

            CarrinhoManager.adicionar(
                    "Palha Italiana Artesanal",
                    6.00
            );

            Toast.makeText(
                    MainActivity.this,
                    "Produto adicionado!",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // ---- Carrossel 1 ----
        viewPager = findViewById(R.id.viewPagerPromo);

        viewPager.setAdapter(new CarrosselAdapter(imagens));

        viewPager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {

                    @Override
                    public void onPageScrollStateChanged(int state) {

                        if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                            reiniciarTimer();
                        }
                    }
                }
        );

        // ---- Carrossel 2 ----
        viewPagerLancamentos =
                findViewById(R.id.viewPagerLancamentos);

        viewPagerLancamentos.setAdapter(
                new CarrosselAdapter(imagensLancamentos)
        );

        // ---- Setas do carrossel 2 ----
        ImageView setaEsquerda = findViewById(R.id.setaEsquerda);

        ImageView setaDireita = findViewById(R.id.setaDireita);

        setaDireita.setOnClickListener(v -> {
            proximoLancamento();
            reiniciarTimerLancamentos();
        });

        setaEsquerda.setOnClickListener(v -> {
            anteriorLancamento();
            reiniciarTimerLancamentos();
        });

        viewPagerLancamentos.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {

                    @Override
                    public void onPageScrollStateChanged(int state) {

                        if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                            reiniciarTimerLancamentos();
                        }
                    }
                }
        );

        // ---- Links do rodapé ----
        LinksExternos.configurarFooter(this);
    }

    // ---- Funções do carrossel 1 ----

    private void proximo() {

        int total = imagens.length;

        viewPager.setCurrentItem(
                (viewPager.getCurrentItem() + 1) % total
        );
    }

    private void reiniciarTimer() {

        handler.removeCallbacks(autoScroll);

        handler.postDelayed(autoScroll, INTERVALO);
    }

    // ---- Funções do carrossel 2 ----

    private void proximoLancamento() {

        int total = imagensLancamentos.length;

        viewPagerLancamentos.setCurrentItem(
                (viewPagerLancamentos.getCurrentItem() + 1) % total
        );
    }

    private void anteriorLancamento() {

        int total = imagensLancamentos.length;

        viewPagerLancamentos.setCurrentItem(
                (viewPagerLancamentos.getCurrentItem() - 1 + total) % total
        );
    }

    private void reiniciarTimerLancamentos() {

        handlerLancamentos.removeCallbacks(autoScrollLancamentos);

        handlerLancamentos.postDelayed(
                autoScrollLancamentos,
                INTERVALO
        );
    }

    // ---- Quando a tela aparece ----

    @Override
    protected void onResume() {
        super.onResume();
        SessaoManager.configurarIcone(this);
        reiniciarTimer();
        reiniciarTimerLancamentos();
    }

    // ---- Quando a tela sai de foco ----

    @Override
    protected void onPause() {
        super.onPause();

        handler.removeCallbacks(autoScroll);

        handlerLancamentos.removeCallbacks(autoScrollLancamentos);
    }
}
