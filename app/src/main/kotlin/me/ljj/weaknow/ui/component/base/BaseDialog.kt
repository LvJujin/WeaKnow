package me.ljj.weaknow.ui.component.base

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size

/**
 * BaseDialog 抽象基类
 * 实现了基础的弹窗结构，子类只需要实现 content 部分
 */
abstract class BaseDialog {
    private var _isVisible by mutableStateOf(false)

    fun show() {
        _isVisible = true
    }

    fun dismiss() {
        _isVisible = false
    }

    /**
     * 子类需要实现的内容部分
     */
    @Composable
    abstract fun Content()

    /**
     * 获取弹窗标题
     */
    @Composable
    abstract fun getTitle(): String

    /**
     * 渲染弹窗组件，需要在Compose域中调用方法占位
     */
    @SuppressLint("ConfigurationScreenWidthHeight")
    @Composable
    fun Dialog() {
        if (_isVisible) {
            val configuration = LocalConfiguration.current
            val screenHeight = configuration.screenHeightDp.dp
            Dialog(
                onDismissRequest = { dismiss() },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = true
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = screenHeight * 0.7f)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(Size.ROUNDED_CORNER),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            // 标题区域
                            Text(
                                text = getTitle(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Padding.AREA_INNER),
                                style = MaterialTheme.typography.titleLarge
                            )
                            // 内容区域 - 由子类实现
                            Content()
                            // 取消按钮
                            TextButton(
                                onClick = { dismiss() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Padding.WIDGET_INNER)
                            ) {
                                Text(
                                    text = "取消",
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}