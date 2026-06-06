package com.example.onerep;

import java.util.HashMap;
import java.util.Map;

public class FoodCatalog {

    public static class Food {
        public String id;
        public String displayName;
        public double proteinPer100;
        public double carbsPer100;
        public double fatPer100;

        public Food(String id, String displayName, double proteinPer100, double carbsPer100, double fatPer100) {
            this.id = id;
            this.displayName = displayName;
            this.proteinPer100 = proteinPer100;
            this.carbsPer100 = carbsPer100;
            this.fatPer100 = fatPer100;
        }
    }

    private static final Map<String, Food> foods = new HashMap<>();

    static {
        add("chicken_breast_raw", "Chicken breast, raw", 22.5, 0, 3.3);
        add("chicken_breast_cooked", "Chicken breast, cooked", 31, 0, 3.6);
        add("chicken_thigh_raw", "Chicken thigh, raw", 18.6, 0, 10.7);
        add("chicken_drumstick_raw", "Chicken drumstick, raw", 18, 0, 9);
        add("chicken_cutlet_raw", "Chicken cutlet / pirzola, raw", 19, 0, 13);

        add("egg_whole_raw", "Egg, whole, raw", 13, 1, 10);
        add("egg_white_raw", "Egg white, raw", 10.9, 0.7, 0.2);
        add("egg_whole_boiled", "Egg, whole, hard-boiled", 12.6, 1.1, 10.6);

        add("milk_whole", "Milk, whole", 3.2, 4.8, 3.3);
        add("milk_reduced_2", "Milk, reduced fat 2%", 3.3, 4.8, 2.0);
        add("milk_lowfat_1", "Milk, lowfat 1%", 3.4, 5.0, 1.0);
        add("milk_nonfat", "Milk, nonfat", 3.4, 5.0, 0.1);

        add("white_cheese_feta", "White cheese / feta", 14.2, 4.1, 21.3);
        add("kashar_cheese", "Kaşar cheese", 25, 2, 27);
        add("cheddar_cheese", "Cheddar cheese", 24.9, 1.3, 33.1);
        add("cottage_cheese_2", "Cottage cheese 2%", 12, 4, 2);
        add("greek_yogurt_0", "Greek yogurt 0% fat", 10, 4, 0);
        add("yogurt_plain_whole", "Yogurt, plain, whole milk", 3.5, 4.7, 3.3);

        add("green_olives", "Olives, green", 1.0, 3.8, 15.3);
        add("black_olives", "Olives, black", 0.8, 6.0, 10.9);
        add("olive_oil", "Olive oil", 0, 0, 100);

        add("ground_beef_7", "Ground beef, 7% fat", 21, 0, 7);
        add("ground_beef_20", "Ground beef, 20% fat", 17, 0, 20);
        add("beef_sirloin_raw", "Beef sirloin / kontrafile, raw", 21, 0, 11);
        add("beef_tenderloin_raw", "Beef tenderloin, raw", 21, 0, 8);
        add("beef_ribeye_raw", "Beef ribeye / antrikot, raw", 20, 0, 21);
        add("lamb_chop_raw", "Lamb chop / pirzola, raw", 17, 0, 20);

        add("salmon_raw", "Salmon, raw", 20, 0, 13);
        add("tuna_water", "Tuna canned in water", 26, 0, 1);
        add("cod_raw", "Cod, raw", 18, 0, 0.7);
        add("sea_bass_raw", "Sea bass, raw", 18, 0, 3);
        add("sea_bream_raw", "Sea bream, raw", 20, 0, 4);
        add("mackerel_raw", "Mackerel, raw", 19, 0, 14);
        add("sardines_raw", "Sardines, raw", 21, 0, 11);

        add("oats_raw", "Oats, raw", 13, 67, 7);
        add("brown_rice_raw", "Brown rice, raw", 7.5, 76, 2.7);
        add("white_rice_raw", "White rice, raw", 7.1, 80, 0.7);
        add("white_rice_cooked", "White rice, cooked", 2.7, 28.2, 0.3);
        add("brown_rice_cooked", "Brown rice, cooked", 2.3, 23.5, 0.8);
        add("pasta_raw", "Pasta, raw", 13, 71, 1);
        add("pasta_cooked", "Pasta, cooked", 5.8, 30.9, 0.9);
        add("quinoa_raw", "Quinoa, raw", 14, 64, 6);
        add("bulgur_cooked", "Bulgur, cooked", 3.1, 18.6, 0.2);

        add("potato_raw", "Potato, raw", 2, 17, 0.1);
        add("potato_boiled", "Potato, boiled", 1.9, 20.1, 0.1);
        add("sweet_potato_raw", "Sweet potato, raw", 1.6, 20, 0.1);
        add("sweet_potato_cooked", "Sweet potato, cooked", 2.0, 20.7, 0.2);

        add("chickpeas_cooked", "Chickpeas, cooked", 8.9, 27.4, 2.6);
        add("white_beans_cooked", "White beans, cooked", 8.7, 22.8, 0.5);
        add("lentils_cooked", "Lentils, cooked", 9.0, 20.1, 0.4);
        add("red_lentils_dry", "Red lentils, dry", 24, 60, 1.1);

        add("white_bread", "White bread", 9, 49, 3.2);
        add("whole_wheat_bread", "Whole wheat bread", 13, 41, 4.2);

        add("apple_raw", "Apples, raw, with skin", 0.3, 13.8, 0.2);
        add("orange_raw", "Oranges, raw", 0.9, 11.8, 0.1);
        add("strawberry_raw", "Strawberries, raw", 0.7, 7.7, 0.3);
        add("watermelon_raw", "Watermelon, raw", 0.6, 7.6, 0.2);
        add("grape_raw", "Grapes, raw", 0.7, 18.1, 0.2);
        add("peach_raw", "Peaches, raw", 0.9, 9.5, 0.3);
        add("pear_raw", "Pears, raw", 0.4, 15.2, 0.1);
        add("pineapple_raw", "Pineapple, raw", 0.5, 13.1, 0.1);
        add("mango_raw", "Mango, raw", 0.8, 15.0, 0.4);
        add("kiwi_raw", "Kiwi, raw", 1.1, 14.7, 0.5);
        add("cherry_raw", "Cherries, sweet, raw", 1.1, 16.0, 0.2);
        add("blueberry_raw", "Blueberries, raw", 0.7, 14.5, 0.3);
        add("raspberry_raw", "Raspberries, raw", 1.2, 11.9, 0.7);
        add("apricot_raw", "Apricots, raw", 1.4, 11.1, 0.4);
        add("plum_raw", "Plums, raw", 0.7, 11.4, 0.3);
        add("lemon_raw", "Lemons, raw", 1.1, 9.3, 0.3);
        add("mandarin_raw", "Tangerines (mandarins), raw", 0.8, 13.3, 0.3);
        add("avocado_raw", "Avocados, raw", 2.0, 8.5, 14.7);
        add("fig_raw", "Figs, raw", 0.8, 19.2, 0.3);
        add("pomegranate_raw", "Pomegranates, raw", 1.7, 18.7, 1.2);

        add("tomato_raw", "Tomato, raw", 0.9, 3.9, 0.2);
        add("cucumber_raw", "Cucumber, raw", 0.7, 3.6, 0.1);
        add("carrot_raw", "Carrots, raw", 0.9, 9.6, 0.2);
        add("broccoli_raw", "Broccoli, raw", 2.8, 6.6, 0.4);
        add("spinach_raw", "Spinach, raw", 2.9, 3.6, 0.4);
        add("lettuce_raw", "Lettuce, raw", 1.4, 2.9, 0.2);
        add("onion_raw", "Onions, raw", 1.1, 9.3, 0.1);
        add("garlic_raw", "Garlic, raw", 6.4, 33.1, 0.5);
        add("pepper_green_raw", "Peppers, green, raw", 0.9, 4.6, 0.2);
        add("pepper_red_raw", "Peppers, red, raw", 1.0, 6.0, 0.3);
        add("cauliflower_raw", "Cauliflower, raw", 1.9, 5.0, 0.3);
        add("cabbage_raw", "Cabbage, raw", 1.3, 5.8, 0.1);
        add("eggplant_raw", "Eggplant, raw", 1.0, 5.9, 0.2);
        add("zucchini_raw", "Zucchini, raw", 1.2, 3.1, 0.3);
        add("mushroom_raw", "Mushrooms, white, raw", 3.1, 3.3, 0.3);
        add("corn_raw", "Corn, sweet, raw", 3.3, 19.0, 1.4);

        add("banana", "Banana", 1, 23, 0.3);
        add("almonds_raw", "Almonds, raw", 21, 22, 50);
        add("walnuts_raw", "Walnuts, raw", 15, 14, 65);
        add("peanut_butter", "Peanut butter", 25, 20, 50);
        add("butter", "Butter", 1, 0, 81);
        add("whey_isolate", "Whey isolate powder", 88, 3, 2);
    }

