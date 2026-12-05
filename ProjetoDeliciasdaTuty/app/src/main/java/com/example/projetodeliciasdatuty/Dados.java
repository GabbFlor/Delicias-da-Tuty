package com.example.projetodeliciasdatuty;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class Dados {
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("dados", Context.MODE_PRIVATE);
    }

    public static String pedidos(Context c) {
        return prefs(c).getString("ped_" + SessaoManager.getEmail(), "");
    }

    public static void salvarPedido(Context c, String pedido) {
        prefs(c).edit().putString("ped_" + SessaoManager.getEmail(), pedido + "\n\n" + pedidos(c)).apply();
    }

    public static Set<String> favoritos(Context c) {
        return new HashSet<>(prefs(c).getStringSet("fav_" + SessaoManager.getEmail(), new HashSet<>()));
    }

    // Adiciona se não existe; remove se já existe
    public static void alternarFavorito(Context c, String nome) {
        Set<String> f = favoritos(c);
        if (!f.remove(nome)) f.add(nome);
        prefs(c).edit().putStringSet("fav_" + SessaoManager.getEmail(), f).apply();
    }
}