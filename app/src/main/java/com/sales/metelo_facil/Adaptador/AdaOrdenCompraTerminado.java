package com.sales.metelo_facil.Adaptador;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.Modelos.ordenCompraTerminado;
import com.sales.metelo_facil.R;

import java.util.ArrayList;

public class AdaOrdenCompraTerminado extends RecyclerView.Adapter<AdaOrdenCompraTerminado.ViewHolderCompraTerminado> {
    private Context context;
    private ArrayList<ordenCompraTerminado> ordenCompraTerminados;
    public int indiceSeleccionado;

    public AdaOrdenCompraTerminado(Context context, ArrayList<ordenCompraTerminado> ordenCompraTerminados) {
        this.context = context;
        this.ordenCompraTerminados = ordenCompraTerminados;
        indiceSeleccionado = -1;
    }

    @NonNull
    @Override
    public ViewHolderCompraTerminado onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_orden_compra_pendiente, parent, false);
        return new ViewHolderCompraTerminado(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderCompraTerminado holder, int position) {
        holder.txtNumeroDocumento.setText(ordenCompraTerminados.get(position).getNumeroDocumento());
        holder.txtNumeroOrdenCompra.setText(ordenCompraTerminados.get(position).getNumeroOrdenCompra());
        holder.txtProveedor.setText(ordenCompraTerminados.get(position).getProveedor());
        holder.txtFacturaProveedor.setText(ordenCompraTerminados.get(position).getFacturaProveedor());
        holder.txtFechaRecepcion.setText(ordenCompraTerminados.get(position).getFechaIngreso());

        if (ordenCompraTerminados.get(position).isSeleccionado()) {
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
                        ordenCompraTerminados.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    else {
                        ordenCompraTerminados.get(indiceSeleccionado).setSeleccionado(false);
                        indiceSeleccionado = holder.getAdapterPosition();
                        ordenCompraTerminados.get(holder.getAdapterPosition()).setSeleccionado(true);
                    }
                    notifyDataSetChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return ordenCompraTerminados.size();
    }

    public int getIdSeleccionado(){
        return ordenCompraTerminados.get(indiceSeleccionado).getID();
    }

    public ordenCompraTerminado getOrdenCompraTerminado(){
        return ordenCompraTerminados.get(indiceSeleccionado);
    }

    public class ViewHolderCompraTerminado extends RecyclerView.ViewHolder {
        private TextView txtNumeroDocumento, txtNumeroOrdenCompra, txtProveedor, txtFacturaProveedor, txtFechaRecepcion;
        private CheckBox cbxSeleccionar;
        LinearLayout contenedor;
        public ViewHolderCompraTerminado(@NonNull View itemView) {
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
