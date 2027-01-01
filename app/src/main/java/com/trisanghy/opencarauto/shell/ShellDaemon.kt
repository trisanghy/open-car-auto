package com.trisanghy.opencarauto.shell

import android.net.LocalServerSocket
import android.net.LocalSocket
import android.os.Process
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

/**
 * Privileged shell daemon spawned under UID 2000 via `app_process`.
 * Avoids any external dependency on Shizuku.
 */
object ShellDaemon {

    @JvmStatic
    fun main(args: Array<String>) {
        val allowedAppUid = args.firstOrNull()?.toIntOrNull()
        val server = LocalServerSocket(ShellBootstrapConfig.SOCKET_NAME)
        server.use { srv ->
            while (true) {
                val client = srv.accept()
                handleClient(client, allowedAppUid)
            }
        }
    }

    private fun handleClient(client: LocalSocket, allowedAppUid: Int?) {
        client.use { socket ->
            val peerUid = socket.peerCredentials.uid
            val isAuthorized = peerUid == Process.SHELL_UID ||
                peerUid == 0 ||
                (allowedAppUid != null && peerUid == allowedAppUid)

            if (!isAuthorized) return

            val reader = BufferedReader(InputStreamReader(socket.inputStream))
            val writer = PrintWriter(socket.outputStream, true)
            val line = reader.readLine()?.trim() ?: return

            when {
                line == "PING" -> writer.println("PONG uid=${Process.myUid()}")
                line == "VERSION" -> writer.println("OPEN_CAR_AUTO_DAEMON/1")
                else -> writer.println("ERR unsupported_cmd")
            }
        }
    }
}
