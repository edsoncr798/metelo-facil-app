package com.sales.metelo_facil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Locale;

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
                    new registrarUsuario().execute();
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

    class registrarUsuario extends AsyncTask {
        String nombre, dni, almacen, contraseña, key, respuestaWS, errorWS;

        @Override
        protected void onPreExecute() {
            mostrarProgressBar();
            nombre = txtNombre.getText().toString().toUpperCase();
            dni = txtDocumento.getText().toString();
            almacen = txtAlmacen.getText().toString();
            contraseña = txtContraseña.getText().toString();
            key = getString(R.string.key);
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/nuevoUsuario";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "nuevoUsuario";
            String URL = getString(R.string.URL);

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("nombre", nombre);
                respuesta.addProperty("documento", dni);
                respuesta.addProperty("almacen", almacen);
                respuesta.addProperty("contraseña", contraseña);
                respuesta.addProperty("key", key);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 50000);
                transporte.call(SOAP_ACTION, sobre);

                SoapPrimitive response = (SoapPrimitive) sobre.getResponse();
                respuestaWS = response.getValue().toString();

                if (!respuestaWS.equals("Usuario creado exitosamente.")) {
                    errorWS = respuestaWS;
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
            AlertDialog.Builder builder = new AlertDialog.Builder(RegistrarActivity.this);
            builder.setTitle("Aviso");
            builder.setMessage(respuestaWS);
            builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    finish();
                }
            });
            alertDialog = builder.create();
            alertDialog.show();
        }

        @Override
        protected void onCancelled() {
            alertDialog.dismiss();
            mostrarAlerta(errorWS);
        }
    }
}
