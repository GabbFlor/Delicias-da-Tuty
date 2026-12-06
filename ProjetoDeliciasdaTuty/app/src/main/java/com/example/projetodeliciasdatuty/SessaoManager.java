package com.example.projetodeliciasdatuty;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.widget.ImageView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * A sessão agora vem do Firebase Authentication.
 * O Firebase mantém o usuário logado mesmo depois de fechar o app.
 */
public class SessaoManager {

    private static FirebaseUser usuario() {
        return FirebaseAuth.getInstance().getCurrentUser();
    }

    public static boolean estaLogado() {
        return usuario() != null;
    }

    public static String getUid() {
        FirebaseUser u = usuario();
        return u == null ? "" : u.getUid();
    }

    public static String getEmail() {
        FirebaseUser u = usuario();
        return u == null || u.getEmail() == null ? "" : u.getEmail().toLowerCase();
    }

    public static String getNome() {
        FirebaseUser u = usuario();
        return u == null || u.getDisplayName() == null ? "" : u.getDisplayName();
    }

    public static void sair() {
        FirebaseAuth.getInstance().signOut();
        CarrinhoManager.limpar(); // esvazia o carrinho ao sair
    }

    // Ícone de login: verde + menu quando logado
    public static void configurarIcone(Activity a) {
        ImageView ic = a.findViewById(R.id.login);
        if (ic == null) return;

        if (estaLogado()) {
            ic.setColorFilter(Color.parseColor("#2E7D32"));
            String nome = getNome().isEmpty() ? getEmail() : getNome();
            String[] opcoes = {"Meus pedidos", "Favoritos", "Avaliações", "Sair"};

            ic.setOnClickListener(v -> new AlertDialog.Builder(a)
                    .setTitle("Olá, " + nome + "!")
                    .setItems(opcoes, (d, which) -> {
                        switch (which) {
                            case 0: a.startActivity(new Intent(a, MeusPedidos.class)); break;
                            case 1: a.startActivity(new Intent(a, Favoritos.class)); break;
                            case 2: a.startActivity(new Intent(a, Avaliacoes.class)); break;
                            case 3: sair(); a.recreate(); break;
                        }
                    })
                    .show());
        } else {
            ic.clearColorFilter();
            ic.setOnClickListener(v -> a.startActivity(new Intent(a, Login.class)));
        }
    }
}