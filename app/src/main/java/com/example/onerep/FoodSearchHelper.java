package com.example.onerep;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class FoodSearchHelper {

    private static class ScoredFood {
        UsdaFood food;
        int score;

        ScoredFood(UsdaFood food, int score) {
            this.food = food;
            this.score = score;
        }
    }

    public static List<UsdaFood> buildRecommendedResults(String query) {
        List<UsdaFood> list = new ArrayList<>();
        addRecommendedResults(query, list);
        return list;
    }

    public static List<UsdaFood> mergeCleanResults(List<UsdaFood> baseList, List<UsdaFood> usdaFoods, String query, int limit) {
        List<UsdaFood> finalList = new ArrayList<>();

        if (baseList != null) {
            for (UsdaFood food : baseList) {
                if (!isDuplicate(food, finalList)) {
                    finalList.add(food);
                }
            }
        }

        List<UsdaFood> cleaned = cleanAndSortUsdaResults(usdaFoods, query);

        for (UsdaFood food : cleaned) {
            if (!isDuplicate(food, finalList)) {
                finalList.add(food);
            }

            if (finalList.size() >= limit) {
                break;
            }
        }

        return finalList;
    }

    private static void addRecommendedResults(String query, List<UsdaFood> list) {
        String q = normalize(query);

        if (containsAny(q, "chicken breast", "tavuk gogsu", "tavuk göğsü")) {
            addCatalog(list, -1, "chicken_breast_raw");
            addCatalog(list, -2, "chicken_breast_cooked");
        }
        if (containsAny(q, "chicken", "tavuk")) {
            addCatalog(list, -3, "chicken_breast_raw");
            addCatalog(list, -4, "chicken_thigh_raw");
            addCatalog(list, -5, "chicken_drumstick_raw");
            addCatalog(list, -6, "chicken_cutlet_raw");
        }
        if (containsAny(q, "tavuk but", "chicken thigh", "but")) {
            addCatalog(list, -7, "chicken_thigh_raw");
            addCatalog(list, -8, "chicken_drumstick_raw");
        }
        if (containsAny(q, "tavuk pirzola", "chicken cutlet", "pirzola")) {
            addCatalog(list, -9, "chicken_cutlet_raw");
            addCatalog(list, -10, "lamb_chop_raw");
        }
        if (containsAny(q, "ground beef", "kiyma", "kıyma")) {
            addCatalog(list, -80, "ground_beef_7");
            addCatalog(list, -81, "ground_beef_20");
        }
        if (containsAny(q, "beef", "steak", "et", "kontrafile", "antrikot", "bonfile")) {
            addCatalog(list, -90, "beef_sirloin_raw");
            addCatalog(list, -91, "beef_tenderloin_raw");
            addCatalog(list, -92, "beef_ribeye_raw");
            addCatalog(list, -93, "ground_beef_7");
            addCatalog(list, -94, "ground_beef_20");
        }
        if (containsAny(q, "fish", "balik", "balık", "salmon", "somon", "tuna",
                "ton baligi", "ton balığı", "levrek", "cipura", "çipura", "uskumru", "sardalya")) {
            addCatalog(list, -100, "salmon_raw");
            addCatalog(list, -101, "tuna_water");
            addCatalog(list, -102, "sea_bass_raw");
            addCatalog(list, -103, "sea_bream_raw");
            addCatalog(list, -104, "mackerel_raw");
            addCatalog(list, -105, "sardines_raw");
            addCatalog(list, -106, "cod_raw");
        }

        if (containsAny(q, "egg", "yumurta")) {
            addCatalog(list, -20, "egg_whole_raw");
            addCatalog(list, -21, "egg_white_raw");
            addCatalog(list, -22, "egg_whole_boiled");
        }
        if (containsAny(q, "milk", "sut", "süt")) {
            addCatalog(list, -30, "milk_whole");
            addCatalog(list, -31, "milk_reduced_2");
            addCatalog(list, -32, "milk_lowfat_1");
            addCatalog(list, -33, "milk_nonfat");
        }
        if (containsAny(q, "cheese", "peynir", "kasar", "kaşar", "feta", "beyaz peynir")) {
            addCatalog(list, -40, "white_cheese_feta");
            addCatalog(list, -41, "kashar_cheese");
            addCatalog(list, -42, "cheddar_cheese");
            addCatalog(list, -43, "cottage_cheese_2");
        }
        if (containsAny(q, "yogurt", "yoğurt")) {
            addCatalog(list, -50, "greek_yogurt_0");
            addCatalog(list, -51, "yogurt_plain_whole");
        }

        if (containsAny(q, "olive oil", "zeytinyagi", "zeytinyağı")) {
            addCatalog(list, -60, "olive_oil");
        } else if (containsAny(q, "olive", "olives", "zeytin")) {
            addCatalog(list, -61, "green_olives");
            addCatalog(list, -62, "black_olives");
        }

        if (containsAny(q, "apple", "elma")) {
            addCatalog(list, -300, "apple_raw");
        }
        if (containsAny(q, "orange", "portakal")) {
            addCatalog(list, -301, "orange_raw");
        }
        if (containsAny(q, "strawberry", "strawberries", "cilek", "çilek")) {
            addCatalog(list, -302, "strawberry_raw");
        }
        if (containsAny(q, "watermelon", "karpuz")) {
            addCatalog(list, -303, "watermelon_raw");
        }
        if (containsAny(q, "grape", "grapes", "uzum", "üzüm")) {
            addCatalog(list, -304, "grape_raw");
        }
        if (containsAny(q, "peach", "seftali", "şeftali")) {
            addCatalog(list, -305, "peach_raw");
        }
        if (containsAny(q, "pear", "armut")) {
            addCatalog(list, -306, "pear_raw");
        }
        if (containsAny(q, "pineapple", "ananas")) {
            addCatalog(list, -307, "pineapple_raw");
        }
        if (containsAny(q, "mango")) {
            addCatalog(list, -308, "mango_raw");
        }
        if (containsAny(q, "kiwi")) {
            addCatalog(list, -309, "kiwi_raw");
        }
        if (containsAny(q, "cherry", "cherries", "kiraz")) {
            addCatalog(list, -310, "cherry_raw");
        }
        if (containsAny(q, "blueberry", "blueberries", "yaban mersini")) {
            addCatalog(list, -311, "blueberry_raw");
        }
        if (containsAny(q, "raspberry", "raspberries", "ahududu")) {
            addCatalog(list, -312, "raspberry_raw");
        }
        if (containsAny(q, "apricot", "kayisi", "kayısı")) {
            addCatalog(list, -313, "apricot_raw");
        }
        if (containsAny(q, "plum", "erik")) {
            addCatalog(list, -314, "plum_raw");
        }
        if (containsAny(q, "lemon", "limon")) {
            addCatalog(list, -315, "lemon_raw");
        }
        if (containsAny(q, "mandarin", "tangerine", "mandalina")) {
            addCatalog(list, -316, "mandarin_raw");
        }
        if (containsAny(q, "avocado", "avokado")) {
            addCatalog(list, -317, "avocado_raw");
        }
        if (containsAny(q, "fig", "figs", "incir")) {
            addCatalog(list, -318, "fig_raw");
        }
        if (containsAny(q, "pomegranate", "nar")) {
            addCatalog(list, -319, "pomegranate_raw");
        }
        if (containsAny(q, "banana", "muz")) {
            addCatalog(list, -190, "banana");
        }

        if (containsAny(q, "tomato", "domates")) {
            addCatalog(list, -70, "tomato_raw");
        }
        if (containsAny(q, "cucumber", "salatalik", "salatalık")) {
            addCatalog(list, -71, "cucumber_raw");
        }
        if (containsAny(q, "carrot", "havuc", "havuç")) {
            addCatalog(list, -400, "carrot_raw");
        }
        if (containsAny(q, "broccoli", "brokoli")) {
            addCatalog(list, -401, "broccoli_raw");
        }
        if (containsAny(q, "spinach", "ispanak", "ıspanak")) {
            addCatalog(list, -402, "spinach_raw");
        }
        if (containsAny(q, "lettuce", "marul")) {
            addCatalog(list, -403, "lettuce_raw");
        }
        if (containsAny(q, "onion", "sogan", "soğan")) {
            addCatalog(list, -404, "onion_raw");
        }
        if (containsAny(q, "garlic", "sarimsak", "sarımsak")) {
            addCatalog(list, -405, "garlic_raw");
        }
        if (containsAny(q, "pepper", "biber")) {
            addCatalog(list, -406, "pepper_green_raw");
            addCatalog(list, -407, "pepper_red_raw");
        }
        if (containsAny(q, "cauliflower", "karnabahar")) {
            addCatalog(list, -408, "cauliflower_raw");
        }
        if (containsAny(q, "cabbage", "lahana")) {
            addCatalog(list, -409, "cabbage_raw");
        }
        if (containsAny(q, "eggplant", "patlican", "patlıcan")) {
            addCatalog(list, -410, "eggplant_raw");
        }
        if (containsAny(q, "zucchini", "kabak")) {
            addCatalog(list, -411, "zucchini_raw");
        }
        if (containsAny(q, "mushroom", "mushrooms", "mantar")) {
            addCatalog(list, -412, "mushroom_raw");
        }
        if (containsAny(q, "corn", "misir", "mısır")) {
            addCatalog(list, -413, "corn_raw");
        }

        if (containsAny(q, "rice", "pirinc", "pirinç", "pilav")) {
            addCatalog(list, -110, "brown_rice_raw");
            addCatalog(list, -111, "white_rice_raw");
            addCatalog(list, -112, "white_rice_cooked");
            addCatalog(list, -113, "brown_rice_cooked");
        }
        if (containsAny(q, "oat", "oats", "yulaf")) {
            addCatalog(list, -120, "oats_raw");
        }
        if (containsAny(q, "pasta", "makarna")) {
            addCatalog(list, -130, "pasta_raw");
            addCatalog(list, -131, "pasta_cooked");
        }
        if (containsAny(q, "bulgur")) {
            addCatalog(list, -132, "bulgur_cooked");
        }
        if (containsAny(q, "potato", "patates")) {
            addCatalog(list, -140, "potato_raw");
            addCatalog(list, -141, "potato_boiled");
            addCatalog(list, -142, "sweet_potato_raw");
            addCatalog(list, -143, "sweet_potato_cooked");
        }
        if (containsAny(q, "chickpea", "chickpeas", "nohut")) {
            addCatalog(list, -150, "chickpeas_cooked");
        }
        if (containsAny(q, "beans", "bean", "kuru fasulye", "fasulye")) {
            addCatalog(list, -160, "white_beans_cooked");
        }
        if (containsAny(q, "lentil", "lentils", "mercimek")) {
            addCatalog(list, -170, "lentils_cooked");
            addCatalog(list, -171, "red_lentils_dry");
        }
        if (containsAny(q, "bread", "ekmek")) {
            addCatalog(list, -180, "white_bread");
            addCatalog(list, -181, "whole_wheat_bread");
        }
        if (containsAny(q, "almond", "almonds", "badem")) {
            addCatalog(list, -200, "almonds_raw");
        }
        if (containsAny(q, "walnut", "walnuts", "ceviz")) {
            addCatalog(list, -210, "walnuts_raw");
        }
        if (containsAny(q, "peanut butter", "fistik ezmesi", "fıstık ezmesi")) {
            addCatalog(list, -220, "peanut_butter");
        }
    }

    private static void addCatalog(List<UsdaFood> list, long id, String foodId) {
        UsdaFood food = UsdaFood.fromCatalog(id, foodId);

        if (food != null && !isDuplicate(food, list)) {
            list.add(food);
        }
    }

    private static List<UsdaFood> cleanAndSortUsdaResults(List<UsdaFood> rawFoods, String query) {
        List<ScoredFood> scoredFoods = new ArrayList<>();

        if (rawFoods == null) return new ArrayList<>();

        for (UsdaFood food : rawFoods) {
            int score = scoreFood(food, query);

            if (score > 0) {
                scoredFoods.add(new ScoredFood(food, score));
            }
        }

        Collections.sort(scoredFoods, new Comparator<ScoredFood>() {
            @Override
            public int compare(ScoredFood a, ScoredFood b) {
                return Integer.compare(b.score, a.score);
            }
        });

        List<UsdaFood> result = new ArrayList<>();

        for (ScoredFood scored : scoredFoods) {
            if (result.size() >= 12) break;
            result.add(scored.food);
        }

        return result;
    }

    private static int scoreFood(UsdaFood food, String query) {
        if (food == null || food.description == null) return -1;

        String desc = normalize(food.description);
        String q = normalize(query);

        if (hasInvalidMacros(food)) return -1;
        if (isBadResult(desc, q)) return -1;
        if (!passesQuerySpecificRules(desc, q)) return -1;

        String[] tokens = q.split("\\s+");

        int matchedTokens = 0;

        for (String token : tokens) {
            if (token.length() < 2) continue;

            if (desc.contains(token)) {
                matchedTokens++;
            }
        }

        if (matchedTokens == 0) return -1;

        int score = matchedTokens * 25;

        if (desc.equals(q)) score += 150;
        if (desc.contains(q)) score += 80;
        if (desc.startsWith(q)) score += 60;

        if (food.dataType != null) {
            String type = normalize(food.dataType);

            if (type.contains("foundation")) score += 35;
            if (type.contains("sr legacy")) score += 30;
            if (type.contains("survey")) score -= 20;
            if (type.contains("branded")) score -= 150;
        }

        if (desc.contains("raw")) score += 70;
        if (desc.contains("uncooked")) score += 50;
        if (desc.contains("unprepared")) score += 45;
        if (desc.contains("plain")) score += 35;
        if (desc.contains("whole")) score += 20;
        if (desc.contains("boiled")) score += 25;
        if (desc.contains("cooked")) score += 15;
        if (desc.contains("skinless")) score += 25;
        if (desc.contains("boneless")) score += 20;
        if (desc.contains("fresh")) score += 30;
        if (desc.contains("with skin")) score += 20;

        score -= multiIngredientPenalty(desc);

        return score;
    }

    private static boolean passesQuerySpecificRules(String desc, String q) {
        if (containsAny(q, "chicken breast", "tavuk gogsu")) {
            return desc.contains("chicken") && desc.contains("breast");
        }
        if (containsAny(q, "egg", "yumurta")) {
            return desc.contains("egg");
        }
        if (containsAny(q, "milk", "sut")) {
            return desc.contains("milk");
        }
        if (containsAny(q, "olive oil", "zeytinyagi")) {
            return desc.contains("olive") && desc.contains("oil");
        }
        if (containsAny(q, "olive", "olives", "zeytin")) {
            return desc.contains("olive") || desc.contains("olives");
        }
        if (containsAny(q, "cheese", "peynir", "kasar")) {
            return desc.contains("cheese") || desc.contains("feta") || desc.contains("cheddar") || desc.contains("cottage");
        }
        if (containsAny(q, "tomato", "domates")) {
            return desc.contains("tomato");
        }
        if (containsAny(q, "cucumber", "salatalik")) {
            return desc.contains("cucumber");
        }
        if (containsAny(q, "ground beef", "kiyma")) {
            return desc.contains("beef") && (desc.contains("ground") || desc.contains("minced"));
        }
        if (containsAny(q, "chickpea", "nohut")) {
            return desc.contains("chickpea") || desc.contains("chickpeas");
        }
        if (containsAny(q, "lentil", "mercimek")) {
            return desc.contains("lentil") || desc.contains("lentils");
        }
        if (containsAny(q, "beans", "fasulye")) {
            return desc.contains("bean") || desc.contains("beans");
        }

        if (containsAny(q, "apple", "elma")) {
            return desc.contains("apple") || desc.contains("apples");
        }
        if (containsAny(q, "orange", "portakal")) {
            return desc.contains("orange");
        }
        if (containsAny(q, "strawberry", "cilek")) {
            return desc.contains("strawberr");
        }
        if (containsAny(q, "watermelon", "karpuz")) {
            return desc.contains("watermelon");
        }
        if (containsAny(q, "grape", "uzum")) {
            return desc.contains("grape");
        }
        if (containsAny(q, "peach", "seftali")) {
            return desc.contains("peach");
        }
        if (containsAny(q, "pear", "armut")) {
            return desc.contains("pear");
        }
        if (containsAny(q, "pineapple", "ananas")) {
            return desc.contains("pineapple");
        }
        if (containsAny(q, "mango")) {
            return desc.contains("mango");
        }
        if (containsAny(q, "kiwi")) {
            return desc.contains("kiwi");
        }
        if (containsAny(q, "cherry", "kiraz")) {
            return desc.contains("cherr");
        }
        if (containsAny(q, "blueberry")) {
            return desc.contains("blueberr");
        }
        if (containsAny(q, "raspberry", "ahududu")) {
            return desc.contains("raspberr");
        }
        if (containsAny(q, "apricot", "kayisi")) {
            return desc.contains("apricot");
        }
        if (containsAny(q, "plum", "erik")) {
            return desc.contains("plum");
        }
        if (containsAny(q, "lemon", "limon")) {
            return desc.contains("lemon");
        }
        if (containsAny(q, "avocado", "avokado")) {
            return desc.contains("avocado");
        }
        if (containsAny(q, "fig", "incir")) {
            return desc.contains("fig");
        }
        if (containsAny(q, "pomegranate", "nar")) {
            return desc.contains("pomegranate");
        }
        if (containsAny(q, "banana", "muz")) {
            return desc.contains("banana");
        }

        if (containsAny(q, "carrot", "havuc")) {
            return desc.contains("carrot");
        }
        if (containsAny(q, "broccoli", "brokoli")) {
            return desc.contains("broccoli");
        }
        if (containsAny(q, "spinach", "ispanak")) {
            return desc.contains("spinach");
        }
        if (containsAny(q, "lettuce", "marul")) {
            return desc.contains("lettuce");
        }
        if (containsAny(q, "onion", "sogan")) {
            return desc.contains("onion");
        }
        if (containsAny(q, "garlic", "sarimsak")) {
            return desc.contains("garlic");
        }
        if (containsAny(q, "pepper", "biber")) {
            return desc.contains("pepper");
        }
        if (containsAny(q, "cauliflower", "karnabahar")) {
            return desc.contains("cauliflower");
        }
        if (containsAny(q, "cabbage", "lahana")) {
            return desc.contains("cabbage");
        }
        if (containsAny(q, "eggplant", "patlican")) {
            return desc.contains("eggplant");
        }
        if (containsAny(q, "zucchini", "kabak")) {
            return desc.contains("zucchini") || desc.contains("squash");
        }
        if (containsAny(q, "mushroom", "mantar")) {
            return desc.contains("mushroom");
        }
        if (containsAny(q, "corn", "misir")) {
            return desc.contains("corn");
        }

        return true;
    }

    private static boolean isBadResult(String desc, String q) {
        String[] alwaysBadWords = {
                "breaded", "battered", "nugget", "nuggets", "tender", "tenders",
                "sandwich", "soup", "salad dressing", "restaurant", "fast foods",
                "babyfood", "infant", "honey glazed", "bbq", "barbecue", "mesquite",
                "prepackaged", "frozen meal", "casserole", "pizza", "burger",
                "patty", "patties", "sausage", "gravy", "with sauce", "stuffed",
                "filled", "dessert", "candy", "cake", "cookie", "cookies", "pie",
                "ice cream", "wafer", "cereal bar", "energy bar", "protein bar",
                "candied", "sweetened", "syrup", "jam", "jelly", "preserve",
                "fruit roll", "fruit snack", "fruit leather", "yogurt covered",
                "chocolate covered", "tart", "turnover", "strudel", "muffin",
                "danish", "donut", "doughnut", "pastry", "compote", "sauce",
                "frosting", "topping", "filling", "flavored beverage", "drink mix",
                "beverage", "cocktail", "smoothie", "punch",
                "juice", "nectar"
        };

        for (String bad : alwaysBadWords) {
            if (desc.contains(bad)) return true;
        }

        if (containsAny(q, "milk", "sut")) {
            String[] milkBad = {
                    "chocolate", "cereal", "bar", "shake", "shakes", "frozen",
                    "condensed", "sweetened", "dry", "dried", "powder", "malted",
                    "flavored", "formula", "substitute"
            };
            for (String bad : milkBad) {
                if (desc.contains(bad)) return true;
            }
        }

        if (containsAny(q, "olive", "olives", "zeytin") && !containsAny(q, "olive oil", "zeytinyagi")) {
            String[] oliveBad = {
                    "loaf", "pork", "chicken", "pasta", "garden", "parmigiana",
                    "muffin", "bread", "mayonnaise", "mayo", "oil", "spread",
                    "dip", "tapenade", "sandwich", "sauce"
            };
            for (String bad : oliveBad) {
                if (desc.contains(bad)) return true;
            }
        }

        if (containsAny(q, "cheese", "peynir", "kasar")) {
            String[] cheeseBad = {
                    "sauce", "dip", "spread", "cracker", "snack", "pizza",
                    "sandwich", "burger", "macaroni", "cream cheese frosting"
            };
            for (String bad : cheeseBad) {
                if (desc.contains(bad)) return true;
            }
        }

        if (containsAny(q, "egg", "yumurta")) {
            String[] eggBad = {
                    "substitute", "nog", "omelet with", "sandwich", "mcmuffin",
                    "roll", "salad", "custard"
            };
            for (String bad : eggBad) {
                if (desc.contains(bad)) return true;
            }
        }

        return false;
    }

    private static int multiIngredientPenalty(String desc) {
        int penalty = 0;

        String[] weakBadWords = {
                "with", "and", "or", "prepared", "commercially prepared",
                "ready-to-eat", "mix", "recipe", "flavor", "flavored",
                "seasoned", "deli", "sliced"
        };

        for (String word : weakBadWords) {
            if (desc.contains(word)) {
                penalty += 25;
            }
        }

        int commaCount = 0;

        for (int i = 0; i < desc.length(); i++) {
            if (desc.charAt(i) == ',') commaCount++;
        }

        if (commaCount >= 4) penalty += 20;

        return penalty;
    }

    private static boolean hasInvalidMacros(UsdaFood food) {
        return food.getCalories() <= 0
                && food.getProtein() <= 0
                && food.getCarbs() <= 0
                && food.getFat() <= 0;
    }

    private static boolean isDuplicate(UsdaFood food, List<UsdaFood> list) {
        if (food == null || food.description == null) return true;

        String newName = normalizeName(food.description);

        for (UsdaFood existing : list) {
            if (existing.description == null) continue;

            String existingName = normalizeName(existing.description);

            if (existingName.equals(newName)) {
                return true;
            }
        }

        return false;
    }

    private static String normalizeName(String name) {
        return normalize(name)
                .replace(",", "")
                .replace("-", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static boolean containsAny(String text, String... values) {
        for (String v : values) {
            if (text.contains(normalize(v))) return true;
        }
        return false;
    }

    private static String normalize(String text) {
        if (text == null) return "";

        return text.toLowerCase(Locale.US)
                .replace("ı", "i")
                .replace("ğ", "g")
                .replace("ü", "u")
                .replace("ş", "s")
                .replace("ö", "o")
                .replace("ç", "c")
                .trim();
    }
}