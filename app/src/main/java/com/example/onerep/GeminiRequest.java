package com.example.onerep;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class GeminiRequest {

    @SerializedName("contents")
    public List<Content> contents;

    @SerializedName("generationConfig")
    public GenerationConfig generationConfig;

    public static GeminiRequest fromPrompt(String prompt) {
        GeminiRequest req = new GeminiRequest();
        req.contents = new ArrayList<>();

        Content content = new Content();
        content.parts = new ArrayList<>();

        Part part = new Part();
        part.text = prompt;
        content.parts.add(part);

        req.contents.add(content);

        req.generationConfig = new GenerationConfig();
        req.generationConfig.temperature = 0.2;
        req.generationConfig.responseMimeType = "application/json";

        return req;
    }

    public static class Content {
        @SerializedName("parts")
        public List<Part> parts;
    }

    public static class Part {
        @SerializedName("text")
        public String text;
    }

    public static class GenerationConfig {
        @SerializedName("temperature")
        public double temperature;

        @SerializedName("responseMimeType")
        public String responseMimeType;
    }
}