package com.sales.metelo_facil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.sales.metelo_facil.Modelos.Usuario;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.net.SocketTimeoutException;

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
                    new validarUsuario().execute();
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

    class validarUsuario extends AsyncTask{
        String usuario, contraseña, key, errorWS;
        Usuario obj_usuario;

        @Override
        protected void onPreExecute() {
            mostrarProgressBar();
            usuario = txtUsuario.getText().toString();
            contraseña = txtContraseña.getText().toString();
            key = getString(R.string.key);
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/json_validarUsuario";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "json_validarUsuario";
            String URL = getString(R.string.URL);

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("documento", usuario);
                respuesta.addProperty("contraseña", contraseña);
                respuesta.addProperty("key", key);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 50000);
                transporte.call(SOAP_ACTION, sobre);

                String jsonResultado = sobre.getResponse().toString();
                if (!jsonResultado.equals("null")){
                    obj_usuario = new Usuario();
                    obj_usuario = gson.fromJson(jsonResultado, Usuario.class);

                    if (!obj_usuario.getActivo()){
                        errorWS = "El usuario está desactivado.";
                        cancel(true);
                    }
                }
                else {
                    errorWS = "Usuario o contraseña incorrecto.";
                    cancel(true);
                }
            }
            catch (SocketTimeoutException exc){
                errorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            }
            catch (IOException exc){
                errorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            }catch (Exception ex){
                errorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            alertDialog.dismiss();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("usuario", obj_usuario);
            startActivity(intent);
            finish();
        }

        @Override
        protected void onCancelled() {
            alertDialog.dismiss();
            mostrarAlerta(errorWS);
        }
    }
}
