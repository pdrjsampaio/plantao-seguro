package com.plantaoseguro.agenda

import com.plantaoseguro.modelo.MomentoPlantao
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.modelo.Pulo
import com.plantaoseguro.modelo.TipoAgenda
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Uma vez concreta em que um plantão acontece, em milissegundos. */
data class Ocorrencia(val plantao: Plantao, val inicio: Long, val fim: Long) {
    val chave: String get() = "${plantao.id}@$inicio"
}

enum class MomentoPonto { ENTRADA, SAIDA }

/** Um aviso para bater o ponto na entrada ou na saída de uma ocorrência. */
data class LembretePonto(val ocorrencia: Ocorrencia, val momento: MomentoPonto, val quando: Long) {
    val chave: String get() = "${ocorrencia.chave}#${momento.name}"
}

/**
 * Cálculo puro da agenda: dado o relógio, diz quais plantões estão valendo e
 * quando a situação muda. Nada aqui guarda estado — por isso um alarme
 * perdido, um reinício ou uma troca de fuso não deixam o app "travado" num
 * plantão errado: na próxima vez que alguém pergunta, a resposta é recalculada.
 */
object Agenda {

    private const val DIA_MS = 24L * 60 * 60 * 1000

    /** Atraso máximo para o alarme de começo ou fim ainda fazer sentido. */
    const val JANELA_ALARME_MS = 10L * 60 * 1000

    /** Duração do plantão semanal em minutos (fim <= início vira o dia seguinte). */
    fun duracaoMin(p: Plantao): Int {
        if (p.tipo == TipoAgenda.UNICO) return ((p.fimMs - p.inicioMs) / 60_000L).toInt()
        val d = p.fimMin - p.inicioMin
        return if (d > 0) d else d + 24 * 60
    }

    fun terminaNoDiaSeguinte(p: Plantao): Boolean =
        p.tipo == TipoAgenda.SEMANAL && p.fimMin <= p.inicioMin

    /** Todas as ocorrências que encostam no intervalo [de, ate). */
    fun ocorrencias(p: Plantao, de: Long, ate: Long, zona: ZoneId): List<Ocorrencia> {
        if (!p.ligado) return emptyList()
        return when (p.tipo) {
            TipoAgenda.UNICO ->
                if (p.fimMs > p.inicioMs && p.inicioMs < ate && p.fimMs > de) {
                    listOf(Ocorrencia(p, p.inicioMs, p.fimMs))
                } else emptyList()

            TipoAgenda.SEMANAL -> {
                if (p.dias.isEmpty()) return emptyList()
                val primeiroDia = Instant.ofEpochMilli(de).atZone(zona).toLocalDate().minusDays(1)
                val ultimoDia = Instant.ofEpochMilli(ate).atZone(zona).toLocalDate()
                val lista = ArrayList<Ocorrencia>()
                var dia = primeiroDia
                while (!dia.isAfter(ultimoDia)) {
                    if (dia.dayOfWeek.value in p.dias) {
                        val ini = momento(dia, p.inicioMin, zona)
                        val fimDia = if (p.fimMin > p.inicioMin) dia else dia.plusDays(1)
                        val fim = momento(fimDia, p.fimMin, zona)
                        if (fim > ini && ini < ate && fim > de) lista += Ocorrencia(p, ini, fim)
                    }
                    dia = dia.plusDays(1)
                }
                lista
            }
        }
    }

    private fun momento(dia: LocalDate, minutos: Int, zona: ZoneId): Long =
        ZonedDateTime.of(dia.atTime(minutos / 60, minutos % 60), zona).toInstant().toEpochMilli()

    private fun pulada(o: Ocorrencia, pulos: List<Pulo>): Boolean =
        pulos.any { it.plantaoId == o.plantao.id && it.inicioOcorrencia == o.inicio }

    /** Plantões valendo agora (início <= agora < fim), sem os encerrados antes da hora. */
    fun ativas(plantoes: List<Plantao>, agora: Long, zona: ZoneId, pulos: List<Pulo>): List<Ocorrencia> =
        plantoes.flatMap { ocorrencias(it, agora, agora + 1, zona) }
            .filter { it.inicio <= agora && agora < it.fim && !pulada(it, pulos) }
            .sortedBy { it.fim }

    /** O próximo plantão que ainda vai começar. */
    fun proxima(plantoes: List<Plantao>, agora: Long, zona: ZoneId, pulos: List<Pulo>): Ocorrencia? =
        plantoes.flatMap { ocorrencias(it, agora, agora + 8 * DIA_MS, zona) + unicosFuturos(it, agora) }
            .filter { it.inicio > agora && !pulada(it, pulos) }
            .minByOrNull { it.inicio }

    private fun unicosFuturos(p: Plantao, agora: Long): List<Ocorrencia> =
        if (p.ligado && p.tipo == TipoAgenda.UNICO && p.inicioMs > agora && p.fimMs > p.inicioMs) {
            listOf(Ocorrencia(p, p.inicioMs, p.fimMs))
        } else emptyList()

