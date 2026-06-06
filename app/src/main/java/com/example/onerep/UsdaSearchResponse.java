package com.example.onerep;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UsdaSearchResponse {

    @SerializedName("totalHits")
    public int totalHits;

    @SerializedName("foods")
    public List<UsdaFood> foods;
}