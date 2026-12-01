package app.novelassistant.domain.model

/** Writing status shared by chapters and scenes. */
enum class WritingStatus { IDEA, DRAFTING, REVISING, DONE }

data class Project(
    val id: String,
    val title: String,
    val genre: String? = null,
    val premise: String? = null,
    val targetWordCount: Int? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

/** Project plus aggregate data, used for the project list. */
data class ProjectSummary(
    val project: Project,
    val wordCount: Int,
)

data class Part(
    val id: String,
    val projectId: String,
    val title: String,
    val synopsis: String = "",
    val orderIndex: Int,
)

data class Chapter(
    val id: String,
    val projectId: String,
    val partId: String? = null,
    val title: String,
    val synopsis: String = "",
    val povCharacterId: String? = null,
    val status: WritingStatus = WritingStatus.IDEA,
    val notes: String = "",
    val orderIndex: Int,
    /** Sum of the chapter's scene word counts (derived, never stored separately). */
    val wordCount: Int = 0,
    val createdAt: Long,
    val updatedAt: Long,
)

data class Scene(
    val id: String,
    val chapterId: String,
    val title: String,
    val synopsis: String = "",
    val povCharacterId: String? = null,
    val status: WritingStatus = WritingStatus.IDEA,
    val notes: String = "",
    val orderIndex: Int,
    /** Prose, stored as Markdown. */
    val contentMarkdown: String = "",
    val wordCount: Int = 0,
    val createdAt: Long,
    val updatedAt: Long,
)

data class Tag(
    val id: String,
    val projectId: String,
    val name: String,
)
