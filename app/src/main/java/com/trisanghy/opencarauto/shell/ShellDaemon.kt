package com.trisanghy.opencarauto.shell

import android.net.LocalServerSocket
import android.net.LocalSocket
import android.os.Process
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

/**
 * Privileged shell daemon spawned under UID 2000 via `app_process`.
 * Avoids any external dependency on Shizuku and executes launch/input commands
 * scoped strictly to authorized UIDs (SHELL_UID, root, or the host app UID).
 */
object ShellDaemon {

    @JvmStatic
    fun main(args: Array<String>) {
        val allowedAppUid = args.firstOrNull()?.toIntOrNull()
        val server = LocalServerSocket(ShellBootstrapConfig.SOCKET_NAME)
        server.use { srv ->
            var running = true
            while (running) {
                val client = srv.accept()
                running = handleClient(client, allowedAppUid)
            }
        }
    }

    private fun handleClient(client: LocalSocket, allowedAppUid: Int?): Boolean {
        client.use { socket ->
            val peerUid = socket.peerCredentials.uid
            val isAuthorized = peerUid == Process.SHELL_UID ||
                peerUid == 0 ||
                (allowedAppUid != null && peerUid == allowedAppUid)

            if (!isAuthorized) return true

            val reader = BufferedReader(InputStreamReader(socket.inputStream))
            val writer = PrintWriter(socket.outputStream, true)
            val line = reader.readLine()?.trim() ?: return true

            val parts = line.split(" ").filter { it.isNotBlank() }
            val cmd = parts.firstOrNull()?.uppercase() ?: return true

            when (cmd) {
                "PING" -> writer.println("PONG uid=${Process.myUid()}")
                "VERSION" -> writer.println("OPEN_CAR_AUTO_DAEMON/2")
                "SHUTDOWN" -> {
                    writer.println("OK shutting_down")
                    return false
                }
                "LAUNCH" -> {
                    val displayId = parts.getOrNull(1)?.toIntOrNull()
                    val component = parts.getOrNull(2)
                    if (displayId == null || component == null) {
                        writer.println("ERR usage LAUNCH <displayId> <pkg/activity>")
                    } else {
                        val code = runShell("am", "start-activity", "--display", "$displayId", "-n", component)
                        writer.println(if (code == 0) "OK launched" else "ERR exit=$code")
                    }
                }
                "TAP" -> {
                    val displayId = parts.getOrNull(1)?.toIntOrNull()
                    val x = parts.getOrNull(2)?.toIntOrNull()
                    val y = parts.getOrNull(3)?.toIntOrNull()
                    if (displayId == null || x == null || y == null) {
                        writer.println("ERR usage TAP <displayId> <x> <y>")
                    } else {
                        val code = runShell("input", "-d", "$displayId", "tap", "$x", "$y")
                        writer.println(if (code == 0) "OK tap" else "ERR exit=$code")
                    }
                }
                "KEY" -> {
                    val displayId = parts.getOrNull(1)?.toIntOrNull()
                    val keyCode = parts.getOrNull(2)?.toIntOrNull()
                    if (displayId == null || keyCode == null) {
                        writer.println("ERR usage KEY <displayId> <keyCode>")
                    } else {
                        val code = runShell("input", "-d", "$displayId", "keyevent", "$keyCode")
                        writer.println(if (code == 0) "OK key" else "ERR exit=$code")
                    }
                }
                else -> writer.println("ERR unsupported_cmd")
            }
            return true
        }
    }

    private fun runShell(vararg command: String): Int = runCatching {
        ProcessBuilder(*command).redirectErrorStream(true).start().waitFor()
    }.getOrDefault(-1)
}
