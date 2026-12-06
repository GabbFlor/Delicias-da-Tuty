package com.example.projetodeliciasdatuty;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Cadastro, login e perfil do usuário usando Firebase.
 * - Firebase Authentication: e-mail e senha (a senha NÃO fica mais salva no aparelho)
 * - Cloud Firestore: coleção "usuarios", um documento por usuário (id = uid)
 */
public class UsuarioManager {

    // Resposta assíncrona (o Firebase responde pela internet, não na hora)
    public interface Callback<T> {
        void sucesso(T resultado);

        default void erro(String mensagem) { }
    }

    private static FirebaseAuth auth() {
        return FirebaseAuth.getInstance();
    }

    private static DocumentReference perfil(String uid) {
        return FirebaseFirestore.getInstance().collection("usuarios").document(uid);
    }

    // ---------------- Cadastro ----------------
    public static void cadastrar(String nome, String email, String telefone, String senha,
                                 Callback<Void> cb) {
        auth().createUserWithEmailAndPassword(email, senha)
                .addOnSuccessListener(res -> {
                    FirebaseUser u = res.getUser();
                    if (u == null) {
                        cb.erro("Não foi possível criar a conta");
                        return;
                    }

                    Map<String, Object> dados = new HashMap<>();
                    dados.put("nome", nome);
                    dados.put("email", email.toLowerCase());
                    dados.put("telefone", telefone);
                    dados.put("criadoEm", FieldValue.serverTimestamp());

                    // 1) guarda o nome no próprio usuário do Auth  2) salva o perfil no Firestore
                    u.updateProfile(new UserProfileChangeRequest.Builder()
                                    .setDisplayName(nome).build())
                            .continueWithTask(t -> perfil(u.getUid()).set(dados))
                            .addOnSuccessListener(x -> cb.sucesso(null))
                            .addOnFailureListener(e ->
                                    cb.erro("Conta criada, mas não foi possível salvar o perfil"));
                })
                .addOnFailureListener(e -> cb.erro(traduzir(e)));
    }

    // ---------------- Login ----------------
    // Devolve o nome do usuário
    public static void entrar(String email, String senha, Callback<String> cb) {
        auth().signInWithEmailAndPassword(email, senha)
                .addOnSuccessListener(res -> {
                    FirebaseUser u = res.getUser();
                    String nome = u != null ? u.getDisplayName() : null;
                    if (nome != null && !nome.isEmpty() || u == null) {
                        cb.sucesso(nome == null ? "" : nome);
                        return;
                    }
                    // Se o nome não estiver no Auth, busca no Firestore
                    perfil(u.getUid()).get()
                            .addOnSuccessListener(doc -> {
                                String n = doc.getString("nome");
                                cb.sucesso(n == null ? "" : n);
                            })
                            .addOnFailureListener(e -> cb.sucesso(""));
                })
                .addOnFailureListener(e -> cb.erro(traduzir(e)));
    }

    private static String traduzir(Exception e) {
        if (e instanceof FirebaseAuthUserCollisionException) return "Este e-mail já está cadastrado";
        if (e instanceof FirebaseAuthWeakPasswordException) return "A senha deve ter pelo menos 6 caracteres";
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) return "E-mail ou senha incorretos";
        if (e instanceof FirebaseNetworkException) return "Sem conexão com a internet";
        return "Erro: " + e.getMessage();
    }

    // ---------------- Endereço (fica no perfil do Firestore) ----------------
    // Ordem: cep, rua, número, complemento, bairro, cidade, uf
    private static final String[] CH = {"cep", "rua", "numero", "complemento", "bairro", "cidade", "uf"};

    public static void salvarEndereco(String[] v) {
        FirebaseUser u = auth().getCurrentUser();
        if (u == null) return;

        Map<String, Object> end = new HashMap<>();
        for (int i = 0; i < CH.length; i++) end.put(CH[i], v[i]);

        Map<String, Object> dados = new HashMap<>();
        dados.put("endereco", end);
        perfil(u.getUid()).set(dados, SetOptions.merge());
    }

    public static void carregarEndereco(Callback<String[]> cb) {
        String[] vazio = new String[CH.length];
        Arrays.fill(vazio, "");

        FirebaseUser u = auth().getCurrentUser();
        if (u == null) {
            cb.sucesso(vazio);
            return;
        }

        perfil(u.getUid()).get()
                .addOnSuccessListener(doc -> {
                    Object o = doc.get("endereco");
                    Map<?, ?> end = o instanceof Map ? (Map<?, ?>) o : null;
                    String[] v = new String[CH.length];
                    for (int i = 0; i < CH.length; i++) {
                        Object x = end == null ? null : end.get(CH[i]);
                        v[i] = x == null ? "" : x.toString();
                    }
                    cb.sucesso(v);
                })
                .addOnFailureListener(e -> cb.sucesso(vazio));
    }

    // ---------------- "Lembrar e-mail" (só no aparelho; a senha não é guardada) ----------------
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("usuarios", Context.MODE_PRIVATE);
    }

    public static void lembrarEmail(Context c, String email) {
        prefs(c).edit().putString("lembrar_email", email).remove("lembrar_senha").apply();
    }

    public static void esquecer(Context c) {
        prefs(c).edit().remove("lembrar_email").remove("lembrar_senha").apply();
    }

    public static String getEmailLembrado(Context c) {
        return prefs(c).getString("lembrar_email", "");
    }
}