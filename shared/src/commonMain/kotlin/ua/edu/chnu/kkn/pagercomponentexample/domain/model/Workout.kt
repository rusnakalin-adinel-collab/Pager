package ua.edu.chnu.kkn.pagercomponentexample.domain.model

enum class WorkoutCategory(
    val labelUa: String,
    val labelEn: String
) {
    HIIT("HIIT", "HIIT"),
    STRENGTH("Силове", "Strength"),
    CARDIO("Кардіо", "Cardio"),
    SWIMMING("Басейн", "Swimming"),
    YOGA("Йога", "Yoga"),
    CROSSFIT("Кросфіт", "CrossFit"),
    RECOVERY("Відновлення", "Recovery")
}

data class Workout(
    val id: String,
    val titleUa: String,
    val titleEn: String,
    val category: WorkoutCategory,
    val trainerName: String,
    val durationMinutes: Int,
    val calories: Int,
    val targetBpmZone: String,
    val hall: String,
    val startTime: String,
    val difficultyUa: String,
    val difficultyEn: String,
    val spotsLeft: Int,
    val maxSpots: Int,
    val descriptionUa: String,
    val descriptionEn: String,
    val equipmentUa: String,
    val equipmentEn: String
)

data class WorkoutPage(
    val items: List<Workout>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val hasMore: Boolean
)
