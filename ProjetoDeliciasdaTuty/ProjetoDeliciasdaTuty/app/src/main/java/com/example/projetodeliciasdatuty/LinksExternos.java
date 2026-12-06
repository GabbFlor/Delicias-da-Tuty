package com.example.projetodeliciasdatuty;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class LinksExternos {

    // TROQUE pelos dados reais da loja
    private static final String INSTAGRAM = "deliciasdatuty";   // só o usuário, sem o "@"
    public static final String WHATSAPP = "5511999999999";     // 55 + DDD + número, só dígitos
    private static final String EMAIL = "contato@exemplo.com";

    public static void configurarFooter(Activity a) {
        // Ícones brancos com fundo igual ao do footer
        pintarIcone(a, R.id.imgEmail);
        pintarIcone(a, R.id.imgInstagram);
        pintarIcone(a, R.id.imgWhatsapp);

        View email = a.findViewById(R.id.imgEmail);
        View insta = a.findViewById(R.id.imgInstagram);
        View whats = a.findViewById(R.id.imgWhatsapp);
        View contato = a.findViewById(R.id.txtContato);
        View sobre = a.findViewById(R.id.txtSobre);

        if (email != null) {
            email.setOnClickListener(v -> abrir(a, new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("mailto:" + EMAIL))));
        }
        if (insta != null) {
            insta.setOnClickListener(v -> abrir(a, new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.instagram.com/" + INSTAGRAM))));
        }
        if (whats != null) {
            whats.setOnClickListener(v -> abrir(a, new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + WHATSAPP))));
        }
        // "Contato" abre o WhatsApp, igual ao ícone
        if (contato != null) {
            contato.setOnClickListener(v -> abrir(a, new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/" + WHATSAPP))));
        }
        // "Avaliações": funciona em qualquer tela que tiver um TextView com id txtAvaliacoes
        View avaliacoes = a.findViewById(R.id.txtAvaliacoes);
        if (avaliacoes != null && !(a instanceof Avaliacoes)) {
            avaliacoes.setOnClickListener(v -> a.startActivity(new Intent(a, Avaliacoes.class)));
        }
        // "Sobre": ainda sem tela; mostra um aviso até você criar a página
        if (sobre != null) {
            sobre.setOnClickListener(v ->
                    Toast.makeText(a, "Em breve", Toast.LENGTH_SHORT).show());
        }
    }

    // Deixa o desenho do ícone branco e o fundo igual à cor do footer
    // Fundo igual ao do footer e desenho branco
    private static void pintarIcone(Activity a, int idImagem) {
        ImageView img = a.findViewById(idImagem);
        if (img == null) return;

        int rosa = ContextCompat.getColor(a, R.color.rosaFooter);
        float r = (255 - Color.red(rosa)) / 255f;
        float g = (255 - Color.green(rosa)) / 255f;
        float b = (255 - Color.blue(rosa)) / 255f;

        ColorMatrix cm = new ColorMatrix(new float[]{
                r, 0, 0, 0, Color.red(rosa),
                0, g, 0, 0, Color.green(rosa),
                0, 0, b, 0, Color.blue(rosa),
                0, 0, 0, 1, 0
        });
        img.setColorFilter(new ColorMatrixColorFilter(cm));
    }

    private static void abrir(Activity a, Intent intent) {
        try {
            a.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(a, "Não foi possível abrir o link", Toast.LENGTH_SHORT).show();
        }
    }
}