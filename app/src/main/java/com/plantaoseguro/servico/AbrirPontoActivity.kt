package com.plantaoseguro.servico

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.plantaoseguro.PlantaoApp
import com.plantaoseguro.sistema.Apps

/**
 * Tela invisível que abre o app do ponto escolhido. Com o celular bloqueado,
 * pede o desbloqueio primeiro. Só abre o app guardado nos ajustes.
 */
class AbrirPontoActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.getBooleanExtra(EXTRA_PARAR, false)) {
            (application as PlantaoApp).grafo.central.confirmar("Você parou e abriu o ponto pela notificação", abrirPonto = false)
        }
        val km = getSystemService(KeyguardManager::class.java)
        if (!km.isKeyguardLocked) {
            abrirEFechar()
            return
        }
        km.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
            override fun onDismissSucceeded() = abrirEFechar()
            override fun onDismissCancelled() = finish()
            override fun onDismissError() = finish()
        })
    }

    private fun abrirEFechar() {
        val grafo = (application as PlantaoApp).grafo
        val pacote = grafo.repo.dados.value.ajustes.appPonto
        if (pacote != null && Apps.abrir(this, pacote)) grafo.notificador.limparPonto()
        finish()
    }

    companion object {
        private const val EXTRA_PARAR = "parar"

        /** Com [parar], também para o alarme que estiver tocando. */
        fun intent(context: Context, parar: Boolean = false): Intent =
            Intent(context, AbrirPontoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra(EXTRA_PARAR, parar)

        /** O Android pode barrar em silêncio; por isso a notificação fica sempre lá. */
        fun abrir(context: Context) {
            try {
                context.startActivity(intent(context))
            } catch (e: Exception) {
                Log.w("PlantaoSeguro", "O Android não deixou abrir o app do ponto", e)
            }
        }
    }
}
