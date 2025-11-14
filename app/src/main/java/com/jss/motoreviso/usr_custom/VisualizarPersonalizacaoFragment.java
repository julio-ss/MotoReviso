package com.jss.motoreviso.usr_custom;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.jss.motoreviso.R;
import com.jss.motoreviso.login.BancoHelperLogin;

public class VisualizarPersonalizacaoFragment extends Fragment {

    private DBHelper dbHelper;
    private BancoHelperLogin loginHelper;
    private String usuario;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_visualizar_personalizacao, container, false);

        dbHelper = new DBHelper(getContext());
        loginHelper = new BancoHelperLogin(getContext());

        usuario = getActivity().getIntent().getStringExtra("usuario");
        int userId = loginHelper.getUserId(usuario);

        UsuarioPersonalizacao dados = dbHelper.getUsuarioPersonalizacao(userId);

        if (dados != null) {
            exibirSeNaoVazio(view, R.id.tvMarca, "Marca: ", dados.getMarca());
            exibirSeNaoVazio(view, R.id.tvModelo, "Modelo: ", dados.getModelo());
            exibirSeNaoVazio(view, R.id.tvAnoModelo, "Ano/Modelo: ", dados.getAnoModelo());
            exibirSeNaoVazio(view, R.id.tvCategoria, "Categoria: ", dados.getCategoria());
            exibirSeNaoVazio(view, R.id.tvMotor, "Motor: ", dados.getMotor());
            exibirSeNaoVazio(view, R.id.tvCilindrada, "Cilindrada: ", dados.getCilindrada());
            exibirSeNaoVazio(view, R.id.tvPotenciaMaxima, "Potência Máxima: ", dados.getPotenciaMaxima());
            exibirSeNaoVazio(view, R.id.tvTorqueMaximo, "Torque Máximo: ", dados.getTorqueMaximo());
            exibirSeNaoVazio(view, R.id.tvTransmissao, "Transmissão: ", dados.getTransmissao());
            exibirSeNaoVazio(view, R.id.tvPartida, "Partida: ", dados.getPartida());
            exibirSeNaoVazio(view, R.id.tvCombustivel, "Combustível: ", dados.getCombustivel());
            exibirSeNaoVazio(view, R.id.tvCapacidadeTanque, "Capacidade do Tanque: ", dados.getCapacidadeTanque());
            exibirSeNaoVazio(view, R.id.tvPeso, "Peso: ", dados.getPeso());
            exibirSeNaoVazio(view, R.id.tvAlturaAssento, "Altura do Assento: ", dados.getAlturaAssento());
            exibirSeNaoVazio(view, R.id.tvSuspensaoDianteira, "Suspensão Dianteira: ", dados.getSuspensaoDianteira());
            exibirSeNaoVazio(view, R.id.tvSuspensaoTraseira, "Suspensão Traseira: ", dados.getSuspensaoTraseira());
            exibirSeNaoVazio(view, R.id.tvFreios, "Freios: ", dados.getFreios());
            exibirSeNaoVazio(view, R.id.tvPneus, "Pneus: ", dados.getPneus());
            exibirSeNaoVazio(view, R.id.tvPainel, "Painel: ", dados.getPainel());
            exibirSeNaoVazio(view, R.id.tvConsumoMedio, "Consumo Médio: ", dados.getConsumoMedio());
        } else {
            Toast.makeText(getContext(), "Nenhum dado encontrado para este usuário.", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void exibirSeNaoVazio(View view, int textViewId, String label, String valor) {
        TextView textView = view.findViewById(textViewId);
        if (valor != null && !valor.trim().isEmpty()) {
            textView.setText(label + valor);
            textView.setVisibility(View.VISIBLE);
        } else {
            textView.setVisibility(View.GONE);
        }
    }
}