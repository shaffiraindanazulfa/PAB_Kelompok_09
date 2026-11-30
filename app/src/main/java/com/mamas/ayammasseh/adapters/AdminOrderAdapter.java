package com.mamas.ayammasseh.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.models.Order;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private AdminOrderListener listener;

    public interface AdminOrderListener {
        void onStatusUpdate(int orderId, String newStatus);
    }

    public AdminOrderAdapter(Context context, List<Order> orderList, AdminOrderListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new AdminOrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminOrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.tvOrderNumber.setText(order.getOrderNumber());
        holder.tvOrderStatus.setText(order.getOrderStatus());
        holder.tvCustomerInfo.setText("Pemesan: " + order.getCustomerName() + " (" + order.getCustomerPhone() + ")");
        holder.tvDeliveryAddress.setText("Alamat: " + order.getDeliveryAddress());

        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        holder.tvOrderTotal.setText(formatRupiah.format(order.getTotalPrice()).replace(",00", ""));

        holder.btnProcess.setOnClickListener(v -> listener.onStatusUpdate(order.getId(), "Sedang Disiapkan"));
        holder.btnComplete.setOnClickListener(v -> listener.onStatusUpdate(order.getId(), "Selesai"));
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    static class AdminOrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderNumber, tvOrderStatus, tvCustomerInfo, tvDeliveryAddress, tvOrderTotal;
        MaterialButton btnProcess, btnComplete;

        public AdminOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderNumber = itemView.findViewById(R.id.tvOrderNumber);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvCustomerInfo = itemView.findViewById(R.id.tvCustomerInfo);
            tvDeliveryAddress = itemView.findViewById(R.id.tvDeliveryAddress);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            btnProcess = itemView.findViewById(R.id.btnProcess);
            btnComplete = itemView.findViewById(R.id.btnComplete);
        }
    }
}
