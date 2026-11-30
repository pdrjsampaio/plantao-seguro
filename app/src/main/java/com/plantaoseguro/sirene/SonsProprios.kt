package com.plantaoseguro.sirene

import android.content.Context
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import com.plantaoseguro.modelo.Dados
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.modelo.Toque
import com.plantaoseguro.util.Exportar
import java.io.File
import java.util.UUID

/**
 * Sons que a pessoa escolhe no celular. O app guarda uma cópia só dele: assim o
 * alarme não depende de o arquivo original continuar lá nem de permissão.
 */
object SonsProprios {

    private const val TAG = "PlantaoSeguro"
    private const val LIMITE_BYTES = 30L * 1024 * 1024
    private const val UM_DIA_MS = 24L * 60 * 60 * 1000

    private fun pasta(context: Context) = File(context.filesDir, "sons-proprios").apply { mkdirs() }

    /** Copia o som e confere se toca. Nulo se não der para usar. Rode fora da thread principal. */
    fun guardar(context: Context, uri: Uri, nome: String): SomRef? {
        val destino = File(pasta(context), UUID.randomUUID().toString())
        val copiou = try {
            copiar(context, uri, destino)
        } catch (e: Exception) {
            Log.w(TAG, "Não consegui copiar o som: ${e.javaClass.simpleName}")
            false
        }
        val copia = Uri.fromFile(destino)
        if (copiou && toca(context, copia)) return SomRef.Arquivo(copia.toString(), nome)
        destino.delete()
        // Alguns toques do sistema tocam, mas não deixam copiar.
        return if (toca(context, uri)) SomRef.Sistema(uri.toString(), nome) else null
    }

    private fun copiar(context: Context, uri: Uri, destino: File): Boolean {
        val entrada = context.contentResolver.openInputStream(uri) ?: return false
        entrada.use { e ->
            destino.outputStream().use { s ->
                val bloco = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val n = e.read(bloco)
                    if (n < 0) break
                    total += n
                    if (total > LIMITE_BYTES) return false
                    s.write(bloco, 0, n)
                }
                return total > 0
            }
        }
    }

    private fun toca(context: Context, uri: Uri): Boolean {
        val mp = MediaPlayer()
        return try {
            mp.setDataSource(context, uri)
            mp.prepare()
            true
        } catch (e: Exception) {
            false
        } finally {
            mp.release()
        }
    }

    fun nomeDoToque(context: Context, uri: Uri): String =
        runCatching { RingtoneManager.getRingtone(context, uri)?.getTitle(context) }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: Exportar.nomeDoArquivo(context, uri)

    /** Os sons que algum ajuste ainda usa. */
    fun emUso(d: Dados): Set<String> {
        val toques: List<Toque> = d.regras.map { it.toque } +
            listOf(d.ajustes.toquePadrao, d.ajustes.alarmeComeco.toque, d.ajustes.alarmeFim.toque)
        return (toques.map { it.som } + d.ajustes.meusSons).mapNotNull { (it as? SomRef.Arquivo)?.uri }.toSet()
    }

    /** Apaga cópias que ninguém usa mais. As de menos de um dia ficam: podem estar sendo escolhidas agora. */
    fun limpar(context: Context, d: Dados, agora: Long = System.currentTimeMillis()) {
        val usados = emUso(d)
        pasta(context).listFiles()?.forEach { f ->
            if (Uri.fromFile(f).toString() !in usados && agora - f.lastModified() > UM_DIA_MS) f.delete()
        }
    }
}
