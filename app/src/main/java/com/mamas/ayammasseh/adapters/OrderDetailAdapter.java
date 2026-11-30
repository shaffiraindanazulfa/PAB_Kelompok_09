package com.mamas.ayammasseh.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.models.OrderItem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.DetailViewHolder> {

    private Context context;
    private List<OrderItem> itemList;

    public OrderDetailAdapter(Context context, List<OrderItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public DetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_detail_product, parent, false);
        return new DetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DetailViewHolder holder, int position) {
        OrderItem item = itemList.get(position);
        holder.tvItemNameQty.setText(item.getProductName() + "  x" + item.getQuantity());

        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        holder.tvItemSubtotal.setText(formatRupiah.format(item.getSubtotal()).replace(",00", ""));
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    static class DetailViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemNameQty, tvItemSubtotal;

        public DetailViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemNameQty = itemView.findViewById(R.id.tvItemNameQty);
            tvItemSubtotal = itemView.findViewById(R.id.tvItemSubtotal);
        }
    }
}
