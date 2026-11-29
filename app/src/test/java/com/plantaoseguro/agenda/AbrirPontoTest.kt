package com.plantaoseguro.agenda

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.plantaoseguro.Grafo
import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.AlarmePlantao
import com.plantaoseguro.modelo.Plantao
import com.plantaoseguro.modelo.TipoAgenda
import com.plantaoseguro.modelo.Toque
import com.plantaoseguro.servico.AbrirPontoActivity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/** O app do ponto escolhido abre quando o plantão começa (e só quando deve). */
@RunWith(AndroidJUnit4::class)
class AbrirPontoTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var grafo: Grafo

    @Before
    fun preparar() {
        app.filesDir.listFiles()?.forEach { it.deleteRecursively() }
        val tela = ComponentName("br.ponto", "br.ponto.Inicio")
        shadowOf(app.packageManager).addActivityIfNotPresent(tela)
        shadowOf(app.packageManager).addIntentFilterForActivity(
            tela, IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        )
        grafo = Grafo(app)
    }

    private fun configurar(alarme: Boolean, ponto: String? = "br.ponto", p: (Plantao) -> Plantao = { it }) = runBlocking {
        val agora = System.currentTimeMillis()
        val plantao = p(Plantao(id = "p", nome = "Noturno", tipo = TipoAgenda.UNICO, inicioMs = agora - 5_000, fimMs = agora + 3_600_000))
        grafo.repo.atualizar {
            it.copy(
                plantoes = listOf(plantao),
                ajustes = Ajustes(boasVindasConcluida = true, appPonto = ponto, alarmeComeco = AlarmePlantao(ligado = alarme, toque = Toque(tocarSom = false)))
            )
        }
        grafo.coordenador.sincronizar("horário do plantão")
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun abriu(): String? = generateSequence { shadowOf(app).nextStartedActivity }
        .mapNotNull { it.component?.className }.firstOrNull { it == AbrirPontoActivity::class.java.name }

    @Test
    fun sem_alarme_abre_na_hora_e_uma_vez_so() {
        configurar(alarme = false)
        assertNotNull(abriu())
        runBlocking { grafo.coordenador.sincronizar("app aberto") }
        assertNull(abriu())
    }

    @Test
    fun com_alarme_abre_so_depois_de_parar() {
        configurar(alarme = true)
        assertNull(abriu())
        assertEquals(true, grafo.central.confirmar("Parar"))
        shadowOf(Looper.getMainLooper()).idle()
        assertNotNull(abriu())
    }

    @Test
    fun parar_sem_abrir_o_ponto() {
        configurar(alarme = true)
        grafo.central.confirmar("Parar", abrirPonto = false)
        shadowOf(Looper.getMainLooper()).idle()
        assertNull(abriu())
    }

    @Test
    fun alarme_que_para_sozinho_nao_abre() {
        configurar(alarme = true)
        grafo.central.tempoEsgotado()
        shadowOf(Looper.getMainLooper()).idle()
        assertNull(abriu())
    }

    @Test
    fun nao_abre_sem_app_escolhido_nem_com_a_opcao_desligada() {
        configurar(alarme = false, ponto = null)
        assertNull(abriu())
        configurar(alarme = false) { it.copy(id = "q", abrirPonto = false) }
        assertNull(abriu())
    }

    @Test
    fun comecar_agora_tambem_abre() {
        runBlocking {
            grafo.repo.atualizar { it.copy(ajustes = Ajustes(boasVindasConcluida = true, appPonto = "br.ponto")) }
            grafo.coordenador.comecarAgora(60)
        }
        assertNotNull(abriu())
    }

    @Test
    fun plantao_com_alarme_desligado_nao_toca() {
        configurar(alarme = true) { it.copy(alarme = false) }
        assertNull(grafo.central.tocando.value)
    }
}
