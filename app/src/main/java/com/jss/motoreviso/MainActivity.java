package com.jss.motoreviso;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.jss.motoreviso.login.BancoHelperLogin;
import com.jss.motoreviso.usr_custom.DBHelper;
import com.jss.motoreviso.usr_custom.PersonalizacaoFragment;
import com.jss.motoreviso.usr_custom.VisualizarPersonalizacaoFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;


public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    static final int REQUEST_CODE_IMAGENS = 100;
    ImageView bannerImageView;
    List<Uri> listaImagens = new ArrayList<>();
    int imagemAtual = 0;
    Handler handler = new Handler();
    Runnable trocaImagemRunnable;
    FloatingActionButton fabMenu, fabSelecImg, fabDefinfo;
    LinearLayout layoutBotoes;
    boolean menuAberto = false;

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

        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                Log.d("Biometria", "Pode usar biometria");
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Log.d("Biometria", "Dispositivo não tem hardware biométrico");
                break;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Log.d("Biometria", "Hardware biométrico indisponível");
                break;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                Log.d("Biometria", "Nenhuma biometria cadastrada");
                break;
        }

        // Inicializar componentes + listeners
        fabMenu = findViewById(R.id.fabMenu);
        fabMenu.setOnClickListener(this);
        fabSelecImg = findViewById(R.id.fabSelecImg);
        fabSelecImg.setOnClickListener(this);
        fabDefinfo = findViewById(R.id.fabDefInfo);
        fabDefinfo.setOnClickListener(this);

        // Banner + Linear buttons
        bannerImageView = findViewById(R.id.bannerImageView);
        layoutBotoes = findViewById(R.id.lnFabLayout);

        // Carregar informações de personalização do usuário
        carregarFragmentComAnimacao(new PersonalizacaoFragment());

        // Resgata usuário logado
        String usuario = getIntent().getStringExtra("usuario");
        if (usuario == null || usuario.isEmpty()) {
            Log.e("MainActivity", "Usuário não recebido via Intent");
            Toast.makeText(this, "Erro ao carregar usuário. Retorne ao login.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Carregar imagens do usuário
        DBHelper dbHelper = new DBHelper(this);
        List<String> caminhos = dbHelper.obterCaminhosImagensPorUsuario(usuario, this);

        // Preparar lista de imagens
        listaImagens.clear();
        for (String path : caminhos) {
            File file = new File(path);
            if (file.exists()) {
                listaImagens.add(Uri.fromFile(file));
            }
        }

        // Efetua a troca de imagens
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

        handler.post(trocaImagemRunnable);
        carregarFragmentComAnimacao(new VisualizarPersonalizacaoFragment());
    }


    // Método para iniciar um fragment
    private void iniciarFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        transaction.replace(R.id.frameLayout, fragment);
        transaction.commit();
    }

    public void carregarFragmentComAnimacao(Fragment novoFragmento) {
        FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction();

        transaction.setCustomAnimations(
                R.anim.fragment_enter,       // animação de entrada
                R.anim.fragment_exit,        // animação de saída
                R.anim.fragment_pop_enter,   // animação de entrada ao voltar
                R.anim.fragment_pop_exit     // animação de saída ao voltar
        );

        transaction.replace(R.id.frameLayout, novoFragmento);
        transaction.addToBackStack(null); // permite voltar
        transaction.commit();
    }


    // Métodos para mostrar e esconder o menu
    private void mostrarMenu() {
        layoutBotoes.setVisibility(View.VISIBLE);
        layoutBotoes.setAlpha(0f);
        layoutBotoes.setTranslationY(50f);
        layoutBotoes.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    // Métodos para mostrar e esconder o menu
    private void esconderMenu() {
        layoutBotoes.animate()
                .alpha(0f)
                .translationY(50f)
                .setDuration(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> layoutBotoes.setVisibility(View.GONE))
                .start();
    }

    // Método para abrir a galeria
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

        if (requestCode == REQUEST_CODE_IMAGENS && resultCode == RESULT_OK && data != null) {
            List<String> caminhosSelecionados = new ArrayList<>();
            List<String> idUser = new ArrayList<>();

            if (data.getClipData() != null) {
                // Múltiplas imagens selecionadas
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    String caminho = getPathFromUri(imageUri);
                    if (caminho != null) {
                        caminhosSelecionados.add(caminho);
                    }
                }
            } else if (data.getData() != null) {
                // Apenas uma imagem selecionada
                Uri imageUri = data.getData();
                String caminho = getPathFromUri(imageUri);
                if (caminho != null) {
                    caminhosSelecionados.add(caminho);
                }
            }

            // Salvar no banco
            String usuario = getIntent().getStringExtra("usuario");
            if (usuario != null) {
                Log.i("TAG", "onActivityResult: Usuario encontrado = " + usuario);
            } else {
                Log.i("TAG", "onActivityResult: Usuario nao encontrado");
            }

            BancoHelperLogin db = new BancoHelperLogin(this);
            int userId = db.getUserId(usuario);

            DBHelper dbHelper = new DBHelper(this);
            dbHelper.saveUserImages(String.valueOf(userId), caminhosSelecionados);

            Toast.makeText(this, "Imagens salvas com sucesso!", Toast.LENGTH_SHORT).show();
            Toast.makeText(this, "As imagens serão exibidas no próximo login.", Toast.LENGTH_LONG).show();
        }
    }

    // Método para obter o caminho do arquivo a partir do URI
    private String getPathFromUri(Uri uri) {
        String filePath = null;
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    String fileName = cursor.getString(index);
                    File file = new File(getFilesDir(), fileName);

                    try (InputStream inputStream = getContentResolver().openInputStream(uri);
                         FileOutputStream outputStream = new FileOutputStream(file)) {

                        byte[] buffer = new byte[1024];
                        int read;
                        while ((read = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, read);
                        }
                        filePath = file.getAbsolutePath();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return filePath;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(trocaImagemRunnable);
    }


    @Override
    public void onClick(View v) {
        int btn = v.getId();

        if (btn == R.id.fabMenu) {
            if (menuAberto) {
                esconderMenu();
            } else {
                mostrarMenu();
            }
        }

        if (btn == R.id.fabSelecImg) {
            abrirGaleria();
            esconderMenu();
        }

        if (btn == R.id.fabDefInfo) {
            carregarFragmentComAnimacao(new PersonalizacaoFragment());
            esconderMenu();
        }
    }
}