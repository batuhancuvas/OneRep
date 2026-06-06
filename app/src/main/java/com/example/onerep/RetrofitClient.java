package com.example.onerep;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static final String USDA_API_KEY = "YOUR_USDA_API_KEY_HERE";
    private static Retrofit usdaRetrofit = null;

    public static final String GEMINI_API_KEY = "YOUR_GEMINI_API_KEY_HERE";
    private static Retrofit geminiRetrofit = null;

    public static final String RAPIDAPI_KEY = "YOUR_RAPIDAPI_KEY_HERE";
    public static final String RAPIDAPI_HOST = "exercisedb.p.rapidapi.com";
    private static Retrofit exerciseDbRetrofit = null;

    public static Retrofit getUsdaClient() {
        if (usdaRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            usdaRetrofit = new Retrofit.Builder()
                    .baseUrl("https://api.nal.usda.gov/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return usdaRetrofit;
    }

    public static Retrofit getGeminiClient() {
        if (geminiRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            geminiRetrofit = new Retrofit.Builder()
                    .baseUrl("https://generativelanguage.googleapis.com/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return geminiRetrofit;
    }

    public static Retrofit getExerciseDbClient() {
        if (exerciseDbRetrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            exerciseDbRetrofit = new Retrofit.Builder()
                    .baseUrl("https://exercisedb.p.rapidapi.com/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return exerciseDbRetrofit;
    }
}