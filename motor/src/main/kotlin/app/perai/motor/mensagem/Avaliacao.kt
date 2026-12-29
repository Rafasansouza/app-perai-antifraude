package app.perai.motor.mensagem

enum class Risco { NENHUM, ATENCAO, ALTO }

data class Avaliacao(val risco: Risco, val sinais: Set<Sinal>, val pontos: Int)
