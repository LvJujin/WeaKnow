package me.ljj.weaknow.domain.model

data class Selection<T>(
    val title: String,
    val options: List<SelectionOption<T>>,
    val default: SelectionOption<T>
) {
    init {
        require(options.contains(default)) { "默认选项必须是选项列表中的一个" }
    }
}

data class SelectionOption<T>(
    val text: String,
    val value: T
)