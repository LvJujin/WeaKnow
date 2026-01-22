package me.ljj.weaknow.domain.model

data class Selection<T>(
    val title: String,
    val options: List<SelectionOption<T>>,
    val default: SelectionOption<T>
) {
    init {
        require(options.isNotEmpty()) { "选项列表不能为空" }
        require(options.groupBy { it.value }.all { it.value.size == 1 }) { "选项的值不能重复" }
        require(options.contains(default)) { "默认选项必须是选项列表中的一个" }
    }
}

data class SelectionOption<T>(
    val text: String,
    val value: T
)