package com.sales.metelo_facil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.sales.metelo_facil.Interfaz.APIService;
import com.sales.metelo_facil.Interfaz.RetrofitClient;
import com.sales.metelo_facil.Modelos.Usuario;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private Button btnRegistrar, btnIngresar;
    private TextInputLayout tilUsuario, tilContraseña;
    private TextInputEditText txtUsuario, txtContraseña;

    private AlertDialog alertDialog;
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        btnRegistrar = findViewById(R.id.login_btnRegistrar);
        btnIngresar = findViewById(R.id.login_btnIngresar);
        tilUsuario = findViewById(R.id.login_tilUsuario);
        txtUsuario = findViewById(R.id.login_txtUsuario);
        tilContraseña = findViewById(R.id.login_tilContraseña);
        txtContraseña = findViewById(R.id.login_txtContraseña);

        txtUsuario.addTextChangedListener(new LoginActivity.validacionTextWatcher(txtUsuario));
        txtContraseña.addTextChangedListener(new LoginActivity.validacionTextWatcher(txtContraseña));

        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegistrarActivity.class);
                startActivity(intent);
            }
        });

        txtUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarUsuario()){
                    return;
                }
            }
        });

        txtContraseña.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarContraseña()){
                    return;
                }
            }
        });

        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validarUsuario() && validarContraseña()){
                    validarUsuarioRetrofit();
                }
            }
        });

        txtUsuario.requestFocus();
        this.getWindow().setSoftInputMode( WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }

    public class validacionTextWatcher implements TextWatcher {
        private View view;
        private validacionTextWatcher(View view) {
            this.view = view;
        }
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }
        public void afterTextChanged(Editable editable) {
            switch (view.getId()) {
                case R.id.login_txtUsuario:
                    validarUsuario();
                    break;
                case R.id.login_txtContraseña:
                    validarContraseña();
                    break;
            }
        }
    }

    private boolean validarUsuario() {
        if (txtUsuario.getText().toString().trim().isEmpty()) {
            tilUsuario.setError("Este campo no puede estar vacío.");
            requestFocus(tilUsuario);
            return false;
        }
        else if (txtUsuario.getText().length() < 8){
            tilUsuario.setError("El número de DNI debe tener 8 digitos");
            requestFocus(tilUsuario);
            return false;
        }
        else {
            tilUsuario.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarContraseña() {
        if (txtContraseña.getText().toString().trim().isEmpty()) {
            tilContraseña.setError("Ingrese su contraseña.");
            requestFocus(tilContraseña);
            return false;
        }
        else {
            tilContraseña.setErrorEnabled(false);
        }
        return true;
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void mostrarProgressBar(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progress = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progress);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void mostrarAlerta(String mensaje){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Error");
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void validarUsuarioRetrofit() {
        mostrarProgressBar();
        String usuario = txtUsuario.getText().toString();
        String contraseña = txtContraseña.getText().toString();
        String key = getString(R.string.key);
        String url = getString(R.string.URL);

        APIService service = RetrofitClient.getClient(url).create(APIService.class);
        Map<String, String> credenciales = new HashMap<>();
        credenciales.put("documento", usuario);
        credenciales.put("password", contraseña);
        credenciales.put("key", key);

        Call<Usuario> call = service.validarUsuario(credenciales);
        call.enqueue(new Callback<Usuario>() {
            @Override
            public void onResponse(Call<Usuario> call, Response<Usuario> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Usuario obj_usuario = response.body();
                    if (obj_usuario.getActivo()) {
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("usuario", obj_usuario);
                        startActivity(intent);
                        finish();
                    } else {
                        mostrarAlerta("El usuario está desactivado.");
                    }
                } else {
                    if (response.code() == 401) {
                         mostrarAlerta("Usuario o contraseña incorrecto.");
                    } else {
                         mostrarAlerta("Error en el servidor: " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<Usuario> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage());
            }
        });
    }
}
