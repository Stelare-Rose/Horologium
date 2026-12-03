package cc.starrytea.horologium.model

import java.time.LocalDate

enum class ProjectState { Active, Done }

data class Project(
    val id: String,
    val name: String,
    override val colors: List<Colorscheme>,
    val state: ProjectState,
    val completedDate: LocalDate? = null,
) : Colored
