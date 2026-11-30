package com.mamas.ayammasseh.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.models.CartItem;
import com.mamas.ayammasseh.utils.Constants;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartItemList;
    private CartActionListener listener;

    public interface CartActionListener {
        void onQuantityChanged(int cartItemId, int newQuantity);
        void onDeleteItem(int cartItemId);
    }

    public CartAdapter(Context context, List<CartItem> cartItemList, CartActionListener listener) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItemList.get(position);
        holder.tvProductName.setText(item.getProductName());

        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        holder.tvPrice.setText(formatRupiah.format(item.getSubtotal()).replace(",00", ""));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        String imageUrl = Constants.BASE_URL + "uploads/products/" + item.getImage();
        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.ivProduct);

        holder.btnPlus.setOnClickListener(v -> {
            listener.onQuantityChanged(item.getCartItemId(), item.getQuantity() + 1);
        });

        holder.btnMinus.setOnClickListener(v -> {
            listener.onQuantityChanged(item.getCartItemId(), item.getQuantity() - 1);
        });

        holder.btnDelete.setOnClickListener(v -> {
            listener.onDeleteItem(item.getCartItemId());
        });
    }

    @Override
    public int getItemCount() {
        return cartItemList != null ? cartItemList.size() : 0;
    }

    public void updateList(List<CartItem> newList) {
        this.cartItemList = newList;
        notifyDataSetChanged();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvProductName, tvPrice, tvQuantity;
        Button btnPlus, btnMinus;
        ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivCartProduct);
            tvProductName = itemView.findViewById(R.id.tvCartProductName);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
