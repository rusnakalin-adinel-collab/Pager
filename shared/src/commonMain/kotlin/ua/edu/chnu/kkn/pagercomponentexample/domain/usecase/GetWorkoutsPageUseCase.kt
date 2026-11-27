package ua.edu.chnu.kkn.pagercomponentexample.domain.usecase

import ua.edu.chnu.kkn.pagercomponentexample.domain.model.WorkoutPage
import ua.edu.chnu.kkn.pagercomponentexample.domain.repository.WorkoutRepository

class GetWorkoutsPageUseCase(
    private val workoutRepository: WorkoutRepository
) {
    suspend operator fun invoke(page: Int, size: Int): Result<WorkoutPage> {
        return workoutRepository.getWorkoutsPage(page = page, size = size)
    }
}
