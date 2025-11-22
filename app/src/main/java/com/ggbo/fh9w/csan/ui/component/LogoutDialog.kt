package com.ggbo.fh9w.csan.ui.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun LogoutDialog(onLogout: (Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = { onLogout(false) },
        title = { Text("退出登录") },
        text = { Text("您确定要退出登录吗?") },
        confirmButton = {
            TextButton(onClick = { onLogout(true) }) {
                Text("登出")
            }
        },
        dismissButton = {
            TextButton(onClick = { onLogout(false) }) {
                Text("取消")
            }
        }
    )
}