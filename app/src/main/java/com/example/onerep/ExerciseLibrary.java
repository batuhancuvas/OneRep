package com.example.onerep;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExerciseLibrary {

    public static final LinkedHashMap<String, List<String>> EXERCISES = new LinkedHashMap<String, List<String>>() {{
        put("Chest", Arrays.asList(
                "Barbell Bench Press",
                "Dumbbell Bench Press",
                "Incline Barbell Bench Press",
                "Incline Dumbbell Press",
                "Decline Barbell Bench Press",
                "Decline Dumbbell Press",
                "Chest Dip",
                "Push-up",
                "Knee Push-up",
                "Decline Push-up",
                "Incline Push-up",
                "Dumbbell Fly",
                "Incline Dumbbell Fly",
                "Cable Crossover",
                "Low Cable Crossover",
                "Pec Deck Fly",
                "Machine Chest Press",
                "Smith Machine Bench Press",
                "Dumbbell Pullover"
        ));

        put("Back", Arrays.asList(
                "Pull-up",
                "Chin-up",
                "Lat Pulldown",
                "Close Grip Lat Pulldown",
                "Seated Cable Row",
                "Barbell Row",
                "Dumbbell Row",
                "T-Bar Row",
                "Machine Row",
                "Chest Supported Row",
                "Inverted Row",
                "Deadlift",
                "Rack Pull",
                "Straight Arm Pulldown",
                "Face Pull",
                "Cable Pullover",
                "Hyperextension",
                "Superman",
                "Meadows Row",
                "Single Arm Cable Row"
        ));

        put("Legs", Arrays.asList(
                "Barbell Squat",
                "Front Squat",
                "Goblet Squat",
                "Leg Press",
                "Hack Squat",
                "Smith Machine Squat",
                "Romanian Deadlift",
                "Deadlift",
                "Sumo Deadlift",
                "Walking Lunge",
                "Reverse Lunge",
                "Bulgarian Split Squat",
                "Step-up",
                "Leg Extension",
                "Lying Leg Curl",
                "Seated Leg Curl",
                "Standing Leg Curl",
                "Hip Thrust",
                "Glute Bridge",
                "Cable Kickback",
                "Hip Abduction Machine",
                "Hip Adduction Machine",
                "Standing Calf Raise",
                "Seated Calf Raise",
                "Donkey Calf Raise"
        ));

        put("Shoulders", Arrays.asList(
                "Overhead Press",
                "Barbell Shoulder Press",
                "Dumbbell Shoulder Press",
                "Arnold Press",
                "Machine Shoulder Press",
                "Lateral Raise",
                "Cable Lateral Raise",
                "Front Raise",
                "Rear Delt Fly",
                "Reverse Pec Deck Fly",
                "Face Pull",
                "Upright Row",
                "Shrug",
                "Dumbbell Shrug",
                "Barbell Shrug",
                "Landmine Press",
                "Push Press",
                "Pike Push-up"
        ));

        put("Arms", Arrays.asList(
                "Barbell Curl",
                "Dumbbell Curl",
                "Hammer Curl",
                "Incline Dumbbell Curl",
                "Preacher Curl",
                "Cable Curl",
                "Concentration Curl",
                "EZ Bar Curl",
                "Spider Curl",
                "Reverse Curl",
                "Triceps Pushdown",
                "Rope Triceps Pushdown",
                "Overhead Triceps Extension",
                "Dumbbell Overhead Triceps Extension",
                "Skull Crusher",
                "Close Grip Bench Press",
                "Triceps Dip",
                "Bench Dip",
                "Cable Overhead Triceps Extension",
                "Kickback",
                "Wrist Curl",
                "Reverse Wrist Curl",
                "Farmer's Walk"
        ));

        put("Core", Arrays.asList(
                "Crunch",
                "Sit-up",
                "Plank",
                "Side Plank",
                "Reverse Crunch",
                "Leg Raise",
                "Hanging Leg Raise",
                "Knee Raise",
                "Mountain Climber",
                "Russian Twist",
                "Bicycle Crunch",
                "Dead Bug",
                "Bird Dog",
                "Ab Wheel Rollout",
                "Cable Crunch",
                "Woodchopper",
                "V-up",
                "Flutter Kick",
                "Hollow Body Hold",
                "Toe Touch",
                "Dragon Flag",
                "Pallof Press",
                "Superman Hold",
                "Back Extension"
        ));
    }};

    public static final Map<String, String> SEARCH_OVERRIDES = new HashMap<String, String>() {{
        put("Incline Barbell Bench Press", "barbell incline bench press");
        put("Incline Dumbbell Press", "dumbbell incline bench press");
        put("Decline Barbell Bench Press", "barbell decline bench press");
        put("Decline Dumbbell Press", "dumbbell decline bench press");
        put("Knee Push-up", "kneeling push-up");
        put("Decline Push-up", "decline push-up");
        put("Incline Dumbbell Fly", "dumbbell incline fly");
        put("Cable Crossover", "cable upper chest crossovers");
        put("Low Cable Crossover", "cable standing up straight crossovers");
        put("Pec Deck Fly", "machine inner chest press");
        put("Machine Chest Press", "lever incline chest press");
        put("Smith Machine Bench Press", "smith bench press");

        put("Chin-up", "chin-up");
        put("Close Grip Lat Pulldown", "close grip chin-up");
        put("Seated Cable Row", "cable seated row");
        put("Barbell Row", "barbell pendlay row");
        put("Dumbbell Row", "dumbbell palm rotational bent over row");
        put("Machine Row", "lever seated row");
        put("Chest Supported Row", "lever t bar row");
        put("Face Pull", "cable rope crossover seated row");
        put("Cable Pullover", "lever pullover");
        put("Meadows Row", "lever one arm bent over row");
        put("Single Arm Cable Row", "cable one arm pulldown");

        put("Smith Machine Squat", "smith squat");
        put("Reverse Lunge", "dumbbell rear lunge");
        put("Bulgarian Split Squat", "smith single leg split squat");
        put("Standing Leg Curl", "standing single leg curl");
        put("Hip Abduction Machine", "lever seated hip abduction");

        put("Barbell Shoulder Press", "barbell standing military press");
        put("Dumbbell Shoulder Press", "dumbbell seated shoulder press");
        put("Machine Shoulder Press", "lever shoulder press");
        put("Rear Delt Fly", "dumbbell rear delt raise");
        put("Reverse Pec Deck Fly", "lever seated reverse fly");
        put("Landmine Press", "barbell standing close grip military press");

        put("Dumbbell Curl", "dumbbell biceps curl");
        put("Incline Dumbbell Curl", "dumbbell incline biceps curl");
        put("EZ Bar Curl", "ez barbell curl");
        put("Rope Triceps Pushdown", "cable rope high pulley overhead tricep extension");
        put("Dumbbell Overhead Triceps Extension", "dumbbell seated triceps extension");

        put("Bird Dog", "kneeling plank tap shoulder (male)");
        put("Ab Wheel Rollout", "wheel rollout");
        put("Cable Crunch", "cable standing crunch (with rope attachment)");
        put("Woodchopper", "cable seated twist");
        put("V-up", "band v-up");
        put("Hollow Body Hold", "l-sit on floor");
        put("Dragon Flag", "flag");
        put("Superman Hold", "back extension on exercise ball");
    }};
}