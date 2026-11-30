package com.plantaoseguro.dados

import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.Dados
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.modelo.Regra
import com.plantaoseguro.modelo.SOM_PADRAO
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.modelo.Toque
import com.plantaoseguro.modelo.VERSAO_DADOS
import kotlinx.serialization.Serializable

/**
 * Cópia das configurações para guardar ou levar para outro celular.
 * Não leva o histórico nem o estado de execução. Sons escolhidos de arquivos
 * do celular voltam para o som padrão, porque a permissão de leitura não
 * passa de um aparelho para outro.
 */
@Serializable
data class CopiaConfiguracoes(
    val formato: String = FORMATO,
    val versaoApp: String = "",
    val criadaEm: Long = 0L,
    val regras: List<Regra> = emptyList(),
    val plantoes: List<Plantao> = emptyList(),
    val ajustes: Ajustes = Ajustes(),
    /** Formato dos dados dentro da cópia. Cópias da 3.0.0-beta.1 não têm o campo (formato 3). */
    val versaoDados: Int = 3
)

const val FORMATO = "plantao-seguro/configuracoes"

object Backup {

    fun exportar(d: Dados, versaoApp: String, agora: Long = System.currentTimeMillis()): String =
        Repositorio.JSON.encodeToString(
            CopiaConfiguracoes.serializer(),
            CopiaConfiguracoes(
                versaoApp = versaoApp,
                criadaEm = agora,
                regras = d.regras.map { it.copy(silenciadaAte = 0L) },
                plantoes = d.plantoes.filterNot { it.rapido },
                ajustes = d.ajustes,
                versaoDados = VERSAO_DADOS
            )
        )

    sealed interface Resultado {
        data class Ok(val regras: Int, val plantoes: Int, val sonsTrocados: Int) : Resultado
        data class Erro(val motivo: String) : Resultado
    }

    /** Lê uma cópia e devolve os dados que a substituem, ou o motivo de não dar. */
    fun importar(texto: String, atual: Dados): Pair<Dados?, Resultado> {
        val copia = try {
            Repositorio.JSON.decodeFromString(CopiaConfiguracoes.serializer(), texto)
        } catch (e: Exception) {
            return null to Resultado.Erro("O arquivo não é uma cópia de configurações do Plantão Seguro.")
        }
        if (copia.formato != FORMATO) {
            return null to Resultado.Erro("O arquivo não é uma cópia de configurações do Plantão Seguro.")
        }
        var trocados = 0
        fun semArquivo(t: Toque): Toque =
            if (t.som is SomRef.Arquivo) {
                trocados++
                t.copy(som = SomRef.Embutido(SOM_PADRAO))
            } else t
        // Cópias antigas: o som de cada regra vira som padrão / som próprio como no app.
        var dados = Dados(regras = copia.regras, plantoes = copia.plantoes, ajustes = copia.ajustes)
        if (copia.versaoDados < 4) dados = Repositorio.migrarParaSomPadrao(dados)
        if (copia.versaoDados < 5) dados = Repositorio.semAbrirPontoSozinho(dados)
        val regras = dados.regras.map { r -> r.copy(toque = semArquivo(r.toque)) }
        val ajustes = dados.ajustes.copy(
            toquePadrao = semArquivo(dados.ajustes.toquePadrao),
            alarmeComeco = dados.ajustes.alarmeComeco.let { it.copy(toque = semArquivo(it.toque)) },
            alarmeFim = dados.ajustes.alarmeFim.let { it.copy(toque = semArquivo(it.toque)) },
            boasVindasConcluida = true,
            feitos = atual.ajustes.feitos,
            meusSons = atual.ajustes.meusSons
        )
        val novo = Repositorio.corrigir(
            atual.copy(
                regras = regras,
                plantoes = dados.plantoes,
                ajustes = ajustes,
                execucao = atual.execucao.copy(pulos = emptyList())
            )
        )
        return novo to Resultado.Ok(regras.size, copia.plantoes.size, trocados)
    }
}
