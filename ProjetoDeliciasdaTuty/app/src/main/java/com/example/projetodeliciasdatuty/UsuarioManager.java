package com.example.projetodeliciasdatuty;

import android.content.Context;
import android.content.SharedPreferences;

public class UsuarioManager {

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("usuarios", Context.MODE_PRIVATE);
    }

    public static boolean existe(Context c, String email) {
        return prefs(c).contains("senha_" + email.toLowerCase());
    }

    public static void cadastrar(Context c, String nome, String email, String telefone, String senha) {
        String e = email.toLowerCase();
        prefs(c).edit()
                .putString("nome_" + e, nome)
                .putString("telefone_" + e, telefone)
                .putString("senha_" + e, senha)
                .apply();
    }

    public static boolean validar(Context c, String email, String senha) {
        String salva = prefs(c).getString("senha_" + email.toLowerCase(), null);
        return salva != null && salva.equals(senha);
    }

    public static String getNome(Context c, String email) {
        return prefs(c).getString("nome_" + email.toLowerCase(), "");
    }

    // Endereço de entrega: cep, rua, número, complemento, bairro, cidade, uf
    private static final String[] CH = {"cep", "rua", "numero", "complemento", "bairro", "cidade", "uf"};

    public static void salvarEndereco(Context c, String email, String[] v) {
        SharedPreferences.Editor e = prefs(c).edit();
        for (int i = 0; i < CH.length; i++) e.putString("end_" + CH[i] + "_" + email.toLowerCase(), v[i]);
        e.apply();
    }

    public static String[] getEndereco(Context c, String email) {
        String[] v = new String[CH.length];
        for (int i = 0; i < CH.length; i++) v[i] = prefs(c).getString("end_" + CH[i] + "_" + email.toLowerCase(), "");
        return v;
    }

    // "Lembrar senha"
    public static void lembrar(Context c, String email, String senha) {
        prefs(c).edit().putString("lembrar_email", email).putString("lembrar_senha", senha).apply();
    }

    public static void esquecer(Context c) {
        prefs(c).edit().remove("lembrar_email").remove("lembrar_senha").apply();
    }

    public static String getEmailLembrado(Context c) {
        return prefs(c).getString("lembrar_email", "");
    }

    public static String getSenhaLembrada(Context c) {
        return prefs(c).getString("lembrar_senha", "");
    }
}