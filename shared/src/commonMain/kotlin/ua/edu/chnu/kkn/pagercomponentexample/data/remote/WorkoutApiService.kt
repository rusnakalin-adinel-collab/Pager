package ua.edu.chnu.kkn.pagercomponentexample.data.remote

import kotlinx.coroutines.delay

data class WorkoutDto(
    val id: String,
    val titleUa: String,
    val titleEn: String,
    val categoryCode: String,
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

data class WorkoutPageDto(
    val items: List<WorkoutDto>,
    val page: Int,
    val size: Int,
    val totalCount: Int,
    val hasMore: Boolean
)

interface WorkoutApiService {
    suspend fun getWorkouts(page: Int, size: Int): WorkoutPageDto
}

class FakeWorkoutApiService : WorkoutApiService {

    private val allWorkouts: List<WorkoutDto> = buildCatalog()

    override suspend fun getWorkouts(page: Int, size: Int): WorkoutPageDto {
        require(page >= 1) { "Page must be >= 1" }
        require(size > 0) { "Page size must be > 0" }

        delay(450L)

        val offset = (page - 1) * size
        if (offset >= allWorkouts.size) {
            return WorkoutPageDto(
                items = emptyList(),
                page = page,
                size = size,
                totalCount = allWorkouts.size,
                hasMore = false
            )
        }

        val endIndex = minOf(offset + size, allWorkouts.size)
        val slice = allWorkouts.subList(offset, endIndex)

        return WorkoutPageDto(
            items = slice,
            page = page,
            size = size,
            totalCount = allWorkouts.size,
            hasMore = endIndex < allWorkouts.size
        )
    }

    private fun buildCatalog(): List<WorkoutDto> {
        val templates = listOf(
            WorkoutTemplate(
                titleUa = "Імпульсний HIIT Спринт",
                titleEn = "Pulse HIIT Sprint",
                categoryCode = "HIIT",
                trainer = "Алекс Коваленко",
                duration = 45,
                calories = 580,
                bpm = "155–175 BPM",
                hall = "ZONA A • STUDIO 1",
                difficultyUa = "Високий",
                difficultyEn = "High",
                descUa = "Інтенсивні інтервали 40/20 для максимального спалювання калорій та розвитку анаеробної витривалості під живим контролем пульсу.",
                descEn = "High-intensity 40/20 intervals designed for peak calorie burn and anaerobic endurance with live heart rate telemetry.",
                equipUa = "Смарт-датчик пульсу, гантелі, бокс-тумба",
                equipEn = "HR chest strap, dumbbells, plyo box"
            ),
            WorkoutTemplate(
                titleUa = "Силовий Фундамент Full-Body",
                titleEn = "Strength Core Full-Body",
                categoryCode = "STRENGTH",
                trainer = "Максим Бойко",
                duration = 60,
                calories = 460,
                bpm = "125–145 BPM",
                hall = "ZONA B • IRON LAB",
                difficultyUa = "Середній",
                difficultyEn = "Intermediate",
                descUa = "Базові багатосуглобові вправи зі штангою та вільними вагами для прогресивного росту сили й стабілізації корпусу.",
                descEn = "Compound barbell and free-weight movements focused on progressive strength overload and core stability.",
                equipUa = "Штанга, олімпійські диски, гирі",
                equipEn = "Barbell, bumper plates, kettlebells"
            ),
            WorkoutTemplate(
                titleUa = "Кардіо Драйв на Доріжках",
                titleEn = "Cardio Treadmill Drive",
                categoryCode = "CARDIO",
                trainer = "Олена Савченко",
                duration = 50,
                calories = 540,
                bpm = "140–160 BPM",
                hall = "ZONA A • RUN DECK",
                difficultyUa = "Середній",
                difficultyEn = "Intermediate",
                descUa = "Темповий біг із зміною кута нахилу для укріплення серцево-судинної системи та підготовки до напівмарафону.",
                descEn = "Tempo incline running progression to boost cardiovascular capacity and aerobic threshold.",
                equipUa = "Бігова доріжка, пульсометр BLE",
                equipEn = "Treadmill, BLE heart rate sensor"
            ),
            WorkoutTemplate(
                titleUa = "Аква Протокол 25м",
                titleEn = "Aqua Protocol 25m",
                categoryCode = "SWIMMING",
                trainer = "Ігор Мельник",
                duration = 55,
                calories = 510,
                bpm = "130–150 BPM",
                hall = "ZONA C • POOL 25M",
                difficultyUa = "Середній",
                difficultyEn = "Intermediate",
                descUa = "Технічне плавання кролем та батерфляєм із інтервальними відрізками для розвитку дихання та м'язів спини.",
                descEn = "Technical freestyle and interval laps to improve breathing economy and posterior chain endurance.",
                equipUa = "Окуляри, дошка, колобашка",
                equipEn = "Goggles, kickboard, pull buoy"
            ),
            WorkoutTemplate(
                titleUa = "Атлетична Йога та Мобільність",
                titleEn = "Athletic Yoga & Mobility",
                categoryCode = "YOGA",
                trainer = "Софія Ткачук",
                duration = 50,
                calories = 240,
                bpm = "95–115 BPM",
                hall = "ZONA D • ZEN ROOM",
                difficultyUa = "Початковий",
                difficultyEn = "Beginner",
                descUa = "Динамічна розтяжка, баланс та дихальні практики для глибокого відновлення суглобів після важких тренувань.",
                descEn = "Dynamic stretching, balance flows, and breathwork to restore joint mobility after heavy training.",
                equipUa = "Килимок, блоки, ремінь для стретчингу",
                equipEn = "Yoga mat, blocks, mobility strap"
            ),
            WorkoutTemplate(
                titleUa = "Кросфіт WOD: Метаболічний Шторм",
                titleEn = "CrossFit WOD: Metabolic Storm",
                categoryCode = "CROSSFIT",
                trainer = "Дмитро Шевченко",
                duration = 60,
                calories = 670,
                bpm = "160–180 BPM",
                hall = "ZONA B • CROSS ARENA",
                difficultyUa = "Просунутий",
                difficultyEn = "Advanced",
                descUa = "Командний функціональний комплекс AMRAP: гребля, берпі, трастери та підтягування на максимальну потужність.",
                descEn = "High-output AMRAP functional circuit combining rowing, burpees, thrusters, and pull-ups.",
                equipUa = "Концепт-гребля, медбол, турнік",
                equipEn = "Concept2 rower, medball, pull-up rig"
            ),
            WorkoutTemplate(
                titleUa = "Міофасціальний Реліз та СПА-Флоу",
                titleEn = "Myofascial Release & Recovery",
                categoryCode = "RECOVERY",
                trainer = "Анна Лисенко",
                duration = 40,
                calories = 160,
                bpm = "85–105 BPM",
                hall = "ZONA D • RECOVERY LAB",
                difficultyUa = "Усі рівні",
                difficultyEn = "All levels",
                descUa = "Опрацювання тригерних точок ролами, декомпресія хребта та зниження рівня кортизолу після інтенсивного тижня.",
                descEn = "Foam rolling trigger-point release, spinal decompression, and nervous system down-regulation.",
                equipUa = "МФР-рол, масажні м'ячі, килимок",
                equipEn = "Foam roller, lacrosse balls, mat"
            )
        )

        val times = listOf(
            "07:00", "08:30", "10:00", "11:30", "13:00",
            "15:00", "16:30", "18:00", "19:30", "21:00"
        )

        return List(42) { index ->
            val template = templates[index % templates.size]
            val cycle = index / templates.size + 1
            val time = times[index % times.size]
            val maxSpots = 12 + (index % 3) * 4
            val spotsLeft = ((index * 3 + 2) % maxSpots).coerceAtLeast(1)

            WorkoutDto(
                id = "workout_${index + 1}",
                titleUa = "${template.titleUa} #$cycle",
                titleEn = "${template.titleEn} #$cycle",
                categoryCode = template.categoryCode,
                trainerName = template.trainer,
                durationMinutes = template.duration,
                calories = template.calories + (index % 4) * 15,
                targetBpmZone = template.bpm,
                hall = template.hall,
                startTime = time,
                difficultyUa = template.difficultyUa,
                difficultyEn = template.difficultyEn,
                spotsLeft = spotsLeft,
                maxSpots = maxSpots,
                descriptionUa = template.descUa,
                descriptionEn = template.descEn,
                equipmentUa = template.equipUa,
                equipmentEn = template.equipEn
            )
        }
    }

    private data class WorkoutTemplate(
        val titleUa: String,
        val titleEn: String,
        val categoryCode: String,
        val trainer: String,
        val duration: Int,
        val calories: Int,
        val bpm: String,
        val hall: String,
        val difficultyUa: String,
        val difficultyEn: String,
        val descUa: String,
        val descEn: String,
        val equipUa: String,
        val equipEn: String
    )
}
