package com.sales.metelo_facil.Adaptador;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.R;

import java.util.ArrayList;

public class AdaOrdenCompraPendiente extends RecyclerView.Adapter<AdaOrdenCompraPendiente.ViewHolderOrdenCompraPendiente> {
    private Context context;
    private ArrayList<ordenCompraPendiente> ordenCompraPendientes;
    public ordenCompraNuevo ordenCompra;
    public int indiceSeleccionado;

    public AdaOrdenCompraPendiente(Context context, ArrayList<ordenCompraPendiente> ordenCompraPendientes) {
        this.context = context;
        this.ordenCompraPendientes = ordenCompraPendientes;
        ordenCompra = new ordenCompraNuevo();
        indiceSeleccionado = -1;
    }

    @NonNull
    @Override
    public AdaOrdenCompraPendiente.ViewHolderOrdenCompraPendiente onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_orden_compra_pendiente, parent, false);
        return new AdaOrdenCompraPendiente.ViewHolderOrdenCompraPendiente(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdaOrdenCompraPendiente.ViewHolderOrdenCompraPendiente holder, int position) {
        holder.txtNumeroDocumento.setText(ordenCompraPendientes.get(position).getNumeroDocumento());
        holder.txtNumeroOrdenCompra.setText(ordenCompraPendientes.get(position).getNumeroOrdenCompra());
        holder.txtProveedor.setText(ordenCompraPendientes.get(position).getProveedor());
        holder.txtFacturaProveedor.setText(ordenCompraPendientes.get(position).getFacturaProveedor());
        holder.txtFechaRecepcion.setText(ordenCompraPendientes.get(position).getFechaRecepcion());

        if (ordenCompraPendientes.get(position).isSeleccionado()) {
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
                        ordenCompraPendientes.get(holder.getAdapterPosition()).setSeleccionado(true);
                        ordenCompra.setIdOrdenCompra(ordenCompraPendientes.get(indiceSeleccionado).getID());
                        ordenCompra.setSerie(ordenCompraPendientes.get(indiceSeleccionado).getNumeroDocumento());
                    }
                    else {
                        ordenCompraPendientes.get(indiceSeleccionado).setSeleccionado(false);
                        indiceSeleccionado = holder.getAdapterPosition();
                        ordenCompraPendientes.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    notifyDataSetChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return ordenCompraPendientes.size();
    }

    public class ViewHolderOrdenCompraPendiente extends RecyclerView.ViewHolder {
        private TextView txtNumeroDocumento, txtNumeroOrdenCompra, txtProveedor, txtFacturaProveedor, txtFechaRecepcion;
        private CheckBox cbxSeleccionar;
        LinearLayout contenedor;
        public ViewHolderOrdenCompraPendiente(@NonNull View itemView) {
            super(itemView);
            txtNumeroDocumento = itemView.findViewById(R.id.itemOrdenCompra_txtNumeroDocumento);
            txtNumeroOrdenCompra = itemView.findViewById(R.id.itemOrdenCompra_txtNumeroOrdenCompra);
            txtProveedor = itemView.findViewById(R.id.itemOrdenCompra_txtProveedor);
            txtFacturaProveedor = itemView.findViewById(R.id.itemOrdenCompra_txtFacturaProveedor);
            txtFechaRecepcion = itemView.findViewById(R.id.itemOrdenCompra_txtFechaRecepcion);
            cbxSeleccionar = itemView.findViewById(R.id.ordenCompra_cbxSeleccionar);
            contenedor = itemView.findViewById(R.id.contenedor_item_ordenCompraPendiente);
        }
    }
}
