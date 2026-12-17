package com.cardbond.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.cardbond.net.GameClient
import com.cardbond.net.GameServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface

/** Holds the server (Host phone only) and the client (every phone). */
object AppController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val client = GameClient(scope)
    private var server: GameServer? = null

    fun host(name: String) {
        leave()
        scope.launch(Dispatchers.IO) {
            val s = GameServer()
            runCatching { s.start() }
            server = s
            client.connect("127.0.0.1", name)
        }
    }

    fun join(ip: String, name: String) {
        leave()
        client.connect(ip.trim(), name)
    }

    fun leave() {
        client.disconnect()
        val s = server
        server = null
        if (s != null) scope.launch(Dispatchers.IO) { runCatching { s.stop() } }
    }
}

object LocalIp {
    /** Hotspot phones usually show 192.168.43.1 (Android) here. */
    fun find(): String? = runCatching {
        val all = NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .filter { !it.isLoopbackAddress && it is Inet4Address }
            .mapNotNull { it.hostAddress }
        all.firstOrNull { it.startsWith("192.168.") } ?: all.firstOrNull()
    }.getOrNull()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The Host's server stops if the phone sleeps, so keep the screen on while playing.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { CardBondApp() }
    }
}
