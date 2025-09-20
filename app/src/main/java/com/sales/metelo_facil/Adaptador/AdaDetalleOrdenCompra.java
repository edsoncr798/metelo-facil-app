package com.sales.metelo_facil.Adaptador;

import static android.content.Context.MODE_PRIVATE;
import static androidx.core.app.ActivityCompat.startActivityForResult;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sales.metelo_facil.MainActivity;
import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.Foto;
import com.sales.metelo_facil.Modelos.Nuevo;
import com.sales.metelo_facil.R;
import com.smarteist.autoimageslider.IndicatorView.animation.type.IndicatorAnimationType;
import com.smarteist.autoimageslider.SliderAnimations;
import com.smarteist.autoimageslider.SliderView;

import java.io.File;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdaDetalleOrdenCompra extends RecyclerView.Adapter<AdaDetalleOrdenCompra.ViewHolderDetalleCompra> {

    public ArrayList<DetalleOrdenCompra> detalleOrdenCompras, detalleOrdenComprasNoFiltro;
    public Boolean filtrado = false;
    private Context context;
    private int indiceModificar, indiceBorrar;
    private BottomNavigationView bnGuardar;
    private AlertDialog dialogo_modificarCantidad, dialogo_eliminar, dialogoCantidadProveedor;
    private AlertDialog alertDialog, dialogo_ProductoNuevo, dialogoCalendario;
    // ImageButton btnAgregarFoto, btnEliminarFoto, btnSubirFoto;
    //public AdaSlider adapter;
    public String codigoEditar;
    private CalendarView calendar;

    private TextInputLayout nuevo_tilDescripcion, nuevo_tilCodigoEAN, nuevo_tilUnidad, nuevo_tilCantidad;
    private TextInputEditText nuevo_txtDescripcion, nuevo_txtCodigoEAN, nuevo_txtUnidad, nuevo_txtCantidad, nuevo_txtObservacion,
            nuevo_txtFechaVencimiento, nuevo_txtLote;

    /*private SliderView sliderView;
    private String fotosListJsonString,*/
    private String fechaSeleccionada;
    private Gson gson = new Gson();
    private SharedPreferences sharedPreferencesIngreso;//, sharedPreferencesFotos;

    /*private Boolean TinenePermiso = false;
    private File imagen;
    private String CarpetaImagen = "MeteloRapidoFotos";
    public String RutaImagen, NombreImagen;
    private ArrayList<Foto> fotos;*/

    public AdaDetalleOrdenCompra(ArrayList<DetalleOrdenCompra> detalleOrdenCompras, BottomNavigationView bnGuardar, Context context) {
        this.detalleOrdenCompras = detalleOrdenCompras;
        this.detalleOrdenComprasNoFiltro = detalleOrdenCompras;
        this.bnGuardar = bnGuardar;
        this.context = context;
        indiceModificar = -1;
        indiceBorrar = -1;
    }

    @NonNull
    @Override
    public AdaDetalleOrdenCompra.ViewHolderDetalleCompra onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_orden_compra, parent, false);
        return new ViewHolderDetalleCompra(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final AdaDetalleOrdenCompra.ViewHolderDetalleCompra holder, final int position) {
        holder.cbSeleccionar.setChecked(detalleOrdenCompras.get(position).getRevisado());
        holder.txtDescripcion.setText(detalleOrdenCompras.get(position).getDescripcion());
        holder.txtCodigo.setText(detalleOrdenCompras.get(position).getCodigo());
        holder.txtCodigoEAN.setText(detalleOrdenCompras.get(position).getCodigoEAN());

        if (detalleOrdenCompras.get(position).getFactor() == 1) {
            holder.txtUniBaseDesc.setVisibility(View.GONE);
            holder.txtUniBaseCant.setVisibility(View.GONE);
            holder.txtUniMinDesc.setText(detalleOrdenCompras.get(position).getUnidad());
            Integer cantidadMin = detalleOrdenCompras.get(position).getCantidadBase();
            holder.txtUniMinCant.setText(cantidadMin.toString());
        } else {
            holder.txtUniBaseDesc.setVisibility(View.VISIBLE);
            holder.txtUniBaseCant.setVisibility(View.VISIBLE);
            holder.txtUniMinDesc.setText(detalleOrdenCompras.get(position).getUnidad());
            holder.txtUniBaseDesc.setText(detalleOrdenCompras.get(position).getUnidadRef());
            Integer cantidadBase = detalleOrdenCompras.get(position).getCantidadBase() / detalleOrdenCompras.get(position).getFactor();
            holder.txtUniBaseCant.setText(cantidadBase.toString());
            Integer cantidadMin = detalleOrdenCompras.get(position).getCantidadBase() % detalleOrdenCompras.get(position).getFactor();
            holder.txtUniMinCant.setText(cantidadMin.toString());
        }

        if (detalleOrdenCompras.get(position).getRevisado()) {
            holder.contenedor.setBackgroundColor(context.getColor(R.color.disable));
            holder.btnEliminar.setEnabled(false);
            holder.btnEditar.setEnabled(false);
        }

        holder.cbSeleccionar.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    holder.contenedor.setBackgroundColor(context.getColor(R.color.disable));
                    holder.btnEliminar.setEnabled(false);
                    holder.btnEditar.setEnabled(false);
                } else if (!isChecked) {
                    holder.contenedor.setBackground(null);
                    holder.btnEliminar.setEnabled(true);
                    holder.btnEditar.setEnabled(true);
                }
            }
        });

        holder.cbSeleccionar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Boolean seleccionado = holder.cbSeleccionar.isChecked();
                for (int i = 0; i < detalleOrdenCompras.size(); i++) {
                    if (detalleOrdenCompras.get(i).getCodigo().equals(holder.txtCodigo.getText())) {
                        indiceModificar = i;
                        if (!detalleOrdenCompras.get(i).getNuevo()){
                            if (detalleOrdenCompras.get(i).getCantidadProveedor() > 0){
                                detalleOrdenCompras.get(indiceModificar).setRevisado(seleccionado);
                                notifyItemChanged(indiceModificar);
                                habilitarGuardado();
                                guardarCambios();
                            }
                            else {
                                mostrarAlertaCantidadProveedor(detalleOrdenCompras.get(indiceModificar));
                                holder.cbSeleccionar.setChecked(false);
                            }
                        }
                        else {
                            detalleOrdenCompras.get(indiceModificar).setRevisado(seleccionado);
                            notifyItemChanged(indiceModificar);
                            habilitarGuardado();
                            guardarCambios();
                        }
                        break;
                    }
                }
            }
        });

        holder.btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                detalleOrdenCompras = detalleOrdenComprasNoFiltro;
                notifyDataSetChanged();
                for (int i = 0; i < detalleOrdenCompras.size(); i++) {
                    if (detalleOrdenCompras.get(i).getCodigo().equals(holder.txtCodigo.getText())) {
                        indiceModificar = i;
                    }
                }
                if (detalleOrdenCompras.get(indiceModificar).getNuevo()) {
                    mostrarModificarNuevoProducto(detalleOrdenCompras.get(indiceModificar));
                } else {
                    registrarCantidadProv(detalleOrdenCompras.get(indiceModificar));
                    //mostrarModificarCantidad(detalleOrdenCompras.get(indiceModificar));
                }
            }
        });

        holder.btnEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                for (int i = 0; i < detalleOrdenCompras.size(); i++) {
                    if (detalleOrdenCompras.get(i).getCodigo().equals(holder.txtCodigo.getText())) {
                        indiceModificar = i;
                        break;
                    }
                }

                for (int i = 0; i < detalleOrdenComprasNoFiltro.size(); i++) {
                    if (detalleOrdenComprasNoFiltro.get(i).getCodigo().equals(holder.txtCodigo.getText())) {
                        indiceBorrar = i;
                        break;
                    }
                }

                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Error");
                builder.setMessage("¿Estás seguro que desea quitar " + detalleOrdenCompras.get(indiceModificar).getDescripcion() + "?");
                builder.setPositiveButton("Aceptar", null)
                        .setNegativeButton("Cancelar", null)
                        .setCancelable(false);
                dialogo_eliminar = builder.create();
                dialogo_eliminar.setTitle("Quitar producto");
                dialogo_eliminar.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface dialog) {
                        Button button = ((AlertDialog) dialogo_eliminar).getButton(AlertDialog.BUTTON_POSITIVE);
                        button.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                /*if (detalleOrdenComprasNoFiltro.get(indiceBorrar).getNuevo()) {
                                    obtenerFotos();
                                    for (int i = 0; i < fotos.size(); i++) {
                                        if (fotos.get(i).getCodigo().equals(holder.txtCodigo.getText())) {
                                            fotos.remove(i);
                                            i--;
                                        }
                                    }
                                }*/

                                if (detalleOrdenComprasNoFiltro.size() > detalleOrdenCompras.size()) {
                                    detalleOrdenCompras.remove(indiceModificar);
                                    detalleOrdenComprasNoFiltro.remove(indiceBorrar);
                                    notifyItemRemoved(indiceModificar);
                                } else {
                                    detalleOrdenComprasNoFiltro.remove(indiceBorrar);
                                    notifyItemRemoved(indiceBorrar);
                                }

                                //guardarFotos();
                                guardarCambios();
                                habilitarGuardado();
                                dialogo_eliminar.dismiss();
                                indiceModificar = -1;
                                indiceBorrar = -1;
                            }
                        });
                    }
                });
                dialogo_eliminar.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return detalleOrdenCompras.size();
    }

    public class ViewHolderDetalleCompra extends RecyclerView.ViewHolder {
        private TextView txtDescripcion, txtCodigo, txtCodigoEAN, txtUniBaseDesc, txtUniBaseCant, txtUniMinDesc, txtUniMinCant;
        private EditText txtObservacion;
        private CheckBox cbSeleccionar;
        private ImageButton btnEditar, btnEliminar;
        private LinearLayout contenedor;

        public ViewHolderDetalleCompra(@NonNull View itemView) {
            super(itemView);
            contenedor = itemView.findViewById(R.id.contenedor_item_ordenCompra);
            txtDescripcion = itemView.findViewById(R.id.ordenCompra_txtDescripcion);
            txtCodigo = itemView.findViewById(R.id.ordenCompra_txtCodigo);
            txtCodigoEAN = itemView.findViewById(R.id.ordenCompra_txtCodigoEAN);
            txtUniBaseDesc = itemView.findViewById(R.id.ordenCompra_txtUndBaseDesc);
            txtUniBaseCant = itemView.findViewById(R.id.ordenCompra_txtUndBaseCant);
            txtUniMinDesc = itemView.findViewById(R.id.ordenCompra_txtUndMinDesc);
            txtUniMinCant = itemView.findViewById(R.id.ordenCompra_txtUndMinCant);
            cbSeleccionar = itemView.findViewById(R.id.ordenCompra_cbxSeleccionar);
            btnEditar = itemView.findViewById(R.id.ordenCompra_btnEditar);
            btnEliminar = itemView.findViewById(R.id.ordenCompra_btnEliminar);
            txtObservacion = itemView.findViewById(R.id.di_txtObservacion);
        }
    }

    private void mostrarIngresarRechazados(DetalleOrdenCompra detalleOrdenCompra) {
    }

    private void mostrarAlertaCantidadProveedor(DetalleOrdenCompra detalleOrdenCompra){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Avertencia");
        builder.setMessage("Aún no ha registrado la cantidad del proveedor, ¿Desea ingresar la cantidad ahora?");
        builder.setPositiveButton("Continuar", null);
        builder.setNegativeButton("Cancelar", null);
        builder.setCancelable(false);
        alertDialog = builder.create();

        alertDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) alertDialog).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        registrarCantidadProv(detalleOrdenCompra);
                        alertDialog.dismiss();
                    }
                });
            }
        });

        alertDialog.show();
    }

    private void mostrarModificarCantidad(final DetalleOrdenCompra detalleOrdenCompra) {
        final TextView txtCodigo, txtDescripcion, txtUndBase, txtUndMin, txtCantBase, txtCantMin;
        EditText txtObservacion;
        TextInputEditText txtFechaVencimiento, txtLote;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.modificar_cantidad, null);
        txtCodigo = view.findViewById(R.id.modCant_txtCodigo);
        txtDescripcion = view.findViewById(R.id.modCant_txtDescripcion);
        txtUndBase = view.findViewById(R.id.modCant_txtUndBase);
        txtUndMin = view.findViewById(R.id.modCant_txtUndMin);
        txtCantBase = view.findViewById(R.id.modCant_txtValorBase);
        txtCantMin = view.findViewById(R.id.modCant_txtValorMin);
        txtObservacion = view.findViewById(R.id.modCant_txtObservacion);
        txtFechaVencimiento = view.findViewById(R.id.modCant_txtFechaVencimiento);
        txtLote = view.findViewById(R.id.modCant_txtLote);

        txtCodigo.setText(detalleOrdenCompra.getCodigo());
        txtDescripcion.setText(detalleOrdenCompra.getDescripcion());
        txtObservacion.setText(detalleOrdenCompra.getObservacion());
        txtFechaVencimiento.setText(detalleOrdenCompra.getFechaVencimiento());
        txtLote.setText(detalleOrdenCompra.getLote());

        if (detalleOrdenCompra.getFactor() == 1) {
            txtUndBase.setVisibility(View.GONE);
            txtCantBase.setVisibility(View.GONE);
            txtUndMin.setText(detalleOrdenCompra.getUnidad());
            Integer cantidadMin = detalleOrdenCompra.getCantidadBase();
            txtCantMin.setText(cantidadMin.toString());
        } else {
            txtUndMin.setText(detalleOrdenCompra.getUnidad());
            txtUndBase.setText(detalleOrdenCompra.getUnidadRef());
            Integer cantidadBase = detalleOrdenCompra.getCantidadBase() / detalleOrdenCompra.getFactor();
            txtCantBase.setText(cantidadBase.toString());
            Integer cantidadMin = detalleOrdenCompra.getCantidadBase() % detalleOrdenCompra.getFactor();
            txtCantMin.setText(cantidadMin.toString());
        }

        /*txtFechaVencimiento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fechaSeleccionada = "";
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                View viewC = LayoutInflater.from(context).inflate(R.layout.fecha_calendario, null);
                calendar = viewC.findViewById(R.id.BuscarCalFecha);
                builder.setView(viewC).setPositiveButton("ACEPTAR", null)
                        .setNegativeButton("Cancelar", null)
                        .setCancelable(true);
                dialogoCalendario = builder.create();
                dialogoCalendario.setTitle("Seleccione la fecha de vencimiento");

                calendar.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
                    @Override
                    public void onSelectedDayChange(@NonNull CalendarView calendarView, int año, int mes, int dia) {
                        int _mes = mes + 1;
                        fechaSeleccionada = String.format("%02d", dia) + "-" + String.format("%02d", _mes) + "-" + año;
                    }
                });

                dialogoCalendario.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface dialogInterface) {
                        Button button = ((AlertDialog) dialogoCalendario).getButton(AlertDialog.BUTTON_POSITIVE);
                        button.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                txtFechaVencimiento.setText(fechaSeleccionada);
                                dialogoCalendario.dismiss();
                            }
                        });
                    }
                });

                dialogoCalendario.show();
            }
        });*/

        builder.setView(view).setPositiveButton("Aceptar", null)
                .setNegativeButton("Cancelar", null)
                .setCancelable(false);
        dialogo_modificarCantidad = builder.create();
        dialogo_modificarCantidad.setTitle("Ingreso físico al almacén");

        dialogo_modificarCantidad.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_modificarCantidad).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int cantidadMod = 0;
                        if (!txtCantBase.getText().toString().isEmpty()) {
                            cantidadMod = Integer.parseInt(txtCantBase.getText().toString()) * detalleOrdenCompra.getFactor();
                        }

                        if (!txtCantMin.getText().toString().isEmpty()) {
                            cantidadMod += Integer.parseInt(txtCantMin.getText().toString());
                        }

                        if (cantidadMod <= detalleOrdenCompra.getCantidadBaseOriginal()) {
                            detalleOrdenCompras.get(indiceModificar).setCantidadBase(cantidadMod);
                            detalleOrdenCompras.get(indiceModificar).setObservacion(txtObservacion.getText().toString());
                            detalleOrdenCompras.get(indiceModificar).setFechaVencimiento(txtFechaVencimiento.getText().toString());
                            detalleOrdenCompras.get(indiceModificar).setLote(txtLote.getText().toString());
                            notifyItemChanged(indiceModificar);

                            detalleOrdenComprasNoFiltro = detalleOrdenCompras;

                            guardarCambios();

                            indiceModificar = -1;
                            dialogo_modificarCantidad.dismiss();
                        } else {
                            mostrarAlerta("La cantidad ingresada es superior a la permitida.", "Aviso");
                        }
                    }
                });

                Button buttonN = ((AlertDialog) dialogo_modificarCantidad).getButton(AlertDialog.BUTTON_NEGATIVE);
                buttonN.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

                        dialogo_modificarCantidad.dismiss();
                    }
                });
            }
        });

        txtCantMin.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (!txtCantMin.getText().toString().equals("")) {
                        if (detalleOrdenCompra.getFactor() > 1 && Integer.parseInt(txtCantMin.getText().toString()) >= detalleOrdenCompra.getFactor()) {
                            mostrarAlerta("La cantidad ingresada no debe ser mayor o igual que el factor de conversión.", "Aviso");
                            txtCantMin.setText("");
                        }
                    }
                }
                return false;
            }
        });

        dialogo_modificarCantidad.show();
        /*txtCantBase.requestFocus();
        dialogo_modificarCantidad.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);*/
    }

    private void mostrarModificarNuevoProducto(final DetalleOrdenCompra detalleOrdenCompra) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.producto_nuevo, null);
        /*sliderView = view.findViewById(R.id.imageSlider);
        btnAgregarFoto = view.findViewById(R.id.nuevo_btnAgregarFoto);
        btnEliminarFoto = view.findViewById(R.id.nuevo_btnEliminarFoto);
        btnSubirFoto = view.findViewById(R.id.nuevo_btnSubirFoto);*/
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

        nuevo_txtDescripcion.addTextChangedListener(new AdaDetalleOrdenCompra.validacionTextWatcher(nuevo_txtDescripcion));
        nuevo_txtCodigoEAN.addTextChangedListener(new AdaDetalleOrdenCompra.validacionTextWatcher(nuevo_txtCodigoEAN));
        nuevo_txtUnidad.addTextChangedListener(new AdaDetalleOrdenCompra.validacionTextWatcher(nuevo_txtUnidad));
        nuevo_txtCantidad.addTextChangedListener(new AdaDetalleOrdenCompra.validacionTextWatcher(nuevo_txtCantidad));

        codigoEditar = detalleOrdenCompra.getCodigo();
        nuevo_txtDescripcion.setText(detalleOrdenCompra.getDescripcion());
        nuevo_txtCodigoEAN.setText(detalleOrdenCompra.getCodigoEAN());
        nuevo_txtUnidad.setText(detalleOrdenCompra.getUnidad());
        nuevo_txtCantidad.setText(detalleOrdenCompra.getCantidadBase().toString());
        nuevo_txtObservacion.setText(detalleOrdenCompra.getObservacion());
        nuevo_txtFechaVencimiento.setText(detalleOrdenCompra.getFechaVencimiento());
        nuevo_txtLote.setText(detalleOrdenCompra.getLote());
        /*adapter = new AdaSlider(context);
        sliderView.setSliderAdapter(adapter);
        sliderView.setIndicatorAnimation(IndicatorAnimationType.WORM);
        sliderView.setSliderTransformAnimation(SliderAnimations.SIMPLETRANSFORMATION);
        //sliderView.setAutoCycleDirection(SliderView.AUTO_CYCLE_DIRECTION_BACK_AND_FORTH);
        sliderView.setIndicatorSelectedColor(Color.WHITE);
        sliderView.setIndicatorUnselectedColor(Color.GRAY);
        //sliderView.setScrollTimeInSec(3);
        //sliderView.setAutoCycle(true);
        sliderView.startAutoCycle();

        obtenerFotos();

        for (Foto tmp : fotos) {
            if (tmp.getCodigo().equals(detalleOrdenCompra.getCodigo())) {
                Foto sliderItem = new Foto();
                sliderItem.setCodigo(tmp.getCodigo());
                sliderItem.setDescription(tmp.getDescription());
                //sliderItem.setImage(tmp.getImage());
                sliderItem.setUri(tmp.getUri());
                sliderItem.setPath(tmp.getPath());
                adapter.addItem(sliderItem);
            }
        }*/

        builder.setView(view).setPositiveButton("GUARDAR", null)
                .setNegativeButton("CANCELAR", null)
                .setCancelable(false);
        dialogo_ProductoNuevo = builder.create();
        dialogo_ProductoNuevo.setTitle("Producto Nuevo");

        //txtObservacion.addTextChangedListener(new MainActivity.validacionTextWatcher(txtObservacion));

        dialogo_ProductoNuevo.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_ProductoNuevo).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (validar_nuevoDescripcion() && validar_nuevoCodigoEan() && validar_nuevoUnidad() && validar_nuevoCantidad()) {
                            //if (adapter.getCount() > 0) {
                            detalleOrdenCompras.get(indiceModificar).setDescripcion(nuevo_txtDescripcion.getText().toString().toUpperCase());
                            detalleOrdenCompras.get(indiceModificar).setCodigoEAN(nuevo_txtCodigoEAN.getText().toString());
                            detalleOrdenCompras.get(indiceModificar).setUnidad(nuevo_txtUnidad.getText().toString().toUpperCase());
                            detalleOrdenCompras.get(indiceModificar).setUnidadRef(nuevo_txtUnidad.getText().toString().toUpperCase());
                            detalleOrdenCompras.get(indiceModificar).setCantidadBase(Integer.parseInt(nuevo_txtCantidad.getText().toString()));
                            detalleOrdenCompras.get(indiceModificar).setObservacion(nuevo_txtObservacion.getText().toString().toUpperCase());
                            detalleOrdenCompras.get(indiceModificar).setFechaVencimiento(nuevo_txtFechaVencimiento.getText().toString());
                            detalleOrdenCompras.get(indiceModificar).setLote(nuevo_txtLote.getText().toString().toUpperCase());

                            notifyItemChanged(indiceModificar);

                            bnGuardar.getMenu().findItem(R.id.menuGuardar).setEnabled(false);
                            bnGuardar.setItemIconTintList(ContextCompat.getColorStateList(context, R.color.drawer_item));
                            bnGuardar.setItemTextColor(ContextCompat.getColorStateList(context, R.color.drawer_item));

                            guardarCambios();
                                /*guardarFotos();

                                adapter = null;*/

                            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

                            dialogo_ProductoNuevo.dismiss();

                            /*} else {
                                mostrarAlerta("Debe adjuntar por lo menos una imagen.", "Aviso");
                            }*/
                        }
                    }
                });
            }
        });

        /*
        btnAgregarFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TinenePermiso) {
                    File folder = new File(context.getExternalMediaDirs()[0].getAbsolutePath(), CarpetaImagen);
                    if (!folder.exists()) {
                        folder.mkdirs();
                    }
                    NombreImagen = (System.currentTimeMillis() / 1000) + ".jpg";
                    RutaImagen = folder + File.separator + NombreImagen;
                    imagen = new File(RutaImagen);

                    Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(context, context.getPackageName() + ".provider", imagen));

                    if (takePictureIntent.resolveActivity(context.getPackageManager()) != null) {
                        startActivityForResult(((Activity) context), takePictureIntent, 100, null);
                    }
                } else {
                    ObtenerPermisos();
                }
            }
        });

        btnSubirFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TinenePermiso) {
                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    intent.setType("image/");
                    startActivityForResult(((Activity) context), intent.createChooser(intent, "Seleccione la aplicación"), 10, null);
                }
            }
        });

        btnEliminarFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter.getCount() - 1 >= 0) {
                    adapter.deleteItem(adapter.getCount() - 1);
                    fotos.remove(fotos.size() - 1);
                }
            }
        });

        ObtenerPermisos();
         */
        dialogo_ProductoNuevo.show();
    }

    private void registrarCantidadProv(final DetalleOrdenCompra detalleOrdenCompra) {
        final TextView txtCodigo, txtDescripcion, txtUndBase, txtUndMin, txtCantBase, txtCantMin;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.cantidad_proveedor, null);
        txtCodigo = view.findViewById(R.id.cantProv_txtCodigo);
        txtDescripcion = view.findViewById(R.id.cantProv_txtDescripcion);
        txtUndBase = view.findViewById(R.id.cantProv_txtUndBase);
        txtUndMin = view.findViewById(R.id.cantProv_txtUndMin);
        txtCantBase = view.findViewById(R.id.cantProv_txtValorBase);
        txtCantMin = view.findViewById(R.id.cantProv_txtValorMin);

        txtCodigo.setText(detalleOrdenCompra.getCodigo());
        txtDescripcion.setText(detalleOrdenCompra.getDescripcion());

        if (detalleOrdenCompra.getFactor() == 1) {
            txtUndBase.setVisibility(View.GONE);
            txtCantBase.setVisibility(View.GONE);
            txtUndMin.setText(detalleOrdenCompra.getUnidad());
            Integer cantidadMin = detalleOrdenCompra.getCantidadProveedor();
            txtCantMin.setText(cantidadMin.toString());
        } else {
            txtUndMin.setText(detalleOrdenCompra.getUnidad());
            txtUndBase.setText(detalleOrdenCompra.getUnidadRef());
            Integer cantidadBase = detalleOrdenCompra.getCantidadProveedor() / detalleOrdenCompra.getFactor();
            txtCantBase.setText(cantidadBase.toString());
            Integer cantidadMin = detalleOrdenCompra.getCantidadProveedor() % detalleOrdenCompra.getFactor();
            txtCantMin.setText(cantidadMin.toString());
        }


        builder.setView(view).setPositiveButton("Continuar", null)
                .setNegativeButton("Cancelar", null)
                .setCancelable(false);
        dialogoCantidadProveedor = builder.create();
        dialogoCantidadProveedor.setTitle("Ingresar la cantidad que registra el Proveedor");

        dialogoCantidadProveedor.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogoCantidadProveedor).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        int cantidadMod = 0;
                        if (!txtCantBase.getText().toString().isEmpty()) {
                            cantidadMod = Integer.parseInt(txtCantBase.getText().toString()) * detalleOrdenCompra.getFactor();
                        }

                        if (!txtCantMin.getText().toString().isEmpty()) {
                            cantidadMod += Integer.parseInt(txtCantMin.getText().toString());
                        }

                        detalleOrdenCompras.get(indiceModificar).setCantidadProveedor(cantidadMod);
                        detalleOrdenComprasNoFiltro = detalleOrdenCompras;
                        dialogoCantidadProveedor.dismiss();
                        guardarCambios();

                        mostrarModificarCantidad(detalleOrdenCompras.get(indiceModificar));

                    }
                });

                Button buttonN = ((AlertDialog) dialogoCantidadProveedor).getButton(AlertDialog.BUTTON_NEGATIVE);
                buttonN.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);

                        dialogoCantidadProveedor.dismiss();
                    }
                });
            }
        });

        txtCantMin.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (!txtCantMin.getText().toString().equals("")) {
                        if (detalleOrdenCompra.getFactor() > 1 && Integer.parseInt(txtCantMin.getText().toString()) >= detalleOrdenCompra.getFactor()) {
                            mostrarAlerta("La cantidad ingresada no debe ser mayor o igual que el factor de conversión.", "Aviso");
                            txtCantMin.setText("");
                        }
                    }
                }
                return false;
            }
        });

        dialogoCantidadProveedor.show();
    }

    /*private void ObtenerPermisos() {
        if ((ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) ||
                (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) &&
                (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)) {

            DialogoAlerta();
            //}
        } else {
            TinenePermiso = true;
        }
    }
     */

    private void DialogoAlerta() {
        AlertDialog.Builder dialogo = new AlertDialog.Builder(context);
        dialogo.setTitle("Permisos desactivados");
        dialogo.setMessage("Debe aceptar los permisos para poder crear un producto");
        dialogo.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                ActivityCompat.requestPermissions(alertDialog.getOwnerActivity(), new String[]{Manifest.permission.CAMERA,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                Manifest.permission.READ_EXTERNAL_STORAGE},
                        225);
            }
        });
        dialogo.show();
    }

    public void habilitarGuardado() {
        int verificado = 0;
        for (int i = 0; i < detalleOrdenComprasNoFiltro.size(); i++) {
            if (detalleOrdenComprasNoFiltro.get(i).getRevisado()) {
                verificado++;
            }
        }

        if (verificado == detalleOrdenComprasNoFiltro.size()) {
            bnGuardar.getMenu().findItem(R.id.menuGuardar).setEnabled(true);
            bnGuardar.setItemIconTintList(ColorStateList.valueOf(Color.WHITE));
            bnGuardar.setItemTextColor(ColorStateList.valueOf(Color.WHITE));
        } else {
            bnGuardar.getMenu().findItem(R.id.menuGuardar).setEnabled(false);
            bnGuardar.setItemIconTintList(ContextCompat.getColorStateList(context, R.color.drawer_item));
            bnGuardar.setItemTextColor(ContextCompat.getColorStateList(context, R.color.drawer_item));
        }
    }

    private void mostrarAlerta(String mensaje, String tipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(tipo);
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void guardarCambios() {
        sharedPreferencesIngreso = context.getSharedPreferences("ingresoInfo", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferencesIngreso.edit();
        editor.putString("ingreso_Info", gson.toJson(detalleOrdenComprasNoFiltro));
        editor.commit();
    }

    /*private void guardarFotos() {
        sharedPreferencesFotos = context.getSharedPreferences("fotosInfo", MODE_PRIVATE);
        fotosListJsonString = gson.toJson(fotos);
        SharedPreferences.Editor editorF = sharedPreferencesFotos.edit();
        editorF.putString("fotos_Info", fotosListJsonString);
        editorF.commit();
    }*/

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
                case R.id.nuevo_txtDescripcion:
                    validar_nuevoDescripcion();
                    break;
                case R.id.nuevo_txtCodigoEan:
                    validar_nuevoCodigoEan();
                    break;
                case R.id.nuevo_txtUnidad:
                    validar_nuevoUnidad();
                    break;
                case R.id.nuevo_txtCantidad:
                    validar_nuevoCantidad();
            }
        }
    }

    /*private void obtenerFotos(){
        sharedPreferencesFotos = context.getSharedPreferences("fotosInfo", MODE_PRIVATE);
        fotosListJsonString = sharedPreferencesFotos.getString("fotos_Info", "");
        Type typeS = new TypeToken<List<Foto>>() {
        }.getType();
        fotos = gson.fromJson(fotosListJsonString, typeS);
    }*/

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

    private boolean validar_nuevoCodigoEan() {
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

    private void requestFocus(View view) {
        if (view.requestFocus()) {
            dialogo_ProductoNuevo.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    public void borrameElAno() {
        for (int i = 0; i < detalleOrdenCompras.size(); i++) {
            if (!detalleOrdenCompras.get(i).getRevisado()) {
                detalleOrdenCompras.remove(i);
                i--;
            }
        }
        notifyDataSetChanged();
        habilitarGuardado();
    }
}
