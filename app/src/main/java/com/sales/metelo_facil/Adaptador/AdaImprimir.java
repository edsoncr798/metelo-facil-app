package com.sales.metelo_facil.Adaptador;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AdaImprimir extends RecyclerView.Adapter<AdaImprimir.ViewHolderImprimir> {
    @NonNull
    @Override
    public ViewHolderImprimir onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderImprimir holder, int position) {

    }

    @Override
    public int getItemCount() {
        return 0;
    }

    public class ViewHolderImprimir extends RecyclerView.ViewHolder {
        public ViewHolderImprimir(@NonNull View itemView) {
            super(itemView);
        }
    }
}
