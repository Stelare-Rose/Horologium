package cc.starrytea.horologium.data

import cc.starrytea.horologium.model.Project
import cc.starrytea.horologium.model.Tag

sealed interface Suggestion {
    data class RecordName(
        val name: String,
        val project: Project?,
        val tags: List<Tag>,
    ) : Suggestion

    data class ProjectMatch(
        val project: Project,
    ) : Suggestion

    data class TagMatch(
        val tag: Tag,
    ) : Suggestion
}
