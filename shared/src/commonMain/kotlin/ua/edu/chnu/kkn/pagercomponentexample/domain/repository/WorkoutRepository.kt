package ua.edu.chnu.kkn.pagercomponentexample.domain.repository

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.WorkoutPage

interface WorkoutRepository {
    suspend fun getWorkoutsPage(page: Int, size: Int): Result<WorkoutPage>
}
