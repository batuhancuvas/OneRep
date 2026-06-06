package com.example.onerep;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface UsdaApiService {

    @GET("foods/search")
    Call<UsdaSearchResponse> searchFoods(
            @Query("query") String query,
            @Query("dataType") String dataType,
            @Query("pageSize") int pageSize,
            @Query("api_key") String apiKey
    );
}