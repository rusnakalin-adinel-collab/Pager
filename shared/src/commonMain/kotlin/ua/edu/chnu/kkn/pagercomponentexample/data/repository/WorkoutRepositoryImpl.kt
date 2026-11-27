package ua.edu.chnu.kkn.pagercomponentexample.data.repository

import ua.edu.chnu.kkn.pagercomponentexample.data.remote.WorkoutApiService
import ua.edu.chnu.kkn.pagercomponentexample.data.remote.WorkoutDto
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Workout
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.WorkoutCategory
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.WorkoutPage
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.WorkoutRepository

class WorkoutRepositoryImpl(
    private val apiService: WorkoutApiService
) : WorkoutRepository {

    override suspend fun getWorkoutsPage(page: Int, size: Int): Result<WorkoutPage> {
        return runCatching {
            val response = apiService.getWorkouts(page = page, size = size)
            WorkoutPage(
                items = response.items.map { it.toDomain() },
                page = response.page,
                pageSize = response.size,
                totalCount = response.totalCount,
                hasMore = response.hasMore
            )
        }
    }

    private fun WorkoutDto.toDomain(): Workout {
        val category = WorkoutCategory.entries.find { it.name == categoryCode }
            ?: WorkoutCategory.HIIT
        return Workout(
            id = id,
            titleUa = titleUa,
            titleEn = titleEn,
            category = category,
            trainerName = trainerName,
            durationMinutes = durationMinutes,
            calories = calories,
            targetBpmZone = targetBpmZone,
            hall = hall,
            startTime = startTime,
            difficultyUa = difficultyUa,
            difficultyEn = difficultyEn,
            spotsLeft = spotsLeft,
            maxSpots = maxSpots,
            descriptionUa = descriptionUa,
            descriptionEn = descriptionEn,
            equipmentUa = equipmentUa,
            equipmentEn = equipmentEn
        )
    }
}
