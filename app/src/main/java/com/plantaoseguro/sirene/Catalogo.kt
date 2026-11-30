package com.plantaoseguro.sirene

import android.content.Context
import android.media.RingtoneManager
import androidx.annotation.RawRes
import com.plantaoseguro.R
import com.plantaoseguro.modelo.SomRef

enum class CategoriaSom(val titulo: String, val curto: String) {
    SIRENE("Sirenes de emergência", "Sirenes"),
    INTENSO("Alarmes fortes", "Fortes"),
    HOSPITALAR("Estilo hospitalar", "Hospital"),
    COMECO("Para começar o plantão", "Começo"),
    FIM("Para terminar o plantão", "Fim"),
    DESPERTAR("Despertar com calma", "Despertar"),
    ELETRONICO("Eletrônicos", "Eletrônicos"),
    PROGRESSIVO("Vão ficando mais fortes", "Crescentes"),
    DISCRETO("Discretos", "Discretos"),
    CURTO("Toques curtos", "Curtos")
}

data class SomEmbutido(
    val id: String,
    val nome: String,
    val descricao: String,
    val categoria: CategoriaSom,
    @RawRes val res: Int
)

/**
 * Sons que vêm dentro do app: gravações reais de domínio público ou CC0
 * (docs/licencas/sons.md) e algumas melodias geradas para o projeto
 * (ferramentas/sons). Todos podem ser distribuídos.
 */
object Catalogo {

