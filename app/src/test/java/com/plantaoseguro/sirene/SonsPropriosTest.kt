package com.plantaoseguro.sirene

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.plantaoseguro.modelo.Ajustes
import com.plantaoseguro.modelo.Dados
import com.plantaoseguro.modelo.SomRef
import com.plantaoseguro.modelo.Toque
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.ByteArrayInputStream
import java.io.File

@RunWith(AndroidJUnit4::class)
class SonsPropriosTest {

    private val contexto: Context = ApplicationProvider.getApplicationContext()
    private val uri = Uri.parse("content://musica/1")
    private val pasta get() = File(contexto.filesDir, "sons-proprios")

    private fun musica(bytes: ByteArray) {
        shadowOf(contexto.contentResolver).registerInputStreamSupplier(uri) { ByteArrayInputStream(bytes) }
    }

    @Test
    fun guarda_uma_copia_que_toca() {
        musica(byteArrayOf(1, 2, 3))
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(1_000, 0) }
        val som = SonsProprios.guardar(contexto, uri, "Minha música") as SomRef.Arquivo
        assertEquals("Minha música", som.nome)
        val copia = File(Uri.parse(som.uri).path!!)
        assertArrayEquals(byteArrayOf(1, 2, 3), copia.readBytes())
    }

    @Test
    fun arquivo_que_nao_toca_e_recusado_sem_deixar_sobra() {
        musica(byteArrayOf(9))
        ShadowMediaPlayer.setMediaInfoProvider { null }
        for (d in listOf(DataSource.toDataSource(contexto, uri))) {
            ShadowMediaPlayer.addException(d, java.io.IOException("não é áudio"))
        }
        assertNull(SonsProprios.guardar(contexto, uri, "Foto"))
        assertTrue(pasta.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun limpeza_so_apaga_copia_antiga_e_sem_uso() {
        pasta.mkdirs()
        val usada = File(pasta, "usada").apply { writeText("a"); setLastModified(0) }
        val sobra = File(pasta, "sobra").apply { writeText("b"); setLastModified(0) }
        val nova = File(pasta, "nova").apply { writeText("c") }
        val d = Dados(ajustes = Ajustes(toquePadrao = Toque(som = SomRef.Arquivo(Uri.fromFile(usada).toString(), "x"))))
        SonsProprios.limpar(contexto, d)
        assertTrue(usada.exists())
        assertFalse(sobra.exists())
        assertTrue(nova.exists())
    }
}
