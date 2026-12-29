package app.perai.principal

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import app.perai.R
import app.perai.dependencias
import app.perai.motor.explicacao.Explicacao
import app.perai.motor.explicacao.explicar
import app.perai.motor.mensagem.Mensagem
import app.perai.motor.mensagem.Risco

/** Tela inicial: liga a proteção e confere o que a pessoa colar ou compartilhar. */
class PrincipalActivity : Activity() {
    private val permissoes by lazy { Permissoes(this) }
    private val campo: EditText by lazy { findViewById(R.id.campo) }
    private var resultado: Explicacao? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.principal)
        findViewById<View>(R.id.ativar).setOnClickListener { ativar() }
        findViewById<View>(R.id.testar).setOnClickListener { mostrarAlertaDeTeste() }
        findViewById<View>(R.id.colar).setOnClickListener { colar() }
        findViewById<View>(R.id.conferir).setOnClickListener { conferir() }
        if (savedInstanceState == null) receberCompartilhado(intent)
    }

    /** Girar a tela recria a Activity: sem isto, o resultado da conferência sumiria. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        resultado?.let {
            outState.putString(RESULTADO_RISCO, it.risco.name)
            outState.putString(RESULTADO_TITULO, it.titulo)
            outState.putStringArray(RESULTADO_LINHAS, it.linhas.toTypedArray())
        }
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        val risco = savedInstanceState.getString(RESULTADO_RISCO) ?: return
        mostrarResultado(
            Explicacao(
                risco = Risco.valueOf(risco),
                titulo = savedInstanceState.getString(RESULTADO_TITULO).orEmpty(),
                linhas = savedInstanceState.getStringArray(RESULTADO_LINHAS).orEmpty().toList(),
            ),
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receberCompartilhado(intent)
    }

    override fun onResume() {
        super.onResume()
        mostrarEstado()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        mostrarEstado()
    }

    private fun mostrarEstado() {
        val le = permissoes.podeLerNotificacoes()
        val avisa = permissoes.podeAvisar()
        val ligada = le && avisa
        val estado = when {
            ligada -> R.string.estado_ligado
            le -> R.string.estado_sem_aviso
            else -> R.string.estado_desligado
        }
        findViewById<TextView>(R.id.estado).apply {
            setText(estado)
            setTextColor(getColor(if (ligada) R.color.seguro else R.color.perigo))
        }
        mostrarSe(R.id.ativar, !ligada)
        mostrarSe(R.id.testar, avisa)
    }

    /** Uma permissão por vez: primeiro poder avisar, depois ler as notificações do WhatsApp. */
    private fun ativar() {
        when {
            permissoes.podeAvisar() -> startActivity(permissoes.ajustesDeLeitura())
            Permissoes.PRECISA_PEDIR_AVISO && !jaPediuAviso() -> pedirAviso()
            // Depois de uma recusa o Android pode não mostrar mais o pedido; aí só pelos ajustes.
            else -> startActivity(permissoes.ajustesDeAviso())
        }
    }

    private fun pedirAviso() {
        getPreferences(Context.MODE_PRIVATE).edit().putBoolean(JA_PEDIU_AVISO, true).apply()
        requestPermissions(arrayOf(Permissoes.AVISO), PEDIDO_DE_AVISO)
    }

    private fun jaPediuAviso() = getPreferences(Context.MODE_PRIVATE).getBoolean(JA_PEDIU_AVISO, false)

    /** Passa pelo motor de verdade, para o teste valer. */
    private fun mostrarAlertaDeTeste() {
        val mensagem = Mensagem(getString(R.string.mensagem_de_teste), contatoSalvo = false)
        val avaliacao = dependencias.avaliarMensagem.avaliar(mensagem)
        dependencias.notificador.mostrar(getString(R.string.nome_de_teste), CONVERSA_DE_TESTE, avaliacao)
    }

    private fun receberCompartilhado(intent: Intent) {
        if (intent.action != Intent.ACTION_SEND) return
        campo.setText(intent.getCharSequenceExtra(Intent.EXTRA_TEXT) ?: return)
        conferir()
    }

    private fun colar() {
        val copiado = getSystemService(ClipboardManager::class.java).primaryClip ?: return
        if (copiado.itemCount == 0) return
        campo.setText(copiado.getItemAt(0).coerceToText(this))
        conferir()
    }

    private fun conferir() {
        mostrarResultado(dependencias.conferirConteudo.conferir(campo.text.toString()).explicar())
    }

    private fun mostrarResultado(explicacao: Explicacao) {
        resultado = explicacao
        findViewById<TextView>(R.id.resultado_titulo).apply {
            text = explicacao.titulo
            setTextColor(getColor(corDo(explicacao.risco)))
        }
        findViewById<TextView>(R.id.resultado_linhas).text = explicacao.linhas.joinToString("\n\n")
        findViewById<View>(R.id.resultado).apply {
            visibility = View.VISIBLE
            requestFocus()
        }
    }

    private fun corDo(risco: Risco) = when (risco) {
        Risco.ALTO -> R.color.perigo
        Risco.ATENCAO -> R.color.atencao
        Risco.NENHUM -> R.color.texto
    }

    private fun mostrarSe(id: Int, visivel: Boolean) {
        findViewById<View>(id).visibility = if (visivel) View.VISIBLE else View.GONE
    }

    private companion object {
        const val JA_PEDIU_AVISO = "ja_pediu_aviso"
        const val PEDIDO_DE_AVISO = 1
        const val CONVERSA_DE_TESTE = "teste"
        const val RESULTADO_RISCO = "resultado_risco"
        const val RESULTADO_TITULO = "resultado_titulo"
        const val RESULTADO_LINHAS = "resultado_linhas"
    }
}