    /** O próximo instante (depois de agora) em que algum plantão começa ou termina. */
    fun proximaTransicao(plantoes: List<Plantao>, agora: Long, zona: ZoneId, pulos: List<Pulo>): Long? {
        val candidatas = plantoes.flatMap {
            ocorrencias(it, agora - DIA_MS, agora + 8 * DIA_MS, zona) + unicosFuturos(it, agora)
        }.filter { !pulada(it, pulos) }
        var melhor: Long? = null
        for (o in candidatas) {
            for (t in longArrayOf(o.inicio, o.fim)) {
                if (t > agora && (melhor == null || t < melhor)) melhor = t
            }
        }
        return melhor
    }

    /**
     * Avisos de ponto com horário em [de, ate), em ordem. Folgas não têm aviso;
     * plantões do "Começar agora" também não.
     */
    fun lembretesPonto(plantoes: List<Plantao>, de: Long, ate: Long, zona: ZoneId, pulos: List<Pulo>): List<LembretePonto> =
        plantoes.asSequence()
            .filter { it.lembrarPonto && !it.rapido }
            .flatMap { p -> (ocorrencias(p, de - DIA_MS, ate + DIA_MS, zona) + unicosFuturos(p, de)).asSequence() }
            .distinctBy { it.chave }
            .filter { !pulada(it, pulos) }
            .flatMap { lembretesDe(it).asSequence() }
            .filter { it.quando >= de && it.quando < ate }
            .sortedBy { it.quando }
            .toList()

    /** Horário do próximo aviso de ponto depois de agora, mesmo que falte mais de uma semana. */
    fun proximoLembretePonto(plantoes: List<Plantao>, agora: Long, zona: ZoneId, pulos: List<Pulo>): Long? =
        lembretesPonto(plantoes, agora + 1, agora + 8 * DIA_MS, zona, pulos).firstOrNull()?.quando
            ?: plantoes.filter { it.lembrarPonto && !it.rapido }
                .flatMap { unicosFuturos(it, agora) }
                .filter { !pulada(it, pulos) }
                .flatMap { lembretesDe(it) }
                .map { it.quando }
                .filter { it > agora }
                .minOrNull()

    /** Os avisos de uma ocorrência: entrada (com antecedência) e, se pedido, saída. */
    fun lembretesDe(o: Ocorrencia): List<LembretePonto> = buildList {
        val antes = o.plantao.pontoAntesMin.coerceIn(0, 120) * 60_000L
        add(LembretePonto(o, MomentoPonto.ENTRADA, o.inicio - antes))
        if (o.plantao.pontoSaida) add(LembretePonto(o, MomentoPonto.SAIDA, o.fim))
    }

    /** A ocorrência por trás de uma chave guardada; nula se o plantão mudou, foi desligado ou excluído. */
    fun ocorrenciaDaChave(plantoes: List<Plantao>, chave: String, zona: ZoneId): Ocorrencia? {
        val p = plantoes.firstOrNull { chave.startsWith(it.id + "@") } ?: return null
        val inicio = chave.removePrefix(p.id + "@").toLongOrNull() ?: return null
        return ocorrencias(p, inicio, inicio + 1, zona).firstOrNull { it.inicio == inicio }
    }

    /**
     * Alarmes de começo e fim que cabem agora, do mais importante para o menos
     * (começo antes de fim). Não toca para o "Começar agora" (você acabou de
     * apertar), para folgas, para quem encerrou antes da hora nem depois da
     * [JANELA_ALARME_MS] (o celular estava desligado).
     */
    fun alarmesDevidos(
        novas: List<Ocorrencia>,
        encerradas: List<Ocorrencia>,
        agora: Long,
        pulos: List<Pulo>
    ): List<Pair<MomentoPlantao, Ocorrencia>> =
        novas.filter { !it.plantao.rapido && agora - it.inicio in 0..JANELA_ALARME_MS }
            .sortedByDescending { it.inicio }
            .map { MomentoPlantao.COMECO to it } +
            encerradas.filter { !pulada(it, pulos) && agora - it.fim in 0..JANELA_ALARME_MS }
                .sortedByDescending { it.fim }
                .map { MomentoPlantao.FIM to it }

    /** O app do ponto abre nesta virada? Só se a pessoa escolheu um app. */
    fun abrePonto(p: Plantao, momento: MomentoPlantao, appPonto: String?): Boolean =
        appPonto != null && p.abrirPonto && (momento == MomentoPlantao.COMECO || p.pontoSaida)

    /** Ocorrências de um dia do calendário, para desenhar a escala da semana. */
    fun doDia(plantoes: List<Plantao>, dia: LocalDate, zona: ZoneId, pulos: List<Pulo>): List<Ocorrencia> {
        val de = dia.atStartOfDay(zona).toInstant().toEpochMilli()
        val ate = dia.plusDays(1).atStartOfDay(zona).toInstant().toEpochMilli()
        return plantoes.flatMap { ocorrencias(it, de, ate, zona) }
            .filter { !pulada(it, pulos) }
            .distinctBy { it.chave }
    }
}
