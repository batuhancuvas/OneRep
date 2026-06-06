package com.example.onerep;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class UsdaFood {

    @SerializedName("fdcId")
    public long fdcId;

    @SerializedName("description")
    public String description;

    @SerializedName("dataType")
    public String dataType;

    @SerializedName("foodNutrients")
    public List<FoodNutrient> foodNutrients;

    public static class FoodNutrient {
        @SerializedName("nutrientId")
        public int nutrientId;

        @SerializedName("nutrientName")
        public String nutrientName;

        @SerializedName("value")
        public double value;

        @SerializedName("unitName")
        public String unitName;
    }

    public double getCalories() {
        return getNutrient(1008);
    }

    public double getProtein() {
        return getNutrient(1003);
    }

    public double getCarbs() {
        return getNutrient(1005);
    }

    public double getFat() {
        return getNutrient(1004);
    }

    private double getNutrient(int nutrientId) {
        if (foodNutrients == null) return 0;
        for (FoodNutrient n : foodNutrients) {
            if (n.nutrientId == nutrientId) return n.value;
        }
        return 0;
    }

    public static UsdaFood fromCatalog(long id, String foodId) {
        FoodCatalog.Food catalogFood = FoodCatalog.get(foodId);
        if (catalogFood == null) return null;

        return createManual(
                id,
                catalogFood.displayName,
                "Recommended",
                FoodCatalog.caloriesFor(foodId, 100),
                catalogFood.proteinPer100,
                catalogFood.carbsPer100,
                catalogFood.fatPer100
        );
    }

    public static UsdaFood createManual(long id, String description, String dataType,
                                        double calories, double protein, double carbs, double fat) {
        UsdaFood food = new UsdaFood();
        food.fdcId = id;
        food.description = description;
        food.dataType = dataType;
        food.foodNutrients = new ArrayList<>();

        food.foodNutrients.add(createNutrient(1008, "Energy", calories, "KCAL"));
        food.foodNutrients.add(createNutrient(1003, "Protein", protein, "G"));
        food.foodNutrients.add(createNutrient(1005, "Carbohydrate, by difference", carbs, "G"));
        food.foodNutrients.add(createNutrient(1004, "Total lipid (fat)", fat, "G"));

        return food;
    }

    private static FoodNutrient createNutrient(int id, String name, double value, String unit) {
        FoodNutrient nutrient = new FoodNutrient();
        nutrient.nutrientId = id;
        nutrient.nutrientName = name;
        nutrient.value = value;
        nutrient.unitName = unit;
        return nutrient;
    }
}