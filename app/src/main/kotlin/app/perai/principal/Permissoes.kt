package app.perai.principal

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings

/** As duas permissões de que a proteção depende: avisar e ler as notificações do WhatsApp. */
internal class Permissoes(private val contexto: Context) {
    fun podeAvisar(): Boolean {
        val permitido = !PRECISA_PEDIR_AVISO ||
            contexto.checkSelfPermission(AVISO) == PackageManager.PERMISSION_GRANTED
        return permitido && contexto.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }

    fun podeLerNotificacoes(): Boolean =
        Settings.Secure.getString(contexto.contentResolver, "enabled_notification_listeners").orEmpty()
            .split(':')
            .any { it.substringBefore('/') == contexto.packageName }

    fun ajustesDeLeitura() = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)

    fun ajustesDeAviso(): Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)

    companion object {
        /** Antes do Android 13, avisar não dependia de permissão. */
        val PRECISA_PEDIR_AVISO = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        @SuppressLint("InlinedApi") // só é usada quando PRECISA_PEDIR_AVISO
        const val AVISO = Manifest.permission.POST_NOTIFICATIONS
    }
}