    val sons: List<SomEmbutido> = listOf(
        SomEmbutido("sirene_classica", "Sirene de viatura", "Dois tons rápidos, forte", CategoriaSom.SIRENE, R.raw.sirene_classica),
        SomEmbutido("sirene_aerea", "Sirene de guerra", "Sobe e desce, gravação real", CategoriaSom.SIRENE, R.raw.sirene_aerea),
        SomEmbutido("sirene_continua", "Sirene de guerra contínua", "Um tom só, sustentado", CategoriaSom.SIRENE, R.raw.sirene_continua),
        SomEmbutido("sirene_alerta", "Alerta nacional", "Sirene de rua de alerta à população", CategoriaSom.SIRENE, R.raw.sirene_alerta),
        SomEmbutido("sirene_ambulancia", "Ambulância", "Três tons com pausa", CategoriaSom.SIRENE, R.raw.sirene_ambulancia),
        SomEmbutido("sirene_policia", "Polícia", "Dois tons alternados", CategoriaSom.SIRENE, R.raw.sirene_policia),
        SomEmbutido("sirene_policia2", "Polícia passando", "A mesma sirene, de outro carro", CategoriaSom.SIRENE, R.raw.sirene_policia2),
        SomEmbutido("sirene_bombeiro", "Bombeiro", "Sirene de motor de quartel", CategoriaSom.SIRENE, R.raw.sirene_bombeiro),
        SomEmbutido("sirene_veiculo", "Sirene de carro", "Viatura na rua", CategoriaSom.SIRENE, R.raw.sirene_veiculo),
        SomEmbutido("sirene_navio", "Buzina de navio", "Grave e longa", CategoriaSom.SIRENE, R.raw.sirene_navio),
        SomEmbutido("sirene_navio2", "Apito de navio", "Grave, mais demorado", CategoriaSom.SIRENE, R.raw.sirene_navio2),
        SomEmbutido("alarme_evacuar", "Evacuação", "Alarme de prédio, sem parar", CategoriaSom.INTENSO, R.raw.alarme_evacuar),
        SomEmbutido("alarme_evacuar2", "Evacuação curta", "O mesmo alarme, outro trecho", CategoriaSom.INTENSO, R.raw.alarme_evacuar2),
        SomEmbutido("alarme_evacuar3", "Evacuação grave", "Mais fechado", CategoriaSom.INTENSO, R.raw.alarme_evacuar3),
        SomEmbutido("alarme_incendio", "Alarme de incêndio", "Três toques e uma pausa", CategoriaSom.INTENSO, R.raw.alarme_incendio),
        SomEmbutido("alarme_sirene_predio", "Alarme de prédio", "Tom contínuo e forte", CategoriaSom.INTENSO, R.raw.alarme_sirene_predio),
        SomEmbutido("alarme_fumaca", "Detector de fumaça", "Bipes agudos", CategoriaSom.INTENSO, R.raw.alarme_fumaca),
        SomEmbutido("alarme_fumaca2", "Detector de fumaça forte", "Bipes agudos mais juntos", CategoriaSom.INTENSO, R.raw.alarme_fumaca2),
        SomEmbutido("alarme_gas", "Detector de gás", "Quatro bipes agudos", CategoriaSom.INTENSO, R.raw.alarme_gas),
        SomEmbutido("alarme_piezo", "Alarme eletrônico", "Agudo e insistente", CategoriaSom.INTENSO, R.raw.alarme_piezo),
        SomEmbutido("buzina_eletronica", "Cigarra", "Zumbido eletrônico forte", CategoriaSom.INTENSO, R.raw.buzina_eletronica),
        SomEmbutido("buzina_eletronica2", "Cigarra dupla", "Zumbido eletrônico em pulsos", CategoriaSom.INTENSO, R.raw.buzina_eletronica2),
        SomEmbutido("despertador_mecanico", "Despertador de corda", "Martelinho no sino", CategoriaSom.INTENSO, R.raw.despertador_mecanico),
        SomEmbutido("despertador_corda", "Despertador curto", "Toque curto de corda", CategoriaSom.INTENSO, R.raw.despertador_corda),
        SomEmbutido("despertador_longo", "Despertador longo", "Toque de corda sem parar", CategoriaSom.INTENSO, R.raw.despertador_longo),
        SomEmbutido("despertador_digital", "Relógio digital", "Bipes de relógio de pulso", CategoriaSom.INTENSO, R.raw.despertador_digital),
        SomEmbutido("campainha_escola", "Campainha industrial", "Sino elétrico", CategoriaSom.INTENSO, R.raw.campainha_escola),
        SomEmbutido("passagem_nivel", "Passagem de trem", "Sino de cancela", CategoriaSom.INTENSO, R.raw.passagem_nivel),
        SomEmbutido("bipe_pager", "Pager", "Bipe de pager antigo", CategoriaSom.HOSPITALAR, R.raw.bipe_pager),
        SomEmbutido("pager_texto", "Pager insistente", "Bipes de pager com mensagem", CategoriaSom.HOSPITALAR, R.raw.pager_texto),
        SomEmbutido("monitor_bipe", "Monitor cardíaco", "Um bipe por batida", CategoriaSom.HOSPITALAR, R.raw.monitor_bipe),
        SomEmbutido("eletrocardiograma", "Eletrocardiograma", "Batimento regular", CategoriaSom.HOSPITALAR, R.raw.eletrocardiograma),
        SomEmbutido("parada_cardiaca", "Parada cardíaca", "Bipes e o tom contínuo", CategoriaSom.HOSPITALAR, R.raw.parada_cardiaca),
        SomEmbutido("parada_cardiaca2", "Parada cardíaca grave", "Tom mais grave", CategoriaSom.HOSPITALAR, R.raw.parada_cardiaca2),
        SomEmbutido("interfone", "Interfone", "Chamada de porta", CategoriaSom.HOSPITALAR, R.raw.interfone),
        SomEmbutido("chamada_enfermagem", "Chamada de enfermagem", "Dim-dom", CategoriaSom.HOSPITALAR, R.raw.chamada_enfermagem),
        SomEmbutido("campainha_porta", "Campainha de porta", "Toque de casa", CategoriaSom.HOSPITALAR, R.raw.campainha_porta),
        SomEmbutido("elevador", "Elevador", "Um sino só", CategoriaSom.HOSPITALAR, R.raw.elevador),
        SomEmbutido("alto_falante", "Aviso no alto-falante", "Notas antes do anúncio", CategoriaSom.HOSPITALAR, R.raw.alto_falante),
        SomEmbutido("comeco_plantao", "Nascer do dia", "Melodia que sobe, macia e clara", CategoriaSom.COMECO, R.raw.comeco_plantao),
        SomEmbutido("comeco_horizonte", "Horizonte", "Acordes largos com sinos", CategoriaSom.COMECO, R.raw.comeco_horizonte),
        SomEmbutido("comeco_piano", "Piano de abertura", "Acordes que se abrem", CategoriaSom.COMECO, R.raw.comeco_piano),
        SomEmbutido("sirene_fabrica", "Sirene de fábrica", "A que chama para o turno", CategoriaSom.COMECO, R.raw.sirene_fabrica),
        SomEmbutido("gongo_forte", "Gongo", "Uma batida forte", CategoriaSom.COMECO, R.raw.gongo_forte),
        SomEmbutido("fim_plantao", "Fim de tarde", "Melodia que desce e descansa", CategoriaSom.FIM, R.raw.fim_plantao),
        SomEmbutido("fim_por_do_sol", "Pôr do sol", "Violão macio", CategoriaSom.FIM, R.raw.fim_por_do_sol),
        SomEmbutido("fim_noite", "Boa noite", "Sinos suaves", CategoriaSom.FIM, R.raw.fim_noite),
        SomEmbutido("relogio_parede", "Relógio de parede", "Duas badaladas", CategoriaSom.FIM, R.raw.relogio_parede),
        SomEmbutido("sinos_igreja", "Sinos de igreja", "Quatro sinos", CategoriaSom.FIM, R.raw.sinos_igreja),
        SomEmbutido("passaros", "Pássaros", "Canto de manhã cedo", CategoriaSom.DESPERTAR, R.raw.passaros),
        SomEmbutido("passaros_manha", "Bosque", "Pássaros acordando", CategoriaSom.DESPERTAR, R.raw.passaros_manha),
        SomEmbutido("galo", "Galo", "Canto de galo", CategoriaSom.DESPERTAR, R.raw.galo),
        SomEmbutido("gongo_suave", "Gongo suave", "Batida macia e longa", CategoriaSom.DESPERTAR, R.raw.gongo_suave),
        SomEmbutido("harpa", "Harpa", "Cordas subindo", CategoriaSom.DESPERTAR, R.raw.harpa),
        SomEmbutido("piano_manha", "Piano da manhã", "Arpejos tranquilos", CategoriaSom.DESPERTAR, R.raw.piano_manha),
        SomEmbutido("caixinha", "Caixinha de música", "Melodia delicada", CategoriaSom.DESPERTAR, R.raw.caixinha),
        SomEmbutido("radar", "Radar", "Pulso com eco", CategoriaSom.ELETRONICO, R.raw.radar),
        SomEmbutido("sonar_agudo", "Radar agudo", "Pulso com eco, mais fino", CategoriaSom.ELETRONICO, R.raw.sonar_agudo),
        SomEmbutido("robo", "Robô", "Voz de máquina", CategoriaSom.ELETRONICO, R.raw.robo),
        SomEmbutido("robo2", "Robô curto", "Estalos de máquina", CategoriaSom.ELETRONICO, R.raw.robo2),
        SomEmbutido("progressivo_guerra", "Sirene de guerra crescente", "Começa longe e vem chegando", CategoriaSom.PROGRESSIVO, R.raw.progressivo_guerra),
        SomEmbutido("progressivo_evacuar", "Evacuação crescente", "Começa baixo e aperta", CategoriaSom.PROGRESSIVO, R.raw.progressivo_evacuar),
        SomEmbutido("progressivo_despertador", "Despertador crescente", "Corda que vai ficando forte", CategoriaSom.PROGRESSIVO, R.raw.progressivo_despertador),
        SomEmbutido("progressivo_pager", "Pager crescente", "Bipes cada vez mais altos", CategoriaSom.PROGRESSIVO, R.raw.progressivo_pager),
        SomEmbutido("sonar", "Sonar", "Um sinal com eco", CategoriaSom.DISCRETO, R.raw.sonar),
        SomEmbutido("sinos_vento", "Sinos de vento", "Toque leve", CategoriaSom.DISCRETO, R.raw.sinos_vento),
        SomEmbutido("sinos_borboleta", "Sininhos", "Brilho rápido", CategoriaSom.DISCRETO, R.raw.sinos_borboleta),
        SomEmbutido("passarinho", "Passarinho", "Um canto curto", CategoriaSom.DISCRETO, R.raw.passarinho),
        SomEmbutido("curto_aviso", "Aviso", "Um toque claro", CategoriaSom.CURTO, R.raw.curto_aviso),
        SomEmbutido("curto_aviso2", "Aviso duplo", "Duas notas rápidas", CategoriaSom.CURTO, R.raw.curto_aviso2),
        SomEmbutido("curto_ideia", "Ideia", "Brilho curto", CategoriaSom.CURTO, R.raw.curto_ideia),
        SomEmbutido("curto_bronze", "Sino de bronze", "Uma batida", CategoriaSom.CURTO, R.raw.curto_bronze),
        SomEmbutido("curto_buzina", "Cigarra curta", "Um zumbido rápido", CategoriaSom.CURTO, R.raw.curto_buzina)
    )

