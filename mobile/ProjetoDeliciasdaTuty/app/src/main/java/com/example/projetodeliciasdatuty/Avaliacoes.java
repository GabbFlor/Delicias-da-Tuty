package com.example.projetodeliciasdatuty;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Tela de avaliações: o cliente escolhe o produto, dá nota, escreve um comentário
 * e tira uma foto com a CÂMERA do aparelho. Tudo fica salvo no Firestore
 * (coleção "avaliacoes"); a foto vai como texto Base64 dentro do próprio documento.
 */
public class Avaliacoes extends AppCompatActivity {

    private Spinner spProduto;
    private RatingBar rbNota;
    private EditText edtComentario;
    private ImageView imgFoto;
    private TextView btnEnviar;
    private LinearLayout lista;
    private Bitmap foto;

    // Abre o app de câmera e devolve a foto (miniatura)
    private final ActivityResultLauncher<Void> camera =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bmp -> {
                if (bmp != null) {
                    foto = bmp;
                    imgFoto.setImageBitmap(bmp);
                    imgFoto.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_avaliacoes);

        // ---- Header (igual às outras telas) ----
        findViewById(R.id.logo).setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
        findViewById(R.id.carrinho).setOnClickListener(v -> startActivity(new Intent(this, Carrinho.class)));
        findViewById(R.id.txtProdutos).setOnClickListener(v -> startActivity(new Intent(this, TelaProdutos.class)));

        spProduto = findViewById(R.id.spProduto);
        rbNota = findViewById(R.id.rbNota);
        edtComentario = findViewById(R.id.edtComentario);
        imgFoto = findViewById(R.id.imgFoto);
        btnEnviar = findViewById(R.id.btnEnviar);
        lista = findViewById(R.id.listaAvaliacoes);

        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Catalogo.nomesParaAvaliar());
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProduto.setAdapter(ad);

        findViewById(R.id.btnFoto).setOnClickListener(v -> abrirCamera());
        btnEnviar.setOnClickListener(v -> enviar());

        LinksExternos.configurarFooter(this);
        carregar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SessaoManager.configurarIcone(this); // ícone verde + menu quando logado
    }

    // ---------------- Câmera ----------------
    private void abrirCamera() {
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            Toast.makeText(this, "Este aparelho não tem câmera", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            camera.launch(null);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Nenhum app de câmera encontrado", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------------- Enviar avaliação ----------------
    private void enviar() {
        if (!SessaoManager.estaLogado()) {
            Toast.makeText(this, "Faça login para avaliar", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            return;
        }

        int nota = Math.round(rbNota.getRating());
        String comentario = edtComentario.getText().toString().trim();

        if (nota == 0) {
            Toast.makeText(this, "Dê uma nota de 1 a 5 estrelas", Toast.LENGTH_SHORT).show();
            return;
        }
        if (comentario.isEmpty()) {
            Toast.makeText(this, "Escreva um comentário", Toast.LENGTH_SHORT).show();
            return;
        }

        String autor = SessaoManager.getNome().isEmpty() ? SessaoManager.getEmail() : SessaoManager.getNome();

        Map<String, Object> dados = new HashMap<>();
        dados.put("uid", SessaoManager.getUid());
        dados.put("autor", autor);
        dados.put("produto", String.valueOf(spProduto.getSelectedItem()));
        dados.put("nota", nota);
        dados.put("comentario", comentario);
        dados.put("foto", foto == null ? null : paraBase64(foto));
        dados.put("data", FieldValue.serverTimestamp());

        btnEnviar.setEnabled(false);
        FirebaseFirestore.getInstance().collection("avaliacoes").add(dados)
                .addOnSuccessListener(ref -> {
                    btnEnviar.setEnabled(true);
                    Toast.makeText(this, "Avaliação enviada. Obrigado!", Toast.LENGTH_SHORT).show();
                    limparFormulario();
                    carregar();
                })
                .addOnFailureListener(e -> {
                    btnEnviar.setEnabled(true);
                    Toast.makeText(this, "Não foi possível enviar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void limparFormulario() {
        rbNota.setRating(0);
        edtComentario.setText("");
        foto = null;
        imgFoto.setImageDrawable(null);
        imgFoto.setVisibility(View.GONE);
    }

    // ---------------- Listar avaliações ----------------
    private void carregar() {
        FirebaseFirestore.getInstance().collection("avaliacoes")
                .orderBy("data", Query.Direction.DESCENDING)
                .limit(30)
                .get()
                .addOnSuccessListener(snap -> {
                    lista.removeAllViews();
                    if (snap.isEmpty()) {
                        lista.addView(texto("Nenhuma avaliação ainda. Seja o primeiro!", 15, false));
                        return;
                    }
                    for (DocumentSnapshot d : snap.getDocuments()) lista.addView(cartao(d));
                })
                .addOnFailureListener(e -> {
                    lista.removeAllViews();
                    lista.addView(texto("Não foi possível carregar as avaliações.", 15, false));
                });
    }

    private View cartao(DocumentSnapshot d) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(14), dp(12), dp(14), dp(12));

        c.setBackgroundResource(R.drawable.bg_card_produto); // mesmo fundo dos cards de produto

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        c.setLayoutParams(lp);

        Long notaL = d.getLong("nota");
        int nota = notaL == null ? 0 : notaL.intValue();
        StringBuilder estrelas = new StringBuilder();
        for (int i = 1; i <= 5; i++) estrelas.append(i <= nota ? "★" : "☆");

        c.addView(texto(valor(d, "produto"), 16, true));
        TextView tvEstrelas = texto(estrelas.toString(), 18, false);
        tvEstrelas.setTextColor(Color.parseColor("#F5A623"));
        c.addView(tvEstrelas);
        c.addView(texto(valor(d, "comentario"), 15, false));

        String fotoB64 = d.getString("foto");
        if (fotoB64 != null && !fotoB64.isEmpty()) {
            Bitmap bmp = deBase64(fotoB64);
            if (bmp != null) {
                ImageView img = new ImageView(this);
                img.setImageBitmap(bmp);
                img.setAdjustViewBounds(true);
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(180));
                ip.setMargins(0, dp(8), 0, dp(4));
                img.setLayoutParams(ip);
                c.addView(img);
            }
        }

        TextView autor = texto("por " + valor(d, "autor"), 13, false);
        autor.setAlpha(0.7f);
        c.addView(autor);
        return c;
    }

    // ---------------- Auxiliares ----------------
    private TextView texto(String s, int tamanho, boolean negrito) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(tamanho);
        t.setTextColor(getColor(R.color.rosa_texto));
        if (negrito) t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(2), 0, dp(2));
        return t;
    }

    private static String valor(DocumentSnapshot d, String campo) {
        String v = d.getString(campo);
        return v == null ? "" : v;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private static String paraBase64(Bitmap bmp) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private static Bitmap deBase64(String s) {
        try {
            byte[] b = Base64.decode(s, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(b, 0, b.length);
        } catch (Exception e) {
            return null;
        }
    }
}