package com.example.eva;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AutentificacionActivity extends AppCompatActivity {
    boolean MODO_DEBUG_SALTAR_AUTENTIFICACION=false;
    EditText etNif, etPassword;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_autentificacion);
        etNif= (EditText) findViewById(R.id.etNif);
        etPassword= (EditText) findViewById(R.id.etPassword);
        Button bEntrar = (Button) findViewById(R.id.bEntrar);
        bEntrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { EntrarClic(); }
        });
        if(MODO_DEBUG_SALTAR_AUTENTIFICACION) {
            String nif="12345678Z";
            ConexionBD.getInstance(this).dejarloVotarDeNuevo(nif);
            AbrirVotacion(nif);
        }
    }
    public void EntrarClic() {
        String nif = etNif.getText().toString().trim().toUpperCase();
        String password = etPassword.getText().toString();
        if (!Utiles.NifOk(nif))
            etNif.setError(getString(R.string.formatoIncorrecto));
        else
        if(!ConexionBD.getInstance(this).puedeVotar(nif, password))
            Toast.makeText(this, R.string.imposible_realizar_votacion,Toast.LENGTH_LONG).show();
        else {
            // Borramos los datos para que al volver no aparezcan
            etNif.setText("");
            etPassword.setText("");
            AbrirVotacion(nif);
        }
    }
    private void AbrirVotacion(String nif) {
        Intent intent = new Intent(this, VotacionActivity.class);
        intent.putExtra("NIF",nif);
        startActivity(intent);
    }
}