    private static void add(String id, String displayName, double proteinPer100, double carbsPer100, double fatPer100) {
        foods.put(id, new Food(id, displayName, proteinPer100, carbsPer100, fatPer100));
    }

    public static Food get(String id) {
        return foods.get(id);
    }

    public static boolean exists(String id) {
        return foods.containsKey(id);
    }

    public static double proteinFor(String id, double grams) {
        Food f = get(id);
        if (f == null) return 0;
        return grams * f.proteinPer100 / 100.0;
    }

    public static double carbsFor(String id, double grams) {
        Food f = get(id);
        if (f == null) return 0;
        return grams * f.carbsPer100 / 100.0;
    }

    public static double fatFor(String id, double grams) {
        Food f = get(id);
        if (f == null) return 0;
        return grams * f.fatPer100 / 100.0;
    }

    public static double caloriesFor(String id, double grams) {
        double p = proteinFor(id, grams);
        double c = carbsFor(id, grams);
        double f = fatFor(id, grams);
        return 4 * p + 4 * c + 9 * f;
    }

    public static String allowedFoodIdsForPrompt() {
        return "Allowed foodId values only:\n" +
                "chicken_breast_raw, chicken_breast_cooked, chicken_thigh_raw, chicken_drumstick_raw, chicken_cutlet_raw,\n" +
                "egg_whole_raw, egg_white_raw, egg_whole_boiled,\n" +
                "milk_whole, milk_reduced_2, milk_lowfat_1, milk_nonfat,\n" +
                "white_cheese_feta, kashar_cheese, cheddar_cheese, cottage_cheese_2, greek_yogurt_0, yogurt_plain_whole,\n" +
                "green_olives, black_olives, olive_oil,\n" +
                "tomato_raw, cucumber_raw,\n" +
                "ground_beef_7, ground_beef_20, beef_sirloin_raw, beef_tenderloin_raw, beef_ribeye_raw, lamb_chop_raw,\n" +
                "salmon_raw, tuna_water, cod_raw, sea_bass_raw, sea_bream_raw, mackerel_raw, sardines_raw,\n" +
                "oats_raw, brown_rice_raw, white_rice_raw, white_rice_cooked, brown_rice_cooked, pasta_raw, pasta_cooked, quinoa_raw, bulgur_cooked,\n" +
                "potato_raw, potato_boiled, sweet_potato_raw, sweet_potato_cooked,\n" +
                "chickpeas_cooked, white_beans_cooked, lentils_cooked, red_lentils_dry,\n" +
                "white_bread, whole_wheat_bread,\n" +
                "banana, almonds_raw, walnuts_raw, peanut_butter, butter, whey_isolate";
    }
}