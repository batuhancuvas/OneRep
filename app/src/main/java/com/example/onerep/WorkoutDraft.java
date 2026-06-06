package com.example.onerep;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorkoutDraft {

    private static WorkoutDraft instance;

    public String programName = "";
    public Map<String, List<DayExercise>> days = new LinkedHashMap<>();

    public static final String[] DAY_ORDER = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    private WorkoutDraft() {
        for (String day : DAY_ORDER) {
            days.put(day, new ArrayList<>());
        }
    }

    public static WorkoutDraft getInstance() {
        if (instance == null) instance = new WorkoutDraft();
        return instance;
    }

    public static void reset() {
        instance = new WorkoutDraft();
    }

    @SuppressWarnings("unchecked")
    public static void loadFromFirestore(String name, Object daysObj) {
        reset();
        WorkoutDraft draft = getInstance();
        draft.programName = name != null ? name : "";

        if (!(daysObj instanceof List)) return;
        List<Map<String, Object>> firestoreDays = (List<Map<String, Object>>) daysObj;

        for (Map<String, Object> day : firestoreDays) {
            Object dayNameObj = day.get("name");
            if (dayNameObj == null) continue;
            String dayName = dayNameObj.toString();

            if (!draft.days.containsKey(dayName)) continue;

            Object exObj = day.get("exercises");
            if (!(exObj instanceof List)) continue;
            List<Map<String, Object>> exList = (List<Map<String, Object>>) exObj;

            List<DayExercise> targetList = draft.days.get(dayName);
            for (Map<String, Object> ex : exList) {
                Object nm = ex.get("name");
                Object setsObj = ex.get("sets");
                Object repsObj = ex.get("reps");

                String exName = nm != null ? nm.toString() : "";
                int sets = setsObj instanceof Number ? ((Number) setsObj).intValue() : 0;
                String reps = repsObj != null ? repsObj.toString() : "";

                targetList.add(new DayExercise(exName, sets, reps));
            }
        }
    }

    public static class DayExercise {
        public String name;
        public int sets;
        public String reps;

        public DayExercise() {}

        public DayExercise(String name, int sets, String reps) {
            this.name = name;
            this.sets = sets;
            this.reps = reps;
        }
    }
}