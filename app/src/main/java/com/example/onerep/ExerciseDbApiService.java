package com.example.onerep;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ExerciseDbApiService {

    @GET("exercises/bodyPart/{bodyPart}")
    Call<List<Exercise>> getExercisesByBodyPart(
            @Header("x-rapidapi-key") String apiKey,
            @Header("x-rapidapi-host") String apiHost,
            @Path("bodyPart") String bodyPart,
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    @GET("exercises/name/{name}")
    Call<List<Exercise>> searchExercisesByName(
            @Header("x-rapidapi-key") String apiKey,
            @Header("x-rapidapi-host") String apiHost,
            @Path("name") String name,
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    @GET("image")
    Call<okhttp3.ResponseBody> getExerciseImage(
            @Header("x-rapidapi-key") String apiKey,
            @Header("x-rapidapi-host") String apiHost,
            @Query("exerciseId") String exerciseId,
            @Query("resolution") String resolution
    );
}