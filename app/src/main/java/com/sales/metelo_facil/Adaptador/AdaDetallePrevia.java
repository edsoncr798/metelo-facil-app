package com.sales.metelo_facil.Adaptador;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sales.metelo_facil.Modelos.DetalleOrdenCompra;
import com.sales.metelo_facil.Modelos.ordenCompraNuevo;
import com.sales.metelo_facil.Modelos.ordenCompraPendiente;
import com.sales.metelo_facil.R;

import java.util.ArrayList;

public class AdaDetallePrevia extends RecyclerView.Adapter<AdaDetallePrevia.ViewHolderDetallePrevia> {
    private Context context;
    private ArrayList<DetalleOrdenCompra> detalleOrdenCompras;

    public AdaDetallePrevia(Context context, ArrayList<DetalleOrdenCompra> detalleOrdenCompras) {
        this.context = context;
        this.detalleOrdenCompras = detalleOrdenCompras;
    }

    @NonNull
    @Override
    public ViewHolderDetallePrevia onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_detalle_no_procesado, parent, false);
        return new ViewHolderDetallePrevia(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderDetallePrevia holder, int position) {
        holder.txtProducto.setText(detalleOrdenCompras.get(position).getCodigo() + " - "
                + detalleOrdenCompras.get(position).getDescripcion());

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
    }

    @Override
    public int getItemCount() {
        return detalleOrdenCompras.size();
    }

    public class ViewHolderDetallePrevia extends RecyclerView.ViewHolder {
        private TextView txtProducto, txtUniBaseDesc, txtUniBaseCant, txtUniMinDesc, txtUniMinCant;

        public ViewHolderDetallePrevia(@NonNull View itemView) {
            super(itemView);
            txtProducto = itemView.findViewById(R.id.sinProcesar_txtProducto);
            txtUniBaseDesc = itemView.findViewById(R.id.sinProcesar_txtUndBaseDesc);
            txtUniBaseCant = itemView.findViewById(R.id.sinProcesar_txtUndBaseCant);
            txtUniMinDesc = itemView.findViewById(R.id.sinProcesar_txtUndMinDesc);
            txtUniMinCant = itemView.findViewById(R.id.sinProcesar_txtUndMinCant);
        }
    }
}
