package com.example.projetodeliciasdatuty;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Pagamento extends AppCompatActivity {

    private static final double FRETE = 14.90;
    private static final int PRAZO_ENTREGA_MINUTOS = 60; // entrega em 1 hora

    private View layoutCartao, layoutPix;
    private ImageView imgQrCode;
    private Spinner spMes, spAno, spParcelas;
    private double totalGeral;
    private boolean qrGerado = false;
    private EditText[] campos;
    private CheckBox cbSalvar;
    private String ultimoCepBuscado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pagamento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView logo = findViewById(R.id.logo);
        logo.setOnClickListener(v -> startActivity(new Intent(Pagamento.this, MainActivity.class)));

        layoutCartao = findViewById(R.id.layoutCartao);
        layoutPix = findViewById(R.id.layoutPix);
        imgQrCode = findViewById(R.id.imgQrCode);
        spMes = findViewById(R.id.spMes);
        spAno = findViewById(R.id.spAno);
        spParcelas = findViewById(R.id.spParcelas);

        // ---- Resumo do pedido ----
        montarResumo();

        // ---- Listas (Spinners) ----
        List<String> meses = new ArrayList<>();
        meses.add("Selecione");
        for (int m = 1; m <= 12; m++) meses.add(String.format(Locale.US, "%02d", m));
        configurarSpinner(spMes, meses);

        List<String> anos = new ArrayList<>();
        anos.add("Selecione");
        for (int a = 2026; a <= 2036; a++) anos.add(String.valueOf(a));
        configurarSpinner(spAno, anos);

        List<String> parcelas = new ArrayList<>();
        parcelas.add("Selecione");
        for (int i = 1; i <= 6; i++) {
            parcelas.add(String.format(new Locale("pt", "BR"), "%dx de R$ %.2f", i, totalGeral / i));
        }
        configurarSpinner(spParcelas, parcelas);

        // ---- Alternar entre cartão e Pix ----
        RadioGroup rg = findViewById(R.id.rgPagamento);
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            boolean cartao = checkedId == R.id.rbCartao;
            layoutCartao.setVisibility(cartao ? View.VISIBLE : View.GONE);
            layoutPix.setVisibility(cartao ? View.GONE : View.VISIBLE);
            if (!cartao && !qrGerado) {
                gerarQrCode();
            }
        });

        // ---- Finalizar ----
        TextView btnPagar = findViewById(R.id.btnPagar);
        btnPagar.setOnClickListener(v -> finalizarPagamento(rg));

        // ---- Endereço ----
        campos = new EditText[]{
                findViewById(R.id.edtCep), findViewById(R.id.edtRua), findViewById(R.id.edtNumero),
                findViewById(R.id.edtComplemento), findViewById(R.id.edtBairro),
                findViewById(R.id.edtCidade), findViewById(R.id.edtUf)};
        cbSalvar = findViewById(R.id.cbSalvarEndereco);

        // Ao digitar 8 dígitos no CEP, consulta a API ViaCEP e preenche o resto
        campos[0].addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String cep = s.toString().replaceAll("\\D", "");
                if (cep.length() == 8 && !cep.equals(ultimoCepBuscado)) {
                    ultimoCepBuscado = cep;
                    buscarCep(cep);
                }
            }
        });

        // Preenche com o endereço salvo no perfil (Firestore)
        UsuarioManager.carregarEndereco(salvo -> {
            ultimoCepBuscado = salvo[0].replaceAll("\\D", ""); // não busca de novo o CEP salvo
            for (int i = 0; i < campos.length; i++) {
                if (campos[i].getText().toString().isEmpty()) campos[i].setText(salvo[i]);
            }
        });

        LinksExternos.configurarFooter(this);
    }

    // ---- API de CEP ----
    private void buscarCep(String cep) {
        Toast.makeText(this, "Buscando CEP...", Toast.LENGTH_SHORT).show();
        CepService.buscar(cep, new CepService.Callback() {
            @Override
            public void sucesso(CepService.Endereco e) {
                campos[1].setText(e.rua);
                campos[4].setText(e.bairro);
                campos[5].setText(e.cidade);
                campos[6].setText(e.uf);
                // CEPs de cidade pequena não têm rua: o usuário digita
                if (e.rua.isEmpty()) campos[1].requestFocus();
                else campos[2].requestFocus(); // vai direto para o número
            }

            @Override
            public void erro(String mensagem) {
                Toast.makeText(Pagamento.this, mensagem, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void montarResumo() {
        LinearLayout ll = findViewById(R.id.llItensResumo);
        Locale br = new Locale("pt", "BR");

        for (Produto p : CarrinhoManager.getProdutos()) {
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setPadding(0, 4, 0, 4);

            TextView nome = new TextView(this);
            nome.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            nome.setText(p.getNome() + " x" + p.getQuantidade());
            nome.setTextColor(Color.WHITE);
            nome.setTextSize(13);

            TextView valor = new TextView(this);
            valor.setGravity(Gravity.END);
            valor.setText(String.format(br, "R$%.2f", p.getPreco() * p.getQuantidade()));
            valor.setTextColor(Color.WHITE);
            valor.setTextSize(13);

            linha.addView(nome);
            linha.addView(valor);
            ll.addView(linha);
        }

        double itens = CarrinhoManager.getTotal();
        double frete = CarrinhoManager.getProdutos().isEmpty() ? 0 : FRETE;
        totalGeral = itens + frete;

        ((TextView) findViewById(R.id.txtValorItens)).setText(String.format(br, "R$ %.2f", itens));
        ((TextView) findViewById(R.id.txtValorFrete)).setText(String.format(br, "R$ %.2f", frete));
        ((TextView) findViewById(R.id.txtTotalGeral)).setText(String.format(br, "R$ %.2f", totalGeral));

        // ---- Prazo de entrega (aparece no fim do resumo) ----
        TextView prazo = new TextView(this);
        prazo.setText("Entrega em até 1 hora");
        prazo.setTextColor(Color.WHITE);
        prazo.setTextSize(14);
        prazo.setGravity(Gravity.CENTER);
        prazo.setPadding(0, 24, 0, 0);
        ((LinearLayout) ll.getParent()).addView(prazo);
    }

    // Horário atual do aparelho + prazo de entrega
    private String horarioPrevisto() {
        Calendar entrega = Calendar.getInstance();
        entrega.add(Calendar.MINUTE, PRAZO_ENTREGA_MINUTOS);
        return new SimpleDateFormat("dd/MM 'às' HH:mm", new Locale("pt", "BR"))
                .format(entrega.getTime());
    }

    private void configurarSpinner(Spinner sp, List<String> itens) {
        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, itens);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
    }

    private void gerarQrCode() {
        try {
            String conteudo = String.format(new Locale("pt", "BR"),
                    "Delicias da Tuty - Pedido - Total R$ %.2f", totalGeral);
            int tamanho = 600;
            BitMatrix matriz = new MultiFormatWriter()
                    .encode(conteudo, BarcodeFormat.QR_CODE, tamanho, tamanho);

            Bitmap bmp = Bitmap.createBitmap(tamanho, tamanho, Bitmap.Config.RGB_565);
            for (int x = 0; x < tamanho; x++) {
                for (int y = 0; y < tamanho; y++) {
                    bmp.setPixel(x, y, matriz.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            imgQrCode.setImageBitmap(bmp);
            qrGerado = true;
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível gerar o QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private void finalizarPagamento(RadioGroup rg) {
        if (CarrinhoManager.getProdutos().isEmpty()) {
            Toast.makeText(this, "Seu carrinho está vazio", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] end = new String[campos.length];
        for (int i = 0; i < campos.length; i++) end[i] = campos[i].getText().toString().trim();
        end[0] = end[0].replaceAll("\\D", ""); // aceita "01001-000" ou "01001000"

        if (end[0].length() != 8 || end[1].isEmpty() || end[2].isEmpty()
                || end[4].isEmpty() || end[5].isEmpty() || end[6].length() != 2) {
            Toast.makeText(this, "Preencha o endereço de entrega", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rg.getCheckedRadioButtonId() == R.id.rbCartao) {
            String numero = ((EditText) findViewById(R.id.edtNumeroCartao)).getText().toString().trim();
            String titular = ((EditText) findViewById(R.id.edtTitular)).getText().toString().trim();
            String cpf = ((EditText) findViewById(R.id.edtCpf)).getText().toString().trim();
            String cvv = ((EditText) findViewById(R.id.edtCvv)).getText().toString().trim();

            if (numero.length() != 16 || titular.isEmpty() || cpf.length() != 11 || cvv.length() != 3
                    || spMes.getSelectedItemPosition() == 0
                    || spAno.getSelectedItemPosition() == 0
                    || spParcelas.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Preencha todos os dados do cartão", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Salva o endereço no perfil do Firestore (só se estiver logado)
        if (cbSalvar.isChecked()) UsuarioManager.salvarEndereco(end);

        // ---- Guarda o pedido para aparecer em "Meus pedidos" ----
        Locale br = new Locale("pt", "BR");
        StringBuilder pedido = new StringBuilder();
        pedido.append("Pedido de ")
                .append(new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", br).format(Calendar.getInstance().getTime()))
                .append("\n");
        for (Produto p : CarrinhoManager.getProdutos()) {
            pedido.append("• ").append(p.getNome()).append(" x").append(p.getQuantidade()).append("\n");
        }
        pedido.append(String.format(br, "Total: R$ %.2f", totalGeral))
                .append(rg.getCheckedRadioButtonId() == R.id.rbCartao ? " (Cartão)" : " (Pix)");
        Dados.salvarPedido(this, pedido.toString());

        CarrinhoManager.limpar();

        // ---- Confirmação com o horário previsto de entrega ----
        new AlertDialog.Builder(this)
                .setTitle("Pedido realizado com sucesso!")
                .setMessage("Previsão de entrega: até " + horarioPrevisto() + ".")
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> {
                    Intent intent = new Intent(Pagamento.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}