    /** Sons que existiam até a 4.0.0 e o parente mais próximo de agora. */
    private val antigos = mapOf(
        "sirene_rapida" to "sirene_ambulancia", "sirene_europeia" to "sirene_policia", "sirene_longa" to "sirene_alerta",
        "sirene_whoop" to "alarme_evacuar", "sirene_phaser" to "sirene_policia2", "alarme_carro" to "sirene_veiculo",
        "alarme_reator" to "alarme_sirene_predio", "buzina_caminhao" to "sirene_navio2", "bipe_urgente" to "alarme_fumaca",
        "telefone_antigo" to "despertador_mecanico", "codigo_urgente" to "parada_cardiaca", "bomba_infusao" to "eletrocardiograma",
        "comeco_energia" to "comeco_plantao", "comeco_sinos" to "comeco_horizonte", "comeco_firme" to "sirene_fabrica",
        "comeco_contagem" to "gongo_forte", "comeco_passo" to "comeco_plantao", "fim_missao" to "fim_plantao",
        "fim_violao" to "fim_por_do_sol", "fim_descanso" to "fim_noite", "fim_marimba" to "fim_plantao", "fim_apito" to "relogio_parede",
        "amanhecer" to "passaros", "marimba_alegre" to "caixinha", "flauta_calma" to "harpa", "tigela" to "gongo_suave",
        "nave" to "radar", "arcade" to "robo", "pulso_grave" to "sonar_agudo", "sintetizador_noite" to "radar",
        "eletronico_arpejo" to "robo", "eletronico_laser" to "robo2", "eletronico_digital" to "robo",
        "progressivo_bipes" to "progressivo_pager", "progressivo_sirene" to "progressivo_guerra", "progressivo_sinos" to "progressivo_despertador",
        "progressivo_tambores" to "progressivo_evacuar", "progressivo_metais" to "progressivo_evacuar",
        "carrilhao" to "sinos_vento", "gota" to "sinos_borboleta", "madeira" to "passarinho", "vidro" to "sinos_vento", "bolhas" to "sinos_borboleta",
        "curto_ping" to "curto_aviso", "curto_duplo" to "curto_aviso2", "curto_atencao" to "curto_ideia", "curto_sucesso" to "curto_ideia",
        "curto_piano" to "curto_bronze", "curto_corda" to "curto_aviso2", "curto_tambor" to "curto_buzina"
    )

