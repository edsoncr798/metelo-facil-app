package com.sales.metelo_facil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.sales.metelo_facil.Interfaz.APIService;
import com.sales.metelo_facil.Interfaz.RetrofitClient;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrarActivity extends AppCompatActivity {
    private TextInputEditText txtNombre, txtDocumento, txtAlmacen, txtContraseña;
    private TextInputLayout tilNombre, tilDocumento, tilAlmacen, tilContraseña;
    private Button btnGuardar;

    private AlertDialog alertDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar);

        txtNombre = findViewById(R.id.registrar_txtNombre);
        txtDocumento = findViewById(R.id.registrar_txtDocumento);
        txtAlmacen = findViewById(R.id.registrar_txtAlmacen);
        txtContraseña = findViewById(R.id.registrar_txtContraseña);
        tilNombre = findViewById(R.id.registrar_tilNombre);
        tilDocumento = findViewById(R.id.registrar_tilDocumento);
        tilAlmacen = findViewById(R.id.registrar_tilAmacen);
        tilContraseña = findViewById(R.id.registrar_tilContraseña);
        btnGuardar = findViewById(R.id.registrar_btnGuardar);

        txtNombre.addTextChangedListener(new RegistrarActivity.validacionTextWatcher(txtNombre));
        txtDocumento.addTextChangedListener(new RegistrarActivity.validacionTextWatcher(txtDocumento));
        txtAlmacen.addTextChangedListener(new RegistrarActivity.validacionTextWatcher(txtAlmacen));
        txtContraseña.addTextChangedListener(new RegistrarActivity.validacionTextWatcher(txtContraseña));

        txtNombre.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarNombre()){
                    return;
                }
            }
        });

        txtDocumento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarDocumento()){
                    return;
                }
            }
        });

        txtAlmacen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarAlmacen()){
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

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validarNombre() && validarDocumento() && validarAlmacen() && validarContraseña()){
                    registrarUsuarioRetrofit();
                }
            }
        });

        txtNombre.requestFocus();
        this.getWindow().setSoftInputMode( WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }

    private void mostrarAlerta(String mensaje){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Error");
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void mostrarProgressBar(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progress = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progress);
        alertDialog = builder.create();
        alertDialog.show();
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
                case R.id.registrar_txtNombre:
                    validarNombre();
                    break;
                case R.id.registrar_txtDocumento:
                    validarDocumento();
                    break;
                case R.id.registrar_txtAlmacen:
                    validarAlmacen();
                    break;
                case R.id.registrar_txtContraseña:
                    validarContraseña();
                    break;
            }
        }
    }

    private boolean validarNombre() {
        if (txtNombre.getText().toString().trim().isEmpty()) {
            tilNombre.setError("Este campo no puede estar vacío.");
            requestFocus(tilNombre);
            return false;
        }
        else {
            tilNombre.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarDocumento() {
        if (txtDocumento.getText().toString().trim().isEmpty()) {
            tilDocumento.setError("Este campo no puede estar vacío.");
            requestFocus(tilDocumento);
            return false;
        }
        else if (txtDocumento.getText().length() < 8){
            tilDocumento.setError("El número de DNI debe tener 8 digitos");
            requestFocus(tilDocumento);
            return false;
        }
        else {
            tilDocumento.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarAlmacen(){
        if (txtAlmacen.getText().toString().trim().isEmpty()) {
            tilAlmacen.setError("Este campo no puede estar vacío.");
            requestFocus(tilAlmacen);
            return false;
        }
        else if (txtAlmacen.getText().length() < 2){
            tilAlmacen.setError("El almacén debe tener 2 digitos. Ej. 01, 02, 03, ... 10, 11");
            requestFocus(tilAlmacen);
            return false;
        }
        else {
            tilAlmacen.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarContraseña() {
        if (txtContraseña.getText().toString().trim().isEmpty()) {
            tilContraseña.setError("Este campo no puede estar vacío.");
            requestFocus(tilContraseña);
            return false;
        }
        else if (txtContraseña.getText().length() < 6){
            tilContraseña.setError("La contraseña debe tener al menos 6 dígitos");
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

    private void registrarUsuarioRetrofit() {
        mostrarProgressBar();
        String nombre = txtNombre.getText().toString().toUpperCase();
        String dni = txtDocumento.getText().toString();
        String almacen = txtAlmacen.getText().toString();
        String contraseña = txtContraseña.getText().toString();
        String key = getString(R.string.key);
        String url = getString(R.string.URL);

        APIService service = RetrofitClient.getClient(url).create(APIService.class);
        Map<String, String> usuario = new HashMap<>();
        usuario.put("nombre", nombre);
        usuario.put("documento", dni);
        usuario.put("almacen", almacen);
        usuario.put("password", contraseña);
        usuario.put("key", key);

        Call<Map<String, Object>> call = service.crearUsuario(usuario);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    String message = (String) body.get("message");
                    AlertDialog.Builder builder = new AlertDialog.Builder(RegistrarActivity.this);
                    builder.setTitle("Aviso");
                    builder.setMessage(message);
                    builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    });
                    builder.show();
                } else {
                     mostrarAlerta("Error en el servidor: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage());
            }
        });
    }
}
