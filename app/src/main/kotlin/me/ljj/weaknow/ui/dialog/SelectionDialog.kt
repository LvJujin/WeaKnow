package me.ljj.weaknow.ui.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.ljj.weaknow.domain.model.Selection
import me.ljj.weaknow.ui.component.SettingDivider
import me.ljj.weaknow.ui.component.SettingItem
import me.ljj.weaknow.ui.component.base.BaseDialog

class SelectionDialog<T>(
    private val selection: Selection<T>,
    private val selectedIndex: Int,
    private val onSelected: (T) -> Unit
) : BaseDialog() {
    @Composable
    override fun getTitle(): String = selection.title

    @Composable
    override fun Content() {
        val options = selection.options
        LazyColumn(
            modifier = Modifier.Companion
                .fillMaxWidth()
        ) {
            items(options.size) { index ->
                val item = options[index]
                SettingItem(
                    title = item.text,
                    icon = if (index == selectedIndex) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked
                ) {
                    onSelected(item.value)
                    dismiss()
                }
                // 添加分割线（除了最后一项）
                if (index != options.lastIndex) {
                    SettingDivider()
                }
            }
        }
    }
}