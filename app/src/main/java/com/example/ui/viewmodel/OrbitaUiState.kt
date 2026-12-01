package com.example.ui.viewmodel

import com.example.data.model.Experience
import com.example.data.model.OrbitaRole

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ExperienceFilterState(
    val query: String = "",
    val stageFilter: String = "Todas",
    val subjectFilter: String = "Todas",
    val computingAxisFilter: String = "Todos",
    val maxDurationMinutes: Int = 180,
    val onlyWithSchoolResources: Boolean = false,
    val onlyUnplugged: Boolean = false,
    val onlyLowCost: Boolean = false,
    val onlyWithTechnology: Boolean = false,
    val onlyAccessibilityFocus: Boolean = false
)

enum class RadarFilterMode(val label: String) {
    ALL("Todas"),
    SCHOOL_RESOURCES("Com recursos da escola"),
    ALTERNATIVES("Materiais alternativos"),
    UNPLUGGED("Desplugadas"),
    LOW_COST("Baixo custo"),
    TECHNOLOGY("Com tecnologia")
}

data class MainNavContext(
    val activeRole: OrbitaRole = OrbitaRole.PROFESSOR,
    val activeSchoolId: String? = null,
    val selectedExperience: Experience? = null
)
