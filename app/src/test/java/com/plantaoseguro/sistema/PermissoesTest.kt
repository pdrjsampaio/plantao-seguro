package com.plantaoseguro.sistema

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.util.ReflectionHelpers

@RunWith(AndroidJUnit4::class)
class PermissoesTest {

    private val contexto: Context = ApplicationProvider.getApplicationContext()

    private fun decidir(
        sdk: Int = 35, escuta: Boolean = false, op: Boolean? = null, feito: Boolean = false,
        viu: Boolean = false, tentou: Boolean = false, xiaomi: Boolean = false
    ) = Permissoes.decidirRestritas(sdk, escuta, op, feito, viu, tentou, xiaomi)

    @Test
    fun restritas_so_dao_check_com_prova_ou_quando_a_pessoa_marca() {
        assertEquals(EstadoRestritas.NAO_PRECISA, decidir(sdk = 32))
        assertEquals(EstadoRestritas.FALTA, decidir(op = false))
        assertEquals(EstadoRestritas.FALTA, decidir(op = null))
        // Viu faltar e depois virou permitido: é prova.
        assertEquals(EstadoRestritas.LIBERADA, decidir(op = true, viu = true))
        assertEquals(EstadoRestritas.LIBERADA, decidir(op = false, feito = true))
        assertEquals(EstadoRestritas.LIBERADA, decidir(escuta = true))
        // "Permitido" logo de cara não prova nada na Xiaomi nem depois de uma negativa.
        assertEquals(EstadoRestritas.FALTA, decidir(op = true, xiaomi = true))
        assertEquals(EstadoRestritas.FALTA, decidir(op = true, tentou = true))
        assertEquals(EstadoRestritas.NAO_PRECISA, decidir(op = true))
    }

    @Test
    fun nao_pausar_na_xiaomi_depende_da_marca() {
        ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "Xiaomi")
        try {
            assertFalse(Permissoes.ok(contexto, Requisito.SEM_PAUSA, emptySet()))
            assertTrue(Permissoes.ok(contexto, Requisito.SEM_PAUSA, setOf(Permissoes.FEITO_SEM_PAUSA)))
        } finally {
            ReflectionHelpers.setStaticField(android.os.Build::class.java, "MANUFACTURER", "robolectric")
        }
    }

    @Test
    fun bateria_nao_se_repete_nos_ajustes_do_celular() {
        for (f in listOf(Fabricante.XIAOMI, Fabricante.MOTOROLA, Fabricante.OUTRO)) {
            assertTrue(f.name, Permissoes.dicas(contexto, f).none { "ateria" in it.titulo })
        }
    }

    @Test
    fun dica_marcada_conta_como_feita() {
        val d = Permissoes.dicas(contexto, Fabricante.XIAOMI).first()
        assertTrue(Permissoes.feita(contexto, d, setOf(Permissoes.chave(d))))
        val semOps = Permissoes.dicas(contexto, Fabricante.SAMSUNG).first()
        assertFalse(Permissoes.feita(contexto, semOps, emptySet()))
    }
}
