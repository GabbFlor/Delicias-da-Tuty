package com.example.projetodeliciasdatuty;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Consome a API pública ViaCEP: https://viacep.com.br/ws/{cep}/json/
 * A requisição roda numa thread separada e a resposta volta na thread da tela.
 */
public class CepService {

    public static class Endereco {
        public String rua, bairro, cidade, uf;
    }

    public interface Callback {
        void sucesso(Endereco e);

        void erro(String mensagem);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());

    public static void buscar(String cep, Callback cb) {
        executor.execute(() -> {
            HttpURLConnection con = null;
            try {
                URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/");
                con = (HttpURLConnection) url.openConnection();
                con.setConnectTimeout(8000);
                con.setReadTimeout(8000);

                if (con.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new IOException("HTTP " + con.getResponseCode());
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = br.readLine()) != null) sb.append(linha);
                }

                JSONObject json = new JSONObject(sb.toString());
                if (json.optBoolean("erro", false)) {
                    main.post(() -> cb.erro("CEP não encontrado"));
                    return;
                }

                Endereco e = new Endereco();
                e.rua = json.optString("logradouro");
                e.bairro = json.optString("bairro");
                e.cidade = json.optString("localidade");
                e.uf = json.optString("uf");
                main.post(() -> cb.sucesso(e));

            } catch (Exception ex) {
                main.post(() -> cb.erro("Não foi possível consultar o CEP"));
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }
}