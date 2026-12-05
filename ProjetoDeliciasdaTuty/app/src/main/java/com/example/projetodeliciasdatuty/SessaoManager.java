package com.example.projetodeliciasdatuty;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.widget.ImageView;

public class SessaoManager {

    private static boolean logado = false;
    private static String email = "", nome = "";

    public static boolean estaLogado() { return logado; }
    public static String getEmail() { return email; }

    public static void entrar(String e, String n) {
        logado = true;
        email = e.toLowerCase();
        nome = n;
    }

    public static void sair() {
        logado = false;
        email = "";
        nome = "";
        CarrinhoManager.limpar(); // esvazia o carrinho ao sair
    }

    // Ícone de login: verde + menu "Olá, nome / Sair" quando logado
    public static void configurarIcone(Activity a) {
        ImageView ic = a.findViewById(R.id.login);
        if (ic == null) return;
        if (logado) {
            ic.setColorFilter(Color.parseColor("#2E7D32"));
            ic.setOnClickListener(v -> new AlertDialog.Builder(a)
                    .setTitle("Olá, " + (nome.isEmpty() ? email : nome) + "!")
                    .setPositiveButton("Sair", (d, w) -> { sair(); a.recreate(); })
                    .setNegativeButton("Meus pedidos", (d, w) -> a.startActivity(new Intent(a, MeusPedidos.class)))
                    .setNeutralButton("Favoritos", (d, w) -> a.startActivity(new Intent(a, Favoritos.class)))
                    .show());
        } else {
            ic.clearColorFilter();
            ic.setOnClickListener(v -> a.startActivity(new Intent(a, Login.class)));
        }
    }
}