package com.plantaoseguro.sirene

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.SomRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogoTest {

    @Test
    fun todo_som_tem_arquivo_e_nome_unico() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        for (s in Catalogo.sons) {
            contexto.resources.openRawResource(s.res).use { assertTrue(s.id, it.read() >= 0) }
        }
        assertEquals(Catalogo.sons.size, Catalogo.sons.map { it.id }.distinct().size)
        assertEquals(Catalogo.sons.size, Catalogo.sons.map { it.nome }.distinct().size)
        for (c in CategoriaSom.entries) assertTrue(c.name, Catalogo.sons.count { it.categoria == c } >= 4)
    }

    @Test
    fun gravacoes_e_eletronicos_lado_a_lado() {
        assertTrue(Catalogo.sons.count { it.gravado } >= 60)
        assertTrue(Catalogo.sons.count { !it.gravado } >= 20)
    }

    @Test
    fun sons_padrao_existem() {
        val a = Ajustes()
        for (som in listOf(a.toquePadrao.som, a.alarmeComeco.toque.som, a.alarmeFim.toque.som)) {
            val id = (som as SomRef.Embutido).id
            assertEquals(id, Catalogo.porId(id)!!.id)
        }
    }

    @Test
    fun som_que_saiu_vira_o_parecido() {
        // Todo som que já existiu ainda toca: ele mesmo ou o mais parecido.
        for (antigo in ANTIGOS) assertNotNull(antigo, Catalogo.porId(antigo))
        assertEquals("telefone_classico", Catalogo.porId("telefone_antigo")!!.id)
        assertNull(Catalogo.porId("nunca_existiu"))
    }

    private companion object {
        /** Todos os ids publicados na 4.0.0. */
        val ANTIGOS = listOf(
            "alarme_carro", "alarme_evacuar", "alarme_incendio", "alarme_reator", "alto_falante", "amanhecer", "arcade", "bipe_pager", "bipe_urgente", "bolhas", "bomba_infusao", "buzina_caminhao", "caixinha", "campainha_escola", "carrilhao", "chamada_enfermagem", "codigo_urgente", "comeco_contagem", "comeco_energia", "comeco_firme", "comeco_horizonte", "comeco_passo", "comeco_piano", "comeco_plantao", "comeco_sinos", "curto_atencao", "curto_corda", "curto_duplo", "curto_piano", "curto_ping", "curto_sucesso", "curto_tambor", "despertador_digital", "despertador_mecanico", "eletronico_arpejo", "eletronico_digital", "eletronico_laser", "elevador", "fim_apito", "fim_descanso", "fim_marimba", "fim_missao", "fim_noite", "fim_plantao", "fim_por_do_sol", "fim_violao", "flauta_calma", "gota", "harpa", "interfone", "madeira", "marimba_alegre", "monitor_bipe", "nave", "passaros", "piano_manha", "progressivo_bipes", "progressivo_metais", "progressivo_sinos", "progressivo_sirene", "progressivo_tambores", "pulso_grave", "radar", "robo", "sintetizador_noite", "sirene_aerea", "sirene_ambulancia", "sirene_bombeiro", "sirene_classica", "sirene_europeia", "sirene_longa", "sirene_navio", "sirene_phaser", "sirene_policia", "sirene_rapida", "sirene_whoop", "sonar", "telefone_antigo", "tigela", "vidro"
        )
    }
}
