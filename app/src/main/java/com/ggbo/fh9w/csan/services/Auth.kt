package com.ggbo.fh9w.csan.services

import android.widget.Toast
import com.ggbo.fh9w.csan.MainActivity
import com.ggbo.fh9w.csan.data.UserInfo
import com.ggbo.fh9w.csan.ui.component.LoginDialog
import com.ggbo.fh9w.csan.ui.component.LogoutDialog

class Auth(private val activity: MainActivity) : BaseService(), AccountService {

    override suspend fun doInit(params: Map<String, Any>) {

    }

    override suspend fun login(params: Map<String, Any>): Any {
        val userInfo = activity.showDialog<UserInfo?> { onResult ->
            LoginDialog(
                onDismissRequest = { onResult(null) },
                onLogin = { onResult(it) }
            )
        }

        return if (userInfo != null) {
            activity.runOnUiThread {
                Toast.makeText(activity, "欢迎回来, ${userInfo.username}", Toast.LENGTH_SHORT)
                    .show()
            }
            createSuccessResponse(userInfo)
        } else {
            createFailureResponse("登录已取消")
        }
    }

    override suspend fun logout(params: Map<String, Any>): Any {
        val confirmed = activity.showDialog<Boolean> { onResult ->
            LogoutDialog(onLogout = {
                onResult(it)
            })
        }
        return if (confirmed) {
            activity.runOnUiThread {
                Toast.makeText(activity, "已退出登录。", Toast.LENGTH_SHORT).show()
            }
            mapOf("result" to 0) // 0 for success
        } else {
            createFailureResponse("登出已取消")
        }
    }

    private fun createSuccessResponse(userInfo: UserInfo): Map<String, Any> {
        return mapOf(
            "result" to 0, // Result.Succeed
            "data" to mapOf(
                "uid" to userInfo.uid,
                "username" to userInfo.username,
                "token" to userInfo.token,
                "channelId" to userInfo.channelId
            )
        )
    }

    private fun createFailureResponse(message: String): Map<String, Any> {
        activity.runOnUiThread {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
        }
        return mapOf(
            "result" to 1, // Result.Failed
            "message" to message
        )
    }

}
