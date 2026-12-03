package cc.starrytea.horologium.model

data class Tag(
    val id: String,
    val name: String,
    override val colors: List<Colorscheme>,
) : Colored
