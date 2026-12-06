package com.wstrap.core

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

data class ShellResult(val code: Int, val out: String, val err: String) {
    val ok: Boolean get() = code == 0
}

object ShizukuShell {

    fun isReady(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (t: Throwable) {
        false
    }

    suspend fun run(cmd: String): ShellResult = withContext(Dispatchers.IO) {
        try {
            val m = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            m.isAccessible = true
            val p = m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process
            coroutineScope {
                val err = async { p.errorStream.bufferedReader().readText() }
                val out = p.inputStream.bufferedReader().readText()
                val code = p.waitFor()
                ShellResult(code, out.trim(), err.await().trim())
            }
        } catch (t: Throwable) {
            val e = t.cause ?: t
            ShellResult(-1, "", e.message ?: e.javaClass.simpleName)
        }
    }
}
