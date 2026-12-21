package com.ets2cluster

import android.content.Context
import android.os.Build
import java.net.HttpURLConnection
import java.security.SecureRandom

/**
 * TruckSim GPS PC Telemetry 2.1 and later answers only clients that say who they are: a device id (32 lowercase hex
 * characters, X-TSGPS-Device) and a name (X-TSGPS-Device-Name). The app shows up under that name in PC Telemetry's
 * device list as a "Manual" connection, and the user can remove it there. The id is made once and kept in the app's
 * preferences. No pairing key is used and nothing else is claimed about the app.
 */
object TsGpsDevice {
    const val APP = "ETS2-ATS Instrument Cluster"
    @Volatile var id: String = ""; private set
    @Volatile var name: String = nameFor(APP, ""); private set

    /** Loads (or makes and saves) this install's id. Call once at start-up. */
    fun init(ctx: Context) {
        val p = ctx.getSharedPreferences("cluster", Context.MODE_PRIVATE)
        var s = p.getString("tsgpsDevice", "") ?: ""
        if (!isValid(s)) { s = newId(); p.edit().putString("tsgpsDevice", s).apply() }
        id = s
        name = nameFor(APP, Build.MODEL ?: "")
    }

    fun newId(): String {
        val b = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return b.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    fun isValid(s: String): Boolean = s.length == 32 && s.all { it in '0'..'9' || it in 'a'..'f' }

    /** "ETS2-ATS GPS (Android, SM-X710)": header values must be plain ASCII. */
    fun nameFor(app: String, model: String): String {
        val m = model.map { if (it in ' '..'~') it else '?' }.joinToString("").trim()
        return if (m.isEmpty()) "$app (Android)" else "$app (Android, $m)"
    }

    fun apply(c: HttpURLConnection) {
        if (id.isNotEmpty()) c.setRequestProperty("X-TSGPS-Device", id)
        c.setRequestProperty("X-TSGPS-Device-Name", name)
    }

    /** The message for a 403 from PC Telemetry, given its body. */
    fun refusal(body: String): String =
        if (body.contains("device_removed")) "TruckSim GPS PC Telemetry has removed this app from its devices. Reinstall the app or clear its data to connect again as a new device."
        else "TruckSim GPS PC Telemetry refused the connection (${body.trim()})"

    /** Reads the answer, or throws with a plain message when PC Telemetry refuses it. */
    fun read(c: HttpURLConnection): String {
        if (c.responseCode == 403) throw Refused(refusal(c.errorStream?.bufferedReader()?.use { it.readText() } ?: ""))
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    class Refused(message: String) : Exception(message)
}
