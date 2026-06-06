# OneRep

An Android mobile application that combines workout planning, nutrition tracking, TDEE calculation, body fat percentage calculation, and personal record (PR) management modules in a single platform.

Developed as part of the Senior Design Project at the Department of Computer Engineering, Muğla Sıtkı Koçman University.

**Developer:** Batuhan ÇUVAŞ  
**Supervisor:** Dr. Özgür KILIÇ

---

## Setup Note

In order to run the project, the following API keys must be defined in the file `app/src/main/java/com/example/onerep/RetrofitClient.java`:

- USDA FoodData Central API
- Google Gemini API
- RapidAPI ExerciseDB

For security reasons, the API keys are not shared in this repository. You can obtain your own keys from the relevant services and replace the placeholder values in the `RetrofitClient.java` file.

Additionally, the `app/google-services.json` file must be downloaded from your own Firebase project and added to the project for the Firebase connection to work.