    val padrao: SomEmbutido get() = sons.first()

    fun porId(id: String): SomEmbutido? = (antigos[id] ?: id).let { atual -> sons.firstOrNull { it.id == atual } }

    fun nome(som: SomRef): String = when (som) {
        is SomRef.Embutido -> porId(som.id)?.nome ?: padrao.nome
        is SomRef.Sistema -> som.nome
        is SomRef.Arquivo -> som.nome
    }

    /** De onde vem o som, para mostrar acima do nome. */
    fun origem(som: SomRef): String = when (som) {
        is SomRef.Embutido -> (porId(som.id) ?: padrao).categoria.titulo
        is SomRef.Sistema -> "Toque de alarme do celular"
        is SomRef.Arquivo -> "Arquivo seu"
    }

    fun descricao(som: SomRef): String = when (som) {
        is SomRef.Embutido -> (porId(som.id) ?: padrao).descricao
        is SomRef.Sistema -> "Instalado no celular. Em outro aparelho, toca o som padrão."
        is SomRef.Arquivo -> if (som.uri.startsWith("file:")) "Escolhido por você e guardado no app." else "Se o arquivo for apagado, toca o som padrão."
    }

    /** Toques de alarme instalados no celular. Rode fora da thread principal. */
    fun alarmesDoCelular(context: Context): List<SomRef.Sistema> = try {
        val rm = RingtoneManager(context).apply { setType(RingtoneManager.TYPE_ALARM) }
        val cursor = rm.cursor
        val lista = ArrayList<SomRef.Sistema>()
        while (cursor.moveToNext()) {
            val titulo = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX) ?: continue
            val uri = rm.getRingtoneUri(cursor.position) ?: continue
            lista += SomRef.Sistema(uri.toString(), titulo)
        }
        lista.distinctBy { it.uri }
    } catch (e: Exception) {
        emptyList()
    }
}
