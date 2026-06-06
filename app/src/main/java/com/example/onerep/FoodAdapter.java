package com.example.onerep;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private List<UsdaFood> foods;
    private OnFoodClickListener listener;

    public interface OnFoodClickListener {
        void onFoodClick(UsdaFood food);
    }

    public FoodAdapter(List<UsdaFood> foods, OnFoodClickListener listener) {
        this.foods = foods;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        UsdaFood food = foods.get(position);

        holder.tvFoodName.setText(food.description);

        int calories = (int) Math.round(food.getCalories());
        double protein = round1(food.getProtein());
        double carbs = round1(food.getCarbs());
        double fat = round1(food.getFat());

        String source = "";
        if (food.dataType != null && food.dataType.equalsIgnoreCase("Recommended")) {
            source = " · Recommended";
            holder.tvFoodName.setTypeface(null, Typeface.BOLD);
        } else {
            holder.tvFoodName.setTypeface(null, Typeface.NORMAL);
        }

        holder.tvFoodInfo.setText(
                calories + " kcal · P:" + protein + "g · C:" + carbs + "g · F:" + fat + "g / 100g" + source
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onFoodClick(food);
        });
    }

    @Override
    public int getItemCount() {
        return foods == null ? 0 : foods.size();
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvFoodInfo;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvFoodInfo = itemView.findViewById(R.id.tvFoodInfo);
        }
    }
}