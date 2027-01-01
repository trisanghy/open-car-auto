package com.trisanghy.opencarauto.shell

import android.net.LocalSocket
import android.net.LocalSocketAddress
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

/**
 * Local abstract Unix domain socket client talking to [ShellDaemon] (UID 2000).
 */
object ShellIpcClient {

    fun send(command: String, timeoutMs: Int = 1500): Result<String> = runCatching {
        LocalSocket().use { socket ->
            socket.connect(
                LocalSocketAddress(
                    ShellBootstrapConfig.SOCKET_NAME,
                    LocalSocketAddress.Namespace.ABSTRACT
                )
            )
            socket.soTimeout = timeoutMs
            val writer = PrintWriter(socket.outputStream, true)
            val reader = BufferedReader(InputStreamReader(socket.inputStream))
            writer.println(command)
            reader.readLine() ?: error("Daemon closed connection without response")
        }
    }

    fun ping(): String? = send("PING").getOrNull()

    fun launchOnDisplay(displayId: Int, component: String): Result<String> =
        send("LAUNCH $displayId $component")

    fun injectTap(displayId: Int, x: Int, y: Int): Result<String> =
        send("TAP $displayId $x $y")

    fun injectKey(displayId: Int, keyCode: Int): Result<String> =
        send("KEY $displayId $keyCode")
}
