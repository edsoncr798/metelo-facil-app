package com.sales.metelo_facil;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CalendarView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sales.metelo_facil.Adaptador.AdaDetalleOrdenCompra;
import com.sales.metelo_facil.Adaptador.AdaOrdenCompraPendiente;
import com.sales.metelo_facil.Adaptador.AdaOrdenCompraSinProcesar;
import com.sales.metelo_facil.Adaptador.AdaOrdenCompraTerminado;
import com.sales.metelo_facil.FormatoPDF.ControlAlmacenPDF;
import com.sales.metelo_facil.FormatoPDF.controlAlmacenExcel;
import com.sales.metelo_facil.Interfaz.APIService;
import com.sales.metelo_facil.Interfaz.RetrofitClient;
import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.Foto;
import com.sales.metelo_facil.Modelos.Usuario;
import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.Modelos.ordenCompraSinProcesar;
import com.sales.metelo_facil.Modelos.ordenCompraTerminado;

import java.io.File;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.vicmikhailau.maskededittext.MaskedEditText;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements APIService {
    private Integer idResponsable;
    private String nombreResponsable, almacenResponsable, codNuevo, fechaSeleccionada, exportar;
    private Usuario usuario;
    private MaskedEditText txtOrdenCompra;
    private TextInputLayout tilOrdenCompra, tilBusqueda, tilNumeroFactura, tilGuiaTransportista, tilNombreProveedor,
            nuevo_tilDescripcion, nuevo_tilCodigoEAN, nuevo_tilUnidad, nuevo_tilCantidad, tilRecepcionado, tilRevisado, tilAprobado;
    private TextInputEditText txtBusqueda, txtNumeroFactura, txtGuiaTransportista, txtNombreProveedor, txtObservacion,
            nuevo_txtDescripcion, nuevo_txtCodigoEAN, nuevo_txtUnidad, nuevo_txtCantidad, nuevo_txtObservacion, txtRevisado, txtAprobado,
            nuevo_txtFechaVencimiento, nuevo_txtLote;
    private CalendarView calendar;
    private AlertDialog alertDialog, alertDialog1, dialogo_buscar, dialogo_detalles, dialogo_detalles2, dialogo_ProductoNuevo, dialogoCalendario;
    private RecyclerView rvItemsOrdenCompra;
    private BottomNavigationView bnGuardar;
    private Integer indiceModificarConteo = -1;
    private AdaDetalleOrdenCompra adaDetalleOrdenCompra = null;
    //private SliderView sliderView;
    //private ImageButton btnAgregarFoto, btnEliminarFoto, btnSubirFoto;
    //private AdaSlider adapter;
    private AdaOrdenCompraPendiente pendiente;
    private AdaOrdenCompraTerminado terminado;
    private AdaOrdenCompraSinProcesar sinProcesar;
    private Boolean TinenePermiso = false;

    private SharedPreferences sharedPreferencesOrdenC, sharedPreferencesIngreso;//, sharedPreferencesFotos;
    private String ordenCJsonString, ingresoListJsonString;//, fotosListJsonString;
    private Gson gson = new Gson();
    private ArrayList<DetalleOrdenCompra> detalleOrdenCompra;
    private ArrayList<Foto> fotos;
    private ArrayList<ordenCompraPendiente> ordenCompraPendientes;
    private ArrayList<ordenCompraTerminado> ordenCompraTerminados;
    private ArrayList<ordenCompraSinProcesar> ordenComprasSinProcesar;
    private ordenCompraNuevo ordenCompra;

    private File imagen;
    private String CarpetaImagen = "MeteloRapidoFotos";
    private String RutaImagen, NombreImagen;
    private Bitmap imageBitmap;

    private Menu menuSuperior;
    private MenuItem menuBuscar, menuImprimir, menuGuardarParcial;

    private controlAlmacenExcel writingExcel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferencesIngreso = this.getSharedPreferences("ingresoInfo", MODE_PRIVATE);
        //sharedPreferencesFotos = this.getSharedPreferences("fotosInfo", MODE_PRIVATE);
        sharedPreferencesOrdenC = this.getSharedPreferences("ordenInfo", MODE_PRIVATE);

        txtBusqueda = findViewById(R.id.main_txtBusqueda);
        tilBusqueda = findViewById(R.id.main_tilBusqueda);
        rvItemsOrdenCompra = findViewById(R.id.main_ReciclerItems);
        bnGuardar = findViewById(R.id.main_btnGuardar);

        usuario = (Usuario) getIntent().getSerializableExtra("usuario");
        idResponsable = usuario.getID();
        nombreResponsable = usuario.getNombre();
        almacenResponsable = usuario.getAlmacen();

        advertenciaCargar();

        txtBusqueda.addTextChangedListener(new MainActivity.validacionTextWatcher(txtBusqueda));

        bnGuardar.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                switch (item.getItemId()) {
                    case R.id.menuGuardar:
                        mostrarDetalleIngreso2();
                        return true;
                    case R.id.menuNuevo:
                        mostrarProductoNuevo();
                        return false;
                }
                return false;
            }
        });

        tilBusqueda.setVisibility(View.GONE);
        bnGuardar.setVisibility(View.GONE);
    }

    private void advertenciaCargar() {
        ingresoListJsonString = sharedPreferencesIngreso.getString("ingreso_Info", "");
        if (!ingresoListJsonString.equals("")) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Aviso");
            builder.setMessage("Hay un ingreso guardado. ¿Desea continuar con ese ingreso?.");
            builder.setPositiveButton("Continuar", null);
            builder.setNegativeButton("NO", null);
            builder.setCancelable(false);
            alertDialog = builder.create();

            alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialog) {
                    Button button = ((AlertDialog) alertDialog).getButton(AlertDialog.BUTTON_POSITIVE);
                    button.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Type type = new TypeToken<List<DetalleOrdenCompra>>() {
                            }.getType();
                            detalleOrdenCompra = gson.fromJson(ingresoListJsonString, type);

                            ordenCJsonString = sharedPreferencesOrdenC.getString("orden_Info", "");
                            Type typeS = new TypeToken<ordenCompraNuevo>() {
                            }.getType();
                            ordenCompra = gson.fromJson(ordenCJsonString, typeS);

                            menuSuperior.findItem(R.id.menuNumeroControl).setTitle(ordenCompra.getSerie());

                            tilBusqueda.setVisibility(View.VISIBLE);
                            bnGuardar.setVisibility(View.VISIBLE);
                            menuSuperior.findItem(R.id.menuGuardarWeb).setEnabled(true);
                            menuSuperior.findItem(R.id.menuBorrar).setEnabled(true);
                            recargarRV();
                            adaDetalleOrdenCompra.habilitarGuardado();

                            alertDialog.dismiss();
                        }
                    });

                    Button buttonN = ((AlertDialog) alertDialog).getButton(AlertDialog.BUTTON_NEGATIVE);
                    buttonN.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                            builder.setIcon(getDrawable(R.drawable.ic_baseline_warning_24));
                            builder.setTitle("Avertencia");
                            builder.setMessage("El ingreso guardado se borrara de su dispositivo. ¿Seguro que desea continuar?.");
                            builder.setPositiveButton("BORRAR", null);
                            builder.setNegativeButton("Cancelar", null);
                            builder.setCancelable(false);
                            alertDialog1 = builder.create();

                            alertDialog1.setOnShowListener(new DialogInterface.OnShowListener() {
                                @Override
                                public void onShow(DialogInterface dialog) {
                                    Button button = ((AlertDialog) alertDialog1).getButton(AlertDialog.BUTTON_POSITIVE);
                                    button.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View view) {
                                            sharedPreferencesIngreso.edit().clear().commit();
                                            sharedPreferencesOrdenC.edit().clear().commit();
                                            ordenCompra = null;
                                            rvItemsOrdenCompra.setAdapter(null);
                                            tilBusqueda.setVisibility(View.GONE);
                                            bnGuardar.setVisibility(View.GONE);
                                            menuSuperior.findItem(R.id.menuNumeroControl).setTitle("");
                                            menuSuperior.findItem(R.id.menuGuardarWeb).setEnabled(false);
                                            menuSuperior.findItem(R.id.menuBorrar).setEnabled(false);
                                            bnGuardar.getMenu().findItem(R.id.menuGuardar).setEnabled(false);
                                            bnGuardar.setItemIconTintList(ContextCompat.getColorStateList(MainActivity.this, R.color.drawer_item));
                                            bnGuardar.setItemTextColor(ContextCompat.getColorStateList(MainActivity.this, R.color.drawer_item));

                                            alertDialog1.dismiss();
                                            alertDialog.dismiss();
                                            advertenciaCargar();
                                        }
                                    });

                                    Button buttonN = ((AlertDialog) alertDialog1).getButton(AlertDialog.BUTTON_NEGATIVE);
                                    buttonN.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View view) {
                                            alertDialog1.dismiss();
                                        }
                                    });
                                }
                            });

                            alertDialog1.show();
                        }
                    });
                }
            });

            alertDialog.show();
        } else {
            buscarSinProcesarRetrofit();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_superior, menu);
        menu.findItem(R.id.menuGuardarWeb).setEnabled(false);
        menu.findItem(R.id.menuBorrar).setEnabled(false);
        menuSuperior = menu;
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menuImprimir:
                exportar = "pdf";
                mostrarDialogoBuscar(exportar);
                break;

            case R.id.menuExcel:
                exportar = "excel";
                mostrarDialogoBuscar(exportar);
                break;

            case R.id.menuBuscar:
                advertenciaCargar();
                break;

            case R.id.menuGuardarWeb:
                // Actualizar item control almacen
                if (ordenCompra != null) {
                    actualizarItemControlAlmacenRetrofit(ordenCompra.getIdOrdenCompra(), gson.toJson(adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro));
                } else {
                    actualizarItemControlAlmacenRetrofit(pendiente.ordenCompra.getIdOrdenCompra(), gson.toJson(adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro));
                }

                break;

            case R.id.menuBorrar:
                adaDetalleOrdenCompra.borrameElAno();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public Call<ResponseBody> uploadMultiFile(MultipartBody.Part[] files, RequestBody id_ProductoNuevo) {
        return null;
    }

    // Métodos Retrofit Interface (No utilizados directamente aqui, pero necesarios por 'implements APIService')
    // Es posible que 'implements APIService' sea innecesario si usamos RetrofitClient, pero lo mantengo por compatibilidad si algo lo usa.
    // De hecho, deberia implementar los metodos de la interfaz APIService, pero lanzaran UnsupportedOperationException o return null.
    // Dado que estamos usando RetrofitClient.create(APIService.class), esta clase no necesita implementar APIService.
    // Voy a eliminar 'implements APIService' y sus métodos override si no son necesarios, pero para no romper mucho código
    // dejaré la implementación vacía de los métodos nuevos.
    
    @Override public Call<Map<String, Object>> crearUsuario(Map<String, String> usuario) { return null; }
    @Override public Call<Usuario> validarUsuario(Map<String, String> credenciales) { return null; }
    @Override public Call<List<DetalleOrdenCompra>> obtenerDetalleOrden(String numeroOrden, String numeroAlmacen) { return null; }
    @Override public Call<List<DetalleOrdenCompra>> obtenerDetalleGuardado(int idControlAlmacen) { return null; }
    @Override public Call<ordenCompraNuevo> guardarControl(Map<String, Object> body) { return null; }
    @Override public Call<Map<String, String>> actualizarItem(Map<String, Object> body) { return null; }
    @Override public Call<Map<String, String>> finalizarControl(Map<String, Object> body) { return null; }
    @Override public Call<List<ordenCompraTerminado>> listarTerminados(String almacen, String fecha) { return null; }
    @Override public Call<List<ordenCompraPendiente>> listarPendientes(String almacen) { return null; }
    @Override public Call<List<ordenCompraSinProcesar>> listarSinProcesar(String almacen) { return null; }

    private void mostrarDialogoBuscar(String exportar){
        fechaSeleccionada = "";
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.fecha_calendario, null);
        calendar = view.findViewById(R.id.BuscarCalFecha);
        builder.setView(view).setPositiveButton("Buscar", null)
                .setNegativeButton("Cancelar", null)
                .setCancelable(true);
        dialogo_buscar = builder.create();
        dialogo_buscar.setTitle("Busqueda de ingreso de almacén");

        calendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView calendarView, int año, int mes, int dia) {
                int _mes = mes + 1;
                fechaSeleccionada = String.format("%02d", dia) + "-" + String.format("%02d", _mes) + "-" + año;
            }
        });

        dialogo_buscar.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_buscar).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ObtenerPermisos();
                        if (fechaSeleccionada.equals("")) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                            String fecha = sdf.format(new Date(calendar.getDate()));
                            buscarTerminadosRetrofit(almacenResponsable, fecha);
                        } else {
                            buscarTerminadosRetrofit(almacenResponsable, fechaSeleccionada);
                        }
                        dialogo_buscar.dismiss();
                    }
                });
            }
        });

        dialogo_buscar.show();
    }

    private class validacionTextWatcher implements TextWatcher {
        private View view;

        public validacionTextWatcher(View view) {
            this.view = view;
        }

        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        public void afterTextChanged(Editable editable) {
            switch (view.getId()) {
                case R.id.oc_txtOrdenCompra:
                    validarOrdenCompra();
                    break;
                case R.id.main_txtBusqueda:
                    filtrarBusqueda();
                    break;
                case R.id.di_txtNumeroFactura:
                    validarNumeroFactura();
                    break;
                case R.id.di_txtGuiaTranspor:
                    validarGuiaTranspor();
                    break;
                case R.id.di_txtNombreProveedor:
                    validarNombreProveedor();
                    break;
                case R.id.nuevo_txtDescripcion:
                    validar_nuevoDescripcion();
                    break;
                case R.id.nuevo_txtCodigoEan:
                    validar_nuevoCodigoFabrica();
                    break;
                case R.id.nuevo_txtUnidad:
                    validar_nuevoUnidad();
                    break;
                case R.id.nuevo_txtCantidad:
                    validar_nuevoCantidad();
                    break;
                case R.id.di_txtRevisado:
                    validar_revisado();
                    break;
                case R.id.di_txtAprobado:
                    validar_aprobado();
                    break;

            }
        }
    }

    private boolean validarOrdenCompra() {
        if (txtOrdenCompra.getText().toString().trim().isEmpty()) {
            tilOrdenCompra.setError("Este campo no puede estar vacío.");
            requestFocus(tilOrdenCompra);
            return false;
        } else if (txtOrdenCompra.getText().length() < 13) {
            tilOrdenCompra.setError("Número de orden de compra incorrecto.");
            requestFocus(tilOrdenCompra);
            return false;
        } else {
            tilOrdenCompra.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarNombreProveedor() {
        if (txtNombreProveedor.getText().toString().trim().isEmpty()) {
            tilNombreProveedor.setError("Este campo no puede estar vacío.");
            requestFocus(tilNombreProveedor);
            return false;
        } else {
            tilNombreProveedor.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarGuiaTranspor() {
        if (txtGuiaTransportista.getText().toString().trim().isEmpty()) {
            tilGuiaTransportista.setError("Este campo no puede estar vacío.");
            requestFocus(tilGuiaTransportista);
            return false;
        } else {
            tilGuiaTransportista.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validarNumeroFactura() {
        if (txtNumeroFactura.getText().toString().trim().isEmpty()) {
            tilNumeroFactura.setError("Este campo no puede estar vacío.");
            requestFocus(tilNumeroFactura);
            return false;
        } else {
            tilNumeroFactura.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_nuevoDescripcion() {
        if (nuevo_txtDescripcion.getText().toString().trim().isEmpty()) {
            nuevo_tilDescripcion.setError("Este campo no puede estar vacío.");
            requestFocus(nuevo_tilDescripcion);
            return false;
        } else {
            nuevo_tilDescripcion.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_nuevoCodigoFabrica() {
        if (nuevo_txtCodigoEAN.getText().toString().trim().isEmpty()) {
            nuevo_tilCodigoEAN.setError("Este campo no puede estar vacío.");
            requestFocus(nuevo_tilCodigoEAN);
            return false;
        } else {
            nuevo_tilCodigoEAN.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_nuevoUnidad() {
        if (nuevo_txtUnidad.getText().toString().trim().isEmpty()) {
            nuevo_tilUnidad.setError("Este campo no puede estar vacío.");
            requestFocus(nuevo_tilUnidad);
            return false;
        } else {
            nuevo_tilUnidad.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_nuevoCantidad() {
        if (nuevo_txtCantidad.getText().toString().trim().isEmpty()) {
            nuevo_tilCantidad.setError("Este campo no puede estar vacío.");
            requestFocus(nuevo_tilCantidad);
            return false;
        } else {
            nuevo_tilCantidad.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_revisado() {
        if (txtRevisado.getText().toString().trim().isEmpty()) {
            tilRevisado.setError("Este campo no puede estar vacío.");
            requestFocus(tilRevisado);
            return false;
        } else {
            tilRevisado.setErrorEnabled(false);
        }
        return true;
    }

    private boolean validar_aprobado() {
        if (txtAprobado.getText().toString().trim().isEmpty()) {
            tilAprobado.setError("Este campo no puede estar vacío.");
            requestFocus(tilAprobado);
            return false;
        } else {
            tilAprobado.setErrorEnabled(false);
        }
        return true;
    }

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void mostrarProductoNuevo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.producto_nuevo, null);
        
        nuevo_tilDescripcion = view.findViewById(R.id.nuevo_tilDescripcion);
        nuevo_tilCodigoEAN = view.findViewById(R.id.nuevo_tilCodigoEan);
        nuevo_tilUnidad = view.findViewById(R.id.nuevo_tilUnidad);
        nuevo_tilCantidad = view.findViewById(R.id.nuevo_tilCantidad);
        nuevo_txtDescripcion = view.findViewById(R.id.nuevo_txtDescripcion);
        nuevo_txtCodigoEAN = view.findViewById(R.id.nuevo_txtCodigoEan);
        nuevo_txtUnidad = view.findViewById(R.id.nuevo_txtUnidad);
        nuevo_txtCantidad = view.findViewById(R.id.nuevo_txtCantidad);
        nuevo_txtObservacion = view.findViewById(R.id.nuevo_txtObservacion);
        nuevo_txtFechaVencimiento = view.findViewById(R.id.nuevo_txtFechaVencimiento);
        nuevo_txtLote = view.findViewById(R.id.nuevo_txtLote);
        codNuevo = "Nuevo" + codigoNuevo();

        nuevo_txtDescripcion.addTextChangedListener(new MainActivity.validacionTextWatcher(nuevo_txtDescripcion));
        nuevo_txtCodigoEAN.addTextChangedListener(new MainActivity.validacionTextWatcher(nuevo_txtCodigoEAN));
        nuevo_txtUnidad.addTextChangedListener(new MainActivity.validacionTextWatcher(nuevo_txtUnidad));
        nuevo_txtCantidad.addTextChangedListener(new MainActivity.validacionTextWatcher(nuevo_txtCantidad));

        builder.setView(view).setPositiveButton("GUARDAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_ProductoNuevo = builder.create();
        dialogo_ProductoNuevo.setTitle("Producto Nuevo");

        dialogo_ProductoNuevo.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_ProductoNuevo).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (validar_nuevoDescripcion() && validar_nuevoCodigoFabrica() && validar_nuevoUnidad() && validar_nuevoCantidad()) {
                            
                            DetalleOrdenCompra nuevo = new DetalleOrdenCompra();
                            nuevo.setNuevo(true);
                            nuevo.setCodigoEAN(nuevo_txtCodigoEAN.getText().toString());
                            nuevo.setDescripcion(nuevo_txtDescripcion.getText().toString().toUpperCase());
                            nuevo.setRevisado(false);
                            nuevo.setCodigo(codNuevo);
                            nuevo.setFactor(1);
                            nuevo.setUnidad(nuevo_txtUnidad.getText().toString().toUpperCase());
                            nuevo.setUnidadRef(nuevo_txtUnidad.getText().toString().toUpperCase());
                            nuevo.setCantidadBase(Integer.parseInt(nuevo_txtCantidad.getText().toString()));
                            nuevo.setCantidadBaseOriginal(Integer.parseInt(nuevo_txtCantidad.getText().toString()));
                            nuevo.setCantidadProveedor(Integer.parseInt(nuevo_txtCantidad.getText().toString()));
                            nuevo.setObservacion(nuevo_txtObservacion.getText().toString().toUpperCase());
                            nuevo.setFechaVencimiento(nuevo_txtFechaVencimiento.getText().toString());
                            nuevo.setLote(nuevo_txtLote.getText().toString().toUpperCase());
                            adaDetalleOrdenCompra.detalleOrdenCompras.add(nuevo);
                            adaDetalleOrdenCompra.notifyItemInserted(adaDetalleOrdenCompra.getItemCount());

                            bnGuardar.getMenu().findItem(R.id.menuGuardar).setEnabled(false);
                            bnGuardar.setItemIconTintList(ContextCompat.getColorStateList(MainActivity.this, R.color.drawer_item));
                            bnGuardar.setItemTextColor(ContextCompat.getColorStateList(MainActivity.this, R.color.drawer_item));

                            SharedPreferences.Editor editorI = sharedPreferencesIngreso.edit();
                            editorI.putString("ingreso_Info", gson.toJson(adaDetalleOrdenCompra.detalleOrdenCompras));
                            editorI.commit();

                            dialogo_ProductoNuevo.dismiss();

                            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                        }
                    }
                });
            }
        });

        dialogo_ProductoNuevo.show();
    }

    private void ObtenerPermisos() {
        if ((ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) &&
                        (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)) {
            DialogoAlerta();
        } else {
            TinenePermiso = true;
        }
    }

    private void DialogoAlerta() {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(MainActivity.this);
        dialogo.setTitle("Permisos desactivados");
        dialogo.setMessage("Debe aceptar los permisos para continuar.");
        dialogo.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                requestPermissions(new String[]{
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE},
                        666);
            }
        });
        dialogo.show();
    }

    private void mostrarBuscar_oc() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.buscar_orden_compra, null);
        txtOrdenCompra = view.findViewById(R.id.oc_txtOrdenCompra);
        tilOrdenCompra = view.findViewById(R.id.oc_tilOrdenCompra);
        builder.setView(view).setPositiveButton("Buscar", null)
                .setNegativeButton("Cancelar", null)
                .setCancelable(true);
        dialogo_buscar = builder.create();
        dialogo_buscar.setTitle("Busqueda de orden de compra");
        txtOrdenCompra.addTextChangedListener(new MainActivity.validacionTextWatcher(txtOrdenCompra));
        dialogo_buscar.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_buscar).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (validarOrdenCompra()) {
                            buscarOrdenCompraRetrofit(txtOrdenCompra.getText().toString());
                            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                        }
                    }
                });
            }
        });
        txtOrdenCompra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!validarOrdenCompra()) {
                    return;
                }
            }
        });
        dialogo_buscar.show();
        txtOrdenCompra.requestFocus();
    }

    private void mostrarDetalleIngreso() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.detalle_ingreso, null, false);
        tilNumeroFactura = view.findViewById(R.id.di_tilNumeroFactura);
        tilGuiaTransportista = view.findViewById(R.id.di_tilGuiaTransportista);
        tilNombreProveedor = view.findViewById(R.id.di_tilNombreProveedor);
        txtNumeroFactura = view.findViewById(R.id.di_txtNumeroFactura);
        txtGuiaTransportista = view.findViewById(R.id.di_txtGuiaTranspor);
        txtNombreProveedor = view.findViewById(R.id.di_txtNombreProveedor);

        builder.setView(view).setPositiveButton("Continuar", null)
                .setCancelable(false);
        dialogo_detalles = builder.create();
        dialogo_detalles.setTitle("Detalles del ingreso 1/2");
        txtNumeroFactura.addTextChangedListener(new validacionTextWatcher(txtNumeroFactura));
        txtGuiaTransportista.addTextChangedListener(new validacionTextWatcher(txtGuiaTransportista));
        txtNombreProveedor.addTextChangedListener(new validacionTextWatcher(txtNombreProveedor));

        dialogo_detalles.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (validarNumeroFactura() && validarGuiaTranspor() && validarNombreProveedor()) {
                            String numOC = (sinProcesar == null) ? txtOrdenCompra.getText().toString() : sinProcesar.getNumOrdenCompra();
                            guardarControlAlmacenRetrofit(
                                    numOC,
                                    txtNombreProveedor.getText().toString().toUpperCase(),
                                    txtNumeroFactura.getText().toString().toUpperCase(),
                                    txtGuiaTransportista.getText().toString().toUpperCase(),
                                    ingresoListJsonString
                            );

                            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                        }
                    }
                });
            }
        });

        dialogo_detalles.show();
    }

    private void mostrarDetalleIngreso2() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View view1 = getLayoutInflater().inflate(R.layout.detalle_ingreso2, null, false);
        tilRevisado = view1.findViewById(R.id.di_tilRevisado);
        tilAprobado = view1.findViewById(R.id.di_tilRevisado);
        txtRevisado = view1.findViewById(R.id.di_txtRevisado);
        txtAprobado = view1.findViewById(R.id.di_txtAprobado);
        txtObservacion = view1.findViewById(R.id.di_txtObservacion);

        builder.setView(view1).setPositiveButton("GUARDAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_detalles2 = builder.create();
        dialogo_detalles2.setTitle("Detalles del ingreso 2/2");

        txtRevisado.addTextChangedListener(new validacionTextWatcher(txtRevisado));
        txtAprobado.addTextChangedListener(new validacionTextWatcher(txtAprobado));

        dialogo_detalles2.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (validar_revisado() && validar_aprobado()) {
                            int idControl = (ordenCompra == null) ? ordenCompraPendientes.get(pendiente.indiceSeleccionado).getID() : ordenCompra.getIdOrdenCompra();
                            finalizarControlAlmacenRetrofit(
                                    idControl,
                                    txtObservacion.getText().toString().toUpperCase(),
                                    txtRevisado.getText().toString().toUpperCase(),
                                    txtAprobado.getText().toString().toUpperCase(),
                                    gson.toJson(adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro)
                            );

                            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                        }
                    }
                });
            }
        });

        dialogo_detalles2.show();
    }

    // RETROFIT METHODS

    private void finalizarControlAlmacenRetrofit(int idControlAlmacen, String observacion, String revisado, String aprobado, String jsonDetalleControlAlma) {
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);
        
        Map<String, Object> body = new HashMap<>();
        body.put("idControlAlmacen", idControlAlmacen);
        body.put("observacion", observacion);
        body.put("revisado", revisado);
        body.put("aprobado", aprobado);
        // Parsing JSON string to List object if possible, but API accepts list directly.
        // If jsonDetalleControlAlma is a JSON string, we should probably parse it back to object
        // or just pass it if the API accepts string. Docs say "Puede ser array o string JSON".
        // Let's pass the List object if we have it, but here we received the string.
        // We will try to parse it to list to send as array.
        Type type = new TypeToken<List<DetalleOrdenCompra>>() {}.getType();
        List<DetalleOrdenCompra> list = gson.fromJson(jsonDetalleControlAlma, type);
        body.put("jsonDetalleControlAlma", list);

        Call<Map<String, String>> call = service.finalizarControl(body);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful()) {
                    dialogo_detalles2.dismiss();
                    sharedPreferencesIngreso.edit().clear().commit();
                    sharedPreferencesOrdenC.edit().clear().commit();
                    
                    String msg = response.body() != null ? response.body().get("message") : "Proceso finalizado correctamente.";
                    mostrarAlerta(msg, "Aviso");

                    tilBusqueda.setVisibility(View.GONE);
                    bnGuardar.setVisibility(View.GONE);
                    menuSuperior.findItem(R.id.menuNumeroControl).setTitle("");
                    menuSuperior.findItem(R.id.menuGuardarWeb).setEnabled(false);
                    menuSuperior.findItem(R.id.menuBorrar).setEnabled(false);

                    rvItemsOrdenCompra.setAdapter(null);
                } else {
                    mostrarAlerta("Error: " + response.code(), "Aviso");
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void guardarControlAlmacenRetrofit(String numeroOrdenCompra, String nombreProvedor, String facturaProveedor, String guiaTransportista, String jsonDetalleControlAlma) {
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Map<String, Object> body = new HashMap<>();
        body.put("idUsuario", idResponsable);
        body.put("numeroOrdenCompra", numeroOrdenCompra);
        body.put("nombreProveedor", nombreProvedor);
        body.put("facturaProveedor", facturaProveedor);
        body.put("guiaTransportista", guiaTransportista);
        body.put("Almacen", almacenResponsable);
        
        Type type = new TypeToken<List<DetalleOrdenCompra>>() {}.getType();
        List<DetalleOrdenCompra> list = gson.fromJson(jsonDetalleControlAlma, type);
        body.put("jsonDetalleControlAlma", list);

        Call<ordenCompraNuevo> call = service.guardarControl(body);
        call.enqueue(new Callback<ordenCompraNuevo>() {
            @Override
            public void onResponse(Call<ordenCompraNuevo> call, Response<ordenCompraNuevo> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    dialogo_detalles.dismiss();
                    ordenCompra = response.body();
                    
                    sharedPreferencesOrdenC.edit().putString("orden_Info", gson.toJson(ordenCompra)).commit();
                    mostrarAlerta("Guardado exitoso.", "Aviso");

                    tilBusqueda.setVisibility(View.VISIBLE);
                    bnGuardar.setVisibility(View.VISIBLE);
                    menuSuperior.findItem(R.id.menuNumeroControl).setTitle(ordenCompra.getSerie());
                    menuSuperior.findItem(R.id.menuGuardarWeb).setEnabled(true);
                    menuSuperior.findItem(R.id.menuBorrar).setEnabled(true);

                    recargarRV();
                } else {
                    mostrarAlerta("Error: " + response.code(), "Aviso");
                }
            }

            @Override
            public void onFailure(Call<ordenCompraNuevo> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void buscarTerminadosRetrofit(String almacen, String fecha) {
        ordenCompraTerminados = new ArrayList<>();
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Call<List<ordenCompraTerminado>> call = service.listarTerminados(almacen, fecha);
        call.enqueue(new Callback<List<ordenCompraTerminado>>() {
            @Override
            public void onResponse(Call<List<ordenCompraTerminado>> call, Response<List<ordenCompraTerminado>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    ordenCompraTerminados = (ArrayList<ordenCompraTerminado>) response.body();
                    if (ordenCompraTerminados.size() > 0) {
                        mostrarTerminados();
                    } else {
                        mostrarAlerta("No se encontraron ingresos terminados.", "Aviso");
                    }
                } else {
                    mostrarAlerta("Error: " + response.code(), "Aviso");
                }
            }

            @Override
            public void onFailure(Call<List<ordenCompraTerminado>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void buscarPendientesRetrofit() {
        ordenCompraPendientes = new ArrayList<>();
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Call<List<ordenCompraPendiente>> call = service.listarPendientes(almacenResponsable);
        call.enqueue(new Callback<List<ordenCompraPendiente>>() {
            @Override
            public void onResponse(Call<List<ordenCompraPendiente>> call, Response<List<ordenCompraPendiente>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    ordenCompraPendientes = (ArrayList<ordenCompraPendiente>) response.body();
                    if (ordenCompraPendientes.size() > 0) {
                        mostrarPendientes();
                    } else {
                        mostrarBuscar_oc();
                    }
                } else {
                    mostrarBuscar_oc();
                }
            }

            @Override
            public void onFailure(Call<List<ordenCompraPendiente>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void buscarSinProcesarRetrofit() {
        ordenComprasSinProcesar = new ArrayList<>();
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Call<List<ordenCompraSinProcesar>> call = service.listarSinProcesar(almacenResponsable);
        call.enqueue(new Callback<List<ordenCompraSinProcesar>>() {
            @Override
            public void onResponse(Call<List<ordenCompraSinProcesar>> call, Response<List<ordenCompraSinProcesar>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    ordenComprasSinProcesar = (ArrayList<ordenCompraSinProcesar>) response.body();
                    if (ordenComprasSinProcesar.size() > 0) {
                        mostrarSinProcesar();
                    } else {
                        buscarPendientesRetrofit();
                    }
                } else {
                    buscarPendientesRetrofit();
                }
            }

            @Override
            public void onFailure(Call<List<ordenCompraSinProcesar>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void mostrarPendientes() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View view = getLayoutInflater().inflate(R.layout.orden_compra_pendientes, null, false);
        RecyclerView rvPendientes = view.findViewById(R.id.pendientes_ReciclerItems);
        rvPendientes.setLayoutManager(new LinearLayoutManager(this));
        pendiente = new AdaOrdenCompraPendiente(this, ordenCompraPendientes);
        rvPendientes.setAdapter(pendiente);
        pendiente.notifyDataSetChanged();

        builder.setView(view).setPositiveButton("ACEPTAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_detalles2 = builder.create();
        dialogo_detalles2.setTitle("Ingresos pendientes");

        dialogo_detalles2.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (pendiente.indiceSeleccionado >= 0) {
                            obtenerDetalleGuardadoRetrofit(ordenCompraPendientes.get(pendiente.indiceSeleccionado).getID());
                        }
                    }
                });

                Button button1 = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_NEGATIVE);
                button1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogo_detalles2.dismiss();
                        pendiente = null;
                        mostrarBuscar_oc();
                    }
                });
            }
        });

        dialogo_detalles2.show();
    }

    private void mostrarTerminados() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View view = getLayoutInflater().inflate(R.layout.orden_compra_pendientes, null, false);
        RecyclerView rvTerminados = view.findViewById(R.id.pendientes_ReciclerItems);
        rvTerminados.setLayoutManager(new LinearLayoutManager(this));
        terminado = new AdaOrdenCompraTerminado(this, ordenCompraTerminados);
        rvTerminados.setAdapter(terminado);
        terminado.notifyDataSetChanged();

        builder.setView(view).setPositiveButton("ACEPTAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_detalles2 = builder.create();
        dialogo_detalles2.setTitle("Ingresos terminados");

        dialogo_detalles2.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (terminado.indiceSeleccionado >= 0) {
                            obtenerDetalleGuardadoRetrofit(terminado.getIdSeleccionado());
                        }
                    }
                });

                Button button1 = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_NEGATIVE);
                button1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogo_detalles2.dismiss();
                    }
                });
            }
        });

        dialogo_detalles2.show();
    }

    private void mostrarSinProcesar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View view = getLayoutInflater().inflate(R.layout.orden_compra_pendientes, null, false);
        RecyclerView rvSinProcesar = view.findViewById(R.id.pendientes_ReciclerItems);
        rvSinProcesar.setLayoutManager(new LinearLayoutManager(this));
        sinProcesar = new AdaOrdenCompraSinProcesar(this, ordenComprasSinProcesar, almacenResponsable);
        rvSinProcesar.setAdapter(sinProcesar);
        sinProcesar.notifyDataSetChanged();

        builder.setView(view).setPositiveButton("SELECCIONAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_detalles2 = builder.create();
        dialogo_detalles2.setTitle("Orden de compra sin procesar");

        dialogo_detalles2.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (sinProcesar.indiceSeleccionado >= 0) {
                            buscarOrdenCompraRetrofit(sinProcesar.getNumOrdenCompra());
                        }
                    }
                });

                Button button1 = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_NEGATIVE);
                button1.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogo_detalles2.dismiss();
                        sinProcesar = null;
                        buscarPendientesRetrofit();
                    }
                });
            }
        });

        dialogo_detalles2.show();
    }

    private void actualizarItemControlAlmacenRetrofit(int idControlAlmacen, String jsonDetalleControlAlma) {
        mostrarProgressBar();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Map<String, Object> body = new HashMap<>();
        body.put("idControlAlmacen", idControlAlmacen);
        Type type = new TypeToken<List<DetalleOrdenCompra>>() {}.getType();
        List<DetalleOrdenCompra> list = gson.fromJson(jsonDetalleControlAlma, type);
        body.put("jsonDetalleControlAlma", list);

        Call<Map<String, String>> call = service.actualizarItem(body);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful()) {
                    String msg = response.body() != null ? response.body().get("message") : "Guardado correctamente.";
                    mostrarAlerta(msg, "Aviso");
                } else {
                    mostrarAlerta("Error: " + response.code(), "Aviso");
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Aviso");
            }
        });
    }

    private void obtenerDetalleGuardadoRetrofit(int idControlAlmacen) {
        mostrarProgressBar();
        detalleOrdenCompra = new ArrayList<>();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Call<List<DetalleOrdenCompra>> call = service.obtenerDetalleGuardado(idControlAlmacen);
        call.enqueue(new Callback<List<DetalleOrdenCompra>>() {
            @Override
            public void onResponse(Call<List<DetalleOrdenCompra>> call, Response<List<DetalleOrdenCompra>> response) {
                alertDialog.dismiss();
                if (dialogo_detalles2 != null) dialogo_detalles2.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    detalleOrdenCompra = (ArrayList<DetalleOrdenCompra>) response.body();
                    String jsonResultado = gson.toJson(detalleOrdenCompra);

                    if (terminado == null) {
                        sharedPreferencesIngreso.edit().putString("ingreso_Info", jsonResultado).commit();
                        sharedPreferencesOrdenC.edit().putString("orden_Info", gson.toJson(pendiente.ordenCompra)).commit();
                        
                        recargarRV();
                        adaDetalleOrdenCompra.habilitarGuardado();

                        tilBusqueda.setVisibility(View.VISIBLE);
                        bnGuardar.setVisibility(View.VISIBLE);
                        menuSuperior.findItem(R.id.menuNumeroControl).setTitle(pendiente.ordenCompra.getSerie());
                        menuSuperior.findItem(R.id.menuGuardarWeb).setEnabled(true);
                        menuSuperior.findItem(R.id.menuBorrar).setEnabled(true);
                    } else if (exportar.equals("pdf")){
                        generarPDF();
                    }else if (exportar.equals("excel")){
                        generarExcel();
                    }
                } else {
                    mostrarAlerta("Error al cargar detalles.", "Error");
                }
            }

            @Override
            public void onFailure(Call<List<DetalleOrdenCompra>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Error");
            }
        });
    }

    private void generarExcel(){
        if (TinenePermiso) {
            mostrarProgressBar();
            writingExcel = new controlAlmacenExcel(this, terminado.getOrdenCompraTerminado().getNumeroDocumento());
            writingExcel.nuevoExcel();

            Integer a = 1;
            Map<String, Object[]> data = new TreeMap<String, Object[]>();
            data.put("1", new Object[]{"Codigo", "Producto", "Unidad", "PQT", "UND", "F. Venc", "Lote"});
            for (DetalleOrdenCompra item: detalleOrdenCompra) {
                a++;
                Integer cantidadPqt = (int)item.getCantidadBase() / item.getFactor();
                Integer cantidadUnd = (int)item.getCantidadBase() % item.getFactor();
                data.put(a.toString(), new Object[]{item.getCodigo(), item.getDescripcion(), item.getUnidadRef()+"/"+item.getUnidad(),
                        cantidadPqt, cantidadUnd, item.getFechaVencimiento(), item.getLote()});
            }

            writingExcel.writeFullExcel("Ingresos", data);

            a = 1;
            Map<String, Object[]> dataRechazados = new TreeMap<String, Object[]>();
            dataRechazados.put("1", new Object[]{"Código", "Producto", "Unidad", "PQT", "UND", "Motivo"});
            ArrayList<String[]> detalleOrdenComprasString = new ArrayList<String[]>();
            for (DetalleOrdenCompra tmp:detalleOrdenCompra) {
                Integer cantidadRechazada = tmp.getCantidadProveedor() - tmp.getCantidadBase();
                if (cantidadRechazada > 0){
                    Integer cantidadPqt = cantidadRechazada / tmp.getFactor();
                    Integer cantidadUnd = cantidadRechazada % tmp.getFactor();
                    detalleOrdenComprasString.add(new String[]{
                            tmp.getCodigo(),
                            tmp.getDescripcion(),
                            tmp.getUnidadRef() + "/" + tmp.getUnidad(),
                            cantidadPqt.toString(),
                            cantidadUnd.toString(),
                            ""
                    });
                }
            }
            for (String[] item: detalleOrdenComprasString) {
                a++;
                dataRechazados.put(a.toString(), new Object[]{item[0], item[1], item[2], item[3], item[4], item[5]});
            }
            writingExcel.writeFullExcel("Rechazos", dataRechazados);
            writingExcel.saveAndCloseTheFile();

            terminado = null;
            alertDialog.dismiss();

            mostrarAlerta("¿Desea enviar el archivo por Whatsapp?", "Whatsapp");
        } else {
            ObtenerPermisos();
        }
    }

    private void generarPDF() {
        if (TinenePermiso) {
            ControlAlmacenPDF controlAlmacenPDF = new ControlAlmacenPDF(this, terminado.getOrdenCompraTerminado().getNumeroDocumento());
            controlAlmacenPDF.openDocument();
            controlAlmacenPDF.addMetaData("ControlAlmacen", "Ingreso", "Fausto Arias");
            controlAlmacenPDF.addLogo();
            controlAlmacenPDF.addTitles(terminado.getOrdenCompraTerminado());
            String[] header = {"Código", "Producto", "Unidad", "PQT", "UND", "F. Venc", "Lote"};
            controlAlmacenPDF.createTable(header, detalleOrdenCompra);
            controlAlmacenPDF.addFooter();
            String[] headerR = {"Código", "Producto", "Unidad", "PQT", "UND", "Motivo"};
            controlAlmacenPDF.addRechazados(headerR, detalleOrdenCompra);
            controlAlmacenPDF.closeDocument();
            controlAlmacenPDF.appViewPDF();

            terminado = null;
        } else {
            ObtenerPermisos();
        }
    }

    private void mostrarAlerta(String mensaje, String tipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(tipo);
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        if (tipo.equals("Whatsapp")) {
            builder.setNegativeButton("Cancelar", null);
        }
        builder.setCancelable(false);
        alertDialog = builder.create();

        alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) alertDialog).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (tipo.equals("Whatsapp")) {
                            ObtenerPermisos();
                            writingExcel.appViewExcel();
                            alertDialog.dismiss();
                        } else {
                            alertDialog.dismiss();
                        }
                    }
                });
            }
        });
        alertDialog.show();
    }

    private void mostrarProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progress = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progress);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void buscarOrdenCompraRetrofit(String ordenCompraBuscar) {
        mostrarProgressBar();
        detalleOrdenCompra = new ArrayList<>();
        String url = getString(R.string.URL);
        APIService service = RetrofitClient.getClient(url).create(APIService.class);

        Call<List<DetalleOrdenCompra>> call = service.obtenerDetalleOrden(ordenCompraBuscar, almacenResponsable);
        call.enqueue(new Callback<List<DetalleOrdenCompra>>() {
            @Override
            public void onResponse(Call<List<DetalleOrdenCompra>> call, Response<List<DetalleOrdenCompra>> response) {
                alertDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    detalleOrdenCompra = (ArrayList<DetalleOrdenCompra>) response.body();
                    ingresoListJsonString = gson.toJson(detalleOrdenCompra);

                    if (detalleOrdenCompra.size() > 0) {
                        if (sinProcesar == null) {
                            dialogo_buscar.dismiss();
                        } else {
                            dialogo_detalles2.dismiss();
                        }
                        mostrarDetalleIngreso();
                    } else {
                        mostrarAlerta("No se encontró la orden de compra.", "Error");
                    }
                } else {
                    mostrarAlerta("No se encontró la orden de compra.", "Error");
                }
            }

            @Override
            public void onFailure(Call<List<DetalleOrdenCompra>> call, Throwable t) {
                alertDialog.dismiss();
                mostrarAlerta("Error de conexión: " + t.getMessage(), "Error");
            }
        });
    }

    private void filtrarBusqueda() {
        tilBusqueda.setErrorEnabled(false);
        if (txtBusqueda.getText().toString().isEmpty()) {
            adaDetalleOrdenCompra.filtrado = false;
            detalleOrdenCompra = adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro;
        } else {
            adaDetalleOrdenCompra.filtrado = true;
            try {
                Float codigo = Float.parseFloat(txtBusqueda.getText().toString());
                detalleOrdenCompra = (ArrayList<DetalleOrdenCompra>) adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro.stream()
                        .filter(x -> (x.getCodigo().contains(txtBusqueda.getText().toString())) || (x.getCodigoEAN()).contains(txtBusqueda.getText().toString()))
                        .collect(Collectors.toList());

            } catch (NumberFormatException e) {
                detalleOrdenCompra = (ArrayList<DetalleOrdenCompra>) adaDetalleOrdenCompra.detalleOrdenComprasNoFiltro.stream()
                        .filter(x -> (x.getDescripcion().toLowerCase().contains(txtBusqueda.getText().toString().toLowerCase())))
                        .collect(Collectors.toList());
            } catch (Exception e) {
                tilBusqueda.setError(e.getMessage());
            }
        }

        adaDetalleOrdenCompra.detalleOrdenCompras = detalleOrdenCompra;
        adaDetalleOrdenCompra.notifyDataSetChanged();
    }

    private void recargarRV() {
        rvItemsOrdenCompra.setLayoutManager(new LinearLayoutManager(this));
        adaDetalleOrdenCompra = new AdaDetalleOrdenCompra(detalleOrdenCompra, bnGuardar, this);
        rvItemsOrdenCompra.setAdapter(adaDetalleOrdenCompra);
        adaDetalleOrdenCompra.notifyDataSetChanged();
        indiceModificarConteo = -1;
        adaDetalleOrdenCompra.habilitarGuardado();
    }

    private Integer codigoNuevo() {
        Integer codigoNuego = 0;

        if (detalleOrdenCompra.get(detalleOrdenCompra.size() - 1).getNuevo()) {
            codigoNuego = Integer.parseInt(detalleOrdenCompra.get(detalleOrdenCompra.size() - 1).getCodigo().substring(5)) + 1;
        }
        return codigoNuego;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 666:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                } else {
                    ObtenerPermisos();
                }
        }
    }
}
