package app.perai.motor.mensagem.regras

import app.perai.motor.mensagem.DetectorDeSinais
import app.perai.motor.mensagem.Sinal
import app.perai.motor.texto.normalizar

/** Detector baseado em expressões regulares: rápido, sem modelo e fácil de explicar. */
class DetectorPorRegras : DetectorDeSinais {
    override fun detectar(texto: String): Set<Sinal> {
        val normalizado = normalizar(texto)
        return RegrasDeTexto.sinais(normalizado) + RegrasDeLink.sinais(normalizado)
    }
}
