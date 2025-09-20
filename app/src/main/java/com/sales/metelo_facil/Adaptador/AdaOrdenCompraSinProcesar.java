package com.sales.metelo_facil.Adaptador;

import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sales.metelo_facil.MainActivity;
import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.Modelos.ordenCompraSinProcesar;
import com.sales.metelo_facil.R;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

public class AdaOrdenCompraSinProcesar extends RecyclerView.Adapter<AdaOrdenCompraSinProcesar.ViewHolderOrdenCompraSinProcesar> {
    private Context context;
    private ArrayList<ordenCompraSinProcesar> ordenComprasSinProcesar;
    private String almacen;
    private AlertDialog alertDialog, dialogo_detalles2;
    private AdaDetallePrevia itemSinProcesar;
    private Gson gson = new Gson();
    public int indiceSeleccionado;

    public AdaOrdenCompraSinProcesar(Context context, ArrayList<ordenCompraSinProcesar> ordenComprasSinProcesar, String almacen) {
        this.context = context;
        this.ordenComprasSinProcesar = ordenComprasSinProcesar;
        this.almacen = almacen;
        indiceSeleccionado = -1;
    }

    @NonNull
    @Override
    public ViewHolderOrdenCompraSinProcesar onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_orden_compra_sin_procesar, parent, false);
        return new ViewHolderOrdenCompraSinProcesar(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderOrdenCompraSinProcesar holder, int position) {
        holder.txtNumeroOrdenCompra.setText(ordenComprasSinProcesar.get(position).getNumeroOrdenCompra());
        holder.txtFecha.setText(ordenComprasSinProcesar.get(position).getFecha());
        //holder.txtEstadoFacturacion.setText("Estado facturación: " + ordenComprasSinProcesar.get(position).getEstadoFacturacion());
        holder.txtEstadoEntrega.setText(ordenComprasSinProcesar.get(position).getEstadoEntrega());

        if (ordenComprasSinProcesar.get(position).isSeleccionado()) {
            holder.contenedor.setBackgroundColor(context.getColor(R.color.colorAccent));
            holder.cbxSeleccionar.setChecked(true);
            holder.cbxSeleccionar.setEnabled(false);
        }
        else {
            holder.cbxSeleccionar.setChecked(false);
            holder.contenedor.setBackground(null);
            holder.cbxSeleccionar.setEnabled(true);
        }

        holder.cbxSeleccionar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (holder.cbxSeleccionar.isChecked()){
                    if (indiceSeleccionado == -1){
                        indiceSeleccionado = holder.getAdapterPosition();
                        ordenComprasSinProcesar.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    else {
                        ordenComprasSinProcesar.get(indiceSeleccionado).setSeleccionado(false);
                        indiceSeleccionado = holder.getAdapterPosition();
                        ordenComprasSinProcesar.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    notifyDataSetChanged();
                }
            }
        });

        holder.btnVistaPrevia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new buscar_ordenCompra(ordenComprasSinProcesar.get(holder.getAdapterPosition()).getNumeroOrdenCompra()).execute();
            }
        });
    }

    private void mostrarDetalleSinProcesar(ArrayList<DetalleOrdenCompra> detalleOrdenCompras) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.orden_compra_pendientes, null);
        RecyclerView rvItemsSinProcesar = view.findViewById(R.id.pendientes_ReciclerItems);
        rvItemsSinProcesar.setLayoutManager(new LinearLayoutManager(context));
        itemSinProcesar = new AdaDetallePrevia(context, detalleOrdenCompras);
        rvItemsSinProcesar.setAdapter(itemSinProcesar);
        itemSinProcesar.notifyDataSetChanged();

        builder.setView(view).setPositiveButton("ATRAS", null)
                .setCancelable(false);
        dialogo_detalles2 = builder.create();
        dialogo_detalles2.setTitle("Vista previa");

        dialogo_detalles2.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                Button button = ((AlertDialog) dialogo_detalles2).getButton(AlertDialog.BUTTON_POSITIVE);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialogo_detalles2.dismiss();
                    }
                });
            }
        });

        dialogo_detalles2.show();
    }

    @Override
    public int getItemCount() {
        return ordenComprasSinProcesar.size();
    }

    public String getNumOrdenCompra(){
        return ordenComprasSinProcesar.get(indiceSeleccionado).getNumeroOrdenCompra();
    }

    public class ViewHolderOrdenCompraSinProcesar extends RecyclerView.ViewHolder {
        private TextView txtNumeroOrdenCompra, txtFecha, txtEstadoEntrega;
        private CheckBox cbxSeleccionar;
        private ImageButton btnVistaPrevia;
        LinearLayout contenedor;
        public ViewHolderOrdenCompraSinProcesar(@NonNull View itemView) {
            super(itemView);
            txtNumeroOrdenCompra = itemView.findViewById(R.id.itemOrdenCompraSP_txtNumeroOrdenCompra);
            txtFecha = itemView.findViewById(R.id.itemOrdenCompraSP_txtFecha);
            //txtEstadoFacturacion = itemView.findViewById(R.id.itemOrdenCompraSP_txtEstadoFacturacion);
            txtEstadoEntrega = itemView.findViewById(R.id.itemOrdenCompraSP_txtEstadoEntregado);
            btnVistaPrevia = itemView.findViewById(R.id.itemOrdenCompraSP_btnVistaPrevia);
            cbxSeleccionar = itemView.findViewById(R.id.ordenCompraSP_cbxSeleccionar);
            contenedor = itemView.findViewById(R.id.contenedor_item_ordenCompraSinProcesar);
        }
    }

    class buscar_ordenCompra extends AsyncTask {
        String ordenCompraBuscar, respuestaWS, errorWS;
        ArrayList<DetalleOrdenCompra> detalleOrdenCompra;

        public buscar_ordenCompra(String ordenCompraBuscar) {
            this.ordenCompraBuscar = ordenCompraBuscar;
        }

        @Override
        protected void onPreExecute() {
            mostrarProgressBar();
            detalleOrdenCompra = new ArrayList<>();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            String SOAP_ACTION = "http://sanjuancito.com/json_obtener_detalle";
            String NAMESPACE = "http://sanjuancito.com/";
            String METHOD_NAME = "json_obtener_detalle";
            String URL = context.getString(R.string.URL);

            try {
                SoapObject respuesta = new SoapObject(NAMESPACE, METHOD_NAME);
                respuesta.addProperty("numero_ordencompra", ordenCompraBuscar);
                respuesta.addProperty("numeroAlmacen", almacen);

                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(respuesta);
                HttpTransportSE transporte = new HttpTransportSE(URL, 50000);
                transporte.call(SOAP_ACTION, sobre);

                SoapPrimitive response = (SoapPrimitive) sobre.getResponse();
                respuestaWS = response.getValue().toString();

                String jsonResultado = sobre.getResponse().toString();
                if (!jsonResultado.equals("null")) {
                    Type type = new TypeToken<List<DetalleOrdenCompra>>() {
                    }.getType();
                    detalleOrdenCompra = gson.fromJson(jsonResultado, type);
                }
            } catch (SocketTimeoutException exc) {
                errorWS = "Tiempo de espera agotado. Revise su conexión a internet.";
                cancel(true);
            } catch (IOException exc) {
                errorWS = "Ocurrio un error al momento de capturar los datos. Intentelo nuevamente.";
                cancel(true);
            } catch (Exception ex) {
                errorWS = ex.getMessage();
                cancel(true);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            alertDialog.dismiss();
            mostrarDetalleSinProcesar(detalleOrdenCompra);
        }

        @Override
        protected void onCancelled() {
            alertDialog.dismiss();
            mostrarAlerta(errorWS, "Error");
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

    private void mostrarProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View progress = LayoutInflater.from(context).inflate(R.layout.progressbar, null);
        builder.setView(progress);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }
}
