package app.perai.alerta

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import app.perai.R
import app.perai.dependencias

/** Tela cheia que abre ao tocar no alerta: o que fazer vem antes do porquê. */
class AlertaActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.alerta)
        findViewById<View>(R.id.ligar).setOnClickListener { abrirTelefone() }
        findViewById<View>(R.id.entendi).setOnClickListener { finish() }
        preencher()
        // Ao girar a tela, não: apagaria um aviso novo da mesma conversa.
        if (savedInstanceState == null) marcarComoVisto()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        preencher()
        marcarComoVisto()
    }

    private fun marcarComoVisto() {
        dependencias.notificador.marcarComoVisto(intent.getIntExtra(ID, 0))
    }

    private fun abrirTelefone() {
        try {
            startActivity(Intent(Intent.ACTION_DIAL))
        } catch (_: ActivityNotFoundException) {
            finish() // aparelho sem telefone, como alguns tablets
        }
    }

    private fun preencher() {
        val motivos = intent.getStringArrayExtra(MOTIVOS).orEmpty()
        texto(R.id.titulo, intent.getStringExtra(TITULO))
        texto(R.id.nome, getString(R.string.mensagem_de, intent.getStringExtra(REMETENTE).orEmpty()))
        texto(R.id.conselho, intent.getStringExtra(CONSELHO))
        texto(R.id.motivos, motivos.joinToString("\n\n") { "•  $it" })
    }

    private fun texto(id: Int, valor: String?) {
        findViewById<TextView>(id).text = valor
    }

    internal companion object {
        private const val ID = "id"
        private const val TITULO = "titulo"
        private const val REMETENTE = "remetente"
        private const val CONSELHO = "conselho"
        private const val MOTIVOS = "motivos"

        fun intent(contexto: Context, id: Int, alerta: Alerta): Intent =
            Intent(contexto, AlertaActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(ID, id)
                .putExtra(TITULO, alerta.titulo)
                .putExtra(REMETENTE, alerta.remetente)
                .putExtra(CONSELHO, alerta.conselho)
                .putExtra(MOTIVOS, alerta.motivos.toTypedArray())
    }
}
