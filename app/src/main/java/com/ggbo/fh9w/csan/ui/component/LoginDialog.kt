package com.ggbo.fh9w.csan.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ggbo.fh9w.csan.R
import com.ggbo.fh9w.csan.data.UserInfo

@Composable
fun LoginDialog(
    onDismissRequest: () -> Unit,
    onLogin: (userInfo: UserInfo) -> Unit
) {
    var accountId by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = "开发环境登录") },
        text = {
            Column {
                Text("请输入您的账号进行测试")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = accountId,
                    onValueChange = { accountId = it },
                    label = { Text("测试账号") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val channelIdStr = context.getString(R.string.channel_id)
                    val channelId = channelIdStr.toIntOrNull() ?: 0 // Default to 0 if parsing fails
                    val userInfo = UserInfo(
                        uid = accountId,
                        username = accountId, // Using accountId as username for testing
                        token = "dev_token_${accountId}",
                        channelId = channelId
                    )
                    onLogin(userInfo)
                },
                enabled = accountId.isNotBlank()
            ) {
                Text("登录")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text("取消")
            }
        }
    )
}
