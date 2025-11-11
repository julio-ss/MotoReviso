package com.jss.motoreviso;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_IMAGENS = 100;
    private ImageView bannerImageView;
    private ImageButton btnSelecionarImagens;
    private List<Uri> listaImagens = new ArrayList<>();
    private int imagemAtual = 0;
    private Handler handler = new Handler();
    private Runnable trocaImagemRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bannerImageView = findViewById(R.id.bannerImageView);
        btnSelecionarImagens = findViewById(R.id.btnSelecionarImagens);

        btnSelecionarImagens.setOnClickListener(v -> abrirGaleria());

        // Runnable para trocar imagens a cada 3 segundos
        trocaImagemRunnable = new Runnable() {
            @Override
            public void run() {
                if (!listaImagens.isEmpty()) {
                    bannerImageView.setImageURI(listaImagens.get(imagemAtual));
                    imagemAtual = (imagemAtual + 1) % listaImagens.size();
                    handler.postDelayed(this, 3000);
                }
            }
        };

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                btnSelecionarImagens.setAlpha(30);
                btnSelecionarImagens.setBackgroundColor(R.color.metalic_blue_transparent);
            }
        },10000);
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Selecione as imagens"), REQUEST_CODE_IMAGENS);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_IMAGENS && resultCode == RESULT_OK) {
            listaImagens.clear();

            if (data.getClipData() != null) {
                // Múltiplas imagens selecionadas
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri imagemUri = data.getClipData().getItemAt(i).getUri();
                    listaImagens.add(imagemUri);
                }
            } else if (data.getData() != null) {
                // Apenas uma imagem selecionada
                Uri imagemUri = data.getData();
                listaImagens.add(imagemUri);
            }

            imagemAtual = 0;
            handler.removeCallbacks(trocaImagemRunnable);
            handler.post(trocaImagemRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(trocaImagemRunnable);
    }


}