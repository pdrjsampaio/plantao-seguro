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
    TOQUE("Toques de celular", "Toques"),
    COMECO("Para começar o plantão", "Começo"),
    FIM("Para terminar o plantão", "Fim"),
    DESPERTAR("Despertar com calma", "Despertar"),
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
) {
    /** Gravação de verdade; senão, som eletrônico feito para o projeto. */
    val gravado: Boolean get() = id in GRAVADOS
}

/** Os sons que são gravações (ferramentas/sons/preparar_gravacoes.py). */
private val GRAVADOS = setOf(
    "alarme_evacuar", "alarme_incendio", "alto_falante", "android_argon", "android_awaken", "android_bounce", "android_carbon", "android_gallop", "android_helium", "android_krypton", "android_neon", "android_orbit", "android_osmium", "android_oxygen", "android_platinum", "android_rise", "android_sway", "android_timing", "aviso_dim_dim", "aviso_ding", "aviso_fanfarra", "aviso_floreio", "aviso_sininho", "bipe_pager", "campainha_casa", "campainha_porta", "chamada_enfermagem", "curto_aviso", "curto_aviso2", "curto_bronze", "despertador_longo", "despertador_mecanico", "despertador_simples", "eletrocardiograma", "galo", "gongo_forte", "gongo_suave", "guitarra_comeco", "guitarra_fim", "marimba_subida", "monitor_bipe", "orquestra", "orquestra_curta", "passaros", "piano_vitoria", "praia", "progressivo_evacuar", "progressivo_guerra", "relogio_parede", "sino_balcao", "sinos_de_vento", "sinos_igreja", "sirene_aerea", "sirene_alerta", "sirene_ambulancia", "sirene_bombeiro", "sirene_classica", "sirene_fabrica", "sirene_navio", "sirene_policia", "sonar", "telefone_classico", "telefone_moderno", "toque_atria", "toque_callisto", "toque_ganymede", "toque_luna", "toque_oberon", "toque_sedna", "toque_titania", "violao_comeco", "violao_fim"
)

/**
 * Sons que vêm dentro do app: gravações reais de domínio público ou CC0
 * (docs/licencas/sons.md) e algumas melodias geradas para o projeto
 * (ferramentas/sons). Todos podem ser distribuídos.
 */
object Catalogo {

    val sons: List<SomEmbutido> = listOf(
        SomEmbutido("sirene_aerea", "Sirene de guerra", "Sobe e desce, gravação real", CategoriaSom.SIRENE, R.raw.sirene_aerea),
        SomEmbutido("sirene_classica", "Sirene de viatura", "Dois tons rápidos, forte", CategoriaSom.SIRENE, R.raw.sirene_classica),
        SomEmbutido("sirene_ambulancia", "Ambulância", "Três tons com pausa", CategoriaSom.SIRENE, R.raw.sirene_ambulancia),
        SomEmbutido("sirene_policia", "Polícia", "Dois tons alternados", CategoriaSom.SIRENE, R.raw.sirene_policia),
        SomEmbutido("sirene_bombeiro", "Bombeiro", "Sirene de motor de quartel", CategoriaSom.SIRENE, R.raw.sirene_bombeiro),
        SomEmbutido("sirene_alerta", "Alerta nacional", "Sirene de rua de alerta à população", CategoriaSom.SIRENE, R.raw.sirene_alerta),
        SomEmbutido("sirene_fabrica", "Sirene de fábrica", "A que chama para o turno", CategoriaSom.SIRENE, R.raw.sirene_fabrica),
        SomEmbutido("sirene_navio", "Buzina de navio", "Grave e longa", CategoriaSom.SIRENE, R.raw.sirene_navio),
        SomEmbutido("sirene_classica_eletronico", "Sirene eletrônica", "Sobe e desce devagar", CategoriaSom.SIRENE, R.raw.sirene_classica_eletronico),
        SomEmbutido("sirene_europeia", "Sirene de dois tons", "Alterna entre duas notas", CategoriaSom.SIRENE, R.raw.sirene_europeia),
        SomEmbutido("alarme_evacuar", "Evacuação", "Alarme de prédio, sem parar", CategoriaSom.INTENSO, R.raw.alarme_evacuar),
        SomEmbutido("alarme_incendio", "Alarme de incêndio", "Três toques e uma pausa", CategoriaSom.INTENSO, R.raw.alarme_incendio),
        SomEmbutido("despertador_mecanico", "Despertador de corda", "Martelinho no sino", CategoriaSom.INTENSO, R.raw.despertador_mecanico),
        SomEmbutido("despertador_longo", "Despertador longo", "Toque de corda sem parar", CategoriaSom.INTENSO, R.raw.despertador_longo),
        SomEmbutido("despertador_simples", "Despertador", "Campainha de despertador", CategoriaSom.INTENSO, R.raw.despertador_simples),
        SomEmbutido("telefone_classico", "Telefone antigo", "Campainha de telefone fixo", CategoriaSom.INTENSO, R.raw.telefone_classico),
        SomEmbutido("telefone_moderno", "Telefone", "Toque de telefone", CategoriaSom.INTENSO, R.raw.telefone_moderno),
        SomEmbutido("android_krypton", "Krypton", "Alarme do Android, ritmado", CategoriaSom.INTENSO, R.raw.android_krypton),
        SomEmbutido("android_timing", "Timing", "Alarme do Android, bipes de relógio", CategoriaSom.INTENSO, R.raw.android_timing),
        SomEmbutido("bipe_pager", "Pager", "Bipe de pager antigo", CategoriaSom.HOSPITALAR, R.raw.bipe_pager),
        SomEmbutido("monitor_bipe", "Monitor cardíaco", "Um bipe por batida", CategoriaSom.HOSPITALAR, R.raw.monitor_bipe),
        SomEmbutido("eletrocardiograma", "Eletrocardiograma", "Batimento regular", CategoriaSom.HOSPITALAR, R.raw.eletrocardiograma),
        SomEmbutido("chamada_enfermagem", "Chamada de enfermagem", "Dim-dom", CategoriaSom.HOSPITALAR, R.raw.chamada_enfermagem),
        SomEmbutido("chamada_enfermagem_eletronico", "Dim-dom eletrônico", "Dois tons, suave", CategoriaSom.HOSPITALAR, R.raw.chamada_enfermagem_eletronico),
        SomEmbutido("alto_falante", "Aviso no alto-falante", "Notas antes do anúncio", CategoriaSom.HOSPITALAR, R.raw.alto_falante),
        SomEmbutido("campainha_casa", "Campainha", "Dim-dom de porta", CategoriaSom.HOSPITALAR, R.raw.campainha_casa),
        SomEmbutido("sino_balcao", "Sino de balcão", "Um toque de recepção", CategoriaSom.HOSPITALAR, R.raw.sino_balcao),
        SomEmbutido("campainha_porta", "Campainha de porta", "Toque de casa", CategoriaSom.HOSPITALAR, R.raw.campainha_porta),
        SomEmbutido("toque_atria", "Atria", "Toque do Android, melodia leve", CategoriaSom.TOQUE, R.raw.toque_atria),
        SomEmbutido("toque_luna", "Luna", "Toque do Android, calmo", CategoriaSom.TOQUE, R.raw.toque_luna),
        SomEmbutido("toque_titania", "Titania", "Toque do Android, animado", CategoriaSom.TOQUE, R.raw.toque_titania),
        SomEmbutido("toque_oberon", "Oberon", "Toque do Android, curto", CategoriaSom.TOQUE, R.raw.toque_oberon),
        SomEmbutido("toque_ganymede", "Ganymede", "Toque do Android, grave", CategoriaSom.TOQUE, R.raw.toque_ganymede),
        SomEmbutido("toque_callisto", "Callisto", "Toque do Android, eletrônico", CategoriaSom.TOQUE, R.raw.toque_callisto),
        SomEmbutido("toque_sedna", "Sedna", "Toque do Android, notas rápidas", CategoriaSom.TOQUE, R.raw.toque_sedna),
        SomEmbutido("android_oxygen", "Oxygen", "Alarme do Android, bipes suaves", CategoriaSom.TOQUE, R.raw.android_oxygen),
        SomEmbutido("android_osmium", "Osmium", "Alarme do Android, sininho", CategoriaSom.TOQUE, R.raw.android_osmium),
        SomEmbutido("orquestra", "Orquestra", "Metais anunciando", CategoriaSom.COMECO, R.raw.orquestra),
        SomEmbutido("orquestra_curta", "Orquestra curta", "Um floreio de metais", CategoriaSom.COMECO, R.raw.orquestra_curta),
        SomEmbutido("marimba_subida", "Marimba subindo", "Notas que sobem", CategoriaSom.COMECO, R.raw.marimba_subida),
        SomEmbutido("violao_comeco", "Violão animado", "Acorde de violão", CategoriaSom.COMECO, R.raw.violao_comeco),
        SomEmbutido("guitarra_comeco", "Guitarra", "Acorde de guitarra", CategoriaSom.COMECO, R.raw.guitarra_comeco),
        SomEmbutido("aviso_fanfarra", "Fanfarra curta", "Toque de vitória", CategoriaSom.COMECO, R.raw.aviso_fanfarra),
        SomEmbutido("android_rise", "Rise", "Alarme do Android que vai subindo", CategoriaSom.COMECO, R.raw.android_rise),
        SomEmbutido("android_awaken", "Awaken", "Alarme do Android, desperta aos poucos", CategoriaSom.COMECO, R.raw.android_awaken),
        SomEmbutido("comeco_plantao", "Nascer do dia", "Melodia que sobe, macia e clara", CategoriaSom.COMECO, R.raw.comeco_plantao),
        SomEmbutido("comeco_horizonte", "Horizonte", "Acordes largos com sinos", CategoriaSom.COMECO, R.raw.comeco_horizonte),
        SomEmbutido("comeco_piano", "Piano de abertura", "Acordes que se abrem", CategoriaSom.COMECO, R.raw.comeco_piano),
        SomEmbutido("comeco_sinos", "Sinos subindo", "Notas claras que sobem", CategoriaSom.COMECO, R.raw.comeco_sinos),
        SomEmbutido("gongo_forte", "Gongo", "Uma batida forte", CategoriaSom.COMECO, R.raw.gongo_forte),
        SomEmbutido("piano_vitoria", "Piano de missão cumprida", "Acordes de vitória", CategoriaSom.FIM, R.raw.piano_vitoria),
        SomEmbutido("violao_fim", "Violão de fim", "Acorde que repousa", CategoriaSom.FIM, R.raw.violao_fim),
        SomEmbutido("guitarra_fim", "Guitarra de fim", "Acorde que fecha", CategoriaSom.FIM, R.raw.guitarra_fim),
        SomEmbutido("aviso_floreio", "Floreio", "Notas que descem", CategoriaSom.FIM, R.raw.aviso_floreio),
        SomEmbutido("aviso_sininho", "Sininho", "Brilho de conclusão", CategoriaSom.FIM, R.raw.aviso_sininho),
        SomEmbutido("aviso_dim_dim", "Dim-dim", "Dois toques de sino", CategoriaSom.FIM, R.raw.aviso_dim_dim),
        SomEmbutido("fim_plantao", "Fim de tarde", "Melodia que desce e descansa", CategoriaSom.FIM, R.raw.fim_plantao),
        SomEmbutido("fim_por_do_sol", "Pôr do sol", "Violão macio", CategoriaSom.FIM, R.raw.fim_por_do_sol),
        SomEmbutido("fim_noite", "Boa noite", "Sinos suaves", CategoriaSom.FIM, R.raw.fim_noite),
        SomEmbutido("fim_violao", "Violão", "Acordes dedilhados", CategoriaSom.FIM, R.raw.fim_violao),
        SomEmbutido("fim_marimba", "Marimba de despedida", "Melodia leve que desce", CategoriaSom.FIM, R.raw.fim_marimba),
        SomEmbutido("relogio_parede", "Relógio de parede", "Duas badaladas", CategoriaSom.FIM, R.raw.relogio_parede),
        SomEmbutido("sinos_igreja", "Sinos de igreja", "Quatro sinos", CategoriaSom.FIM, R.raw.sinos_igreja),
        SomEmbutido("android_argon", "Argon", "Alarme do Android, sinos", CategoriaSom.DESPERTAR, R.raw.android_argon),
        SomEmbutido("android_carbon", "Carbon", "Alarme do Android, xilofone", CategoriaSom.DESPERTAR, R.raw.android_carbon),
        SomEmbutido("android_helium", "Helium", "Alarme do Android, melodia", CategoriaSom.DESPERTAR, R.raw.android_helium),
        SomEmbutido("android_platinum", "Platinum", "Alarme do Android, piano", CategoriaSom.DESPERTAR, R.raw.android_platinum),
        SomEmbutido("android_neon", "Neon", "Alarme do Android, sintetizador", CategoriaSom.DESPERTAR, R.raw.android_neon),
        SomEmbutido("android_gallop", "Gallop", "Alarme do Android, galope", CategoriaSom.DESPERTAR, R.raw.android_gallop),
        SomEmbutido("android_bounce", "Bounce", "Alarme do Android, saltitante", CategoriaSom.DESPERTAR, R.raw.android_bounce),
        SomEmbutido("android_sway", "Sway", "Alarme do Android, balanço", CategoriaSom.DESPERTAR, R.raw.android_sway),
        SomEmbutido("android_orbit", "Orbit", "Alarme do Android, flutuante", CategoriaSom.DESPERTAR, R.raw.android_orbit),
        SomEmbutido("passaros", "Pássaros", "Canto de manhã cedo", CategoriaSom.DESPERTAR, R.raw.passaros),
        SomEmbutido("praia", "Praia", "Ondas e pássaros", CategoriaSom.DESPERTAR, R.raw.praia),
        SomEmbutido("galo", "Galo", "Canto de galo", CategoriaSom.DESPERTAR, R.raw.galo),
        SomEmbutido("harpa", "Harpa", "Cordas subindo", CategoriaSom.DESPERTAR, R.raw.harpa),
        SomEmbutido("piano_manha", "Piano da manhã", "Arpejos tranquilos", CategoriaSom.DESPERTAR, R.raw.piano_manha),
        SomEmbutido("caixinha", "Caixinha de música", "Melodia delicada", CategoriaSom.DESPERTAR, R.raw.caixinha),
        SomEmbutido("marimba_alegre", "Marimba alegre", "Ritmo leve e animado", CategoriaSom.DESPERTAR, R.raw.marimba_alegre),
        SomEmbutido("amanhecer", "Amanhecer", "Acordes que vão clareando", CategoriaSom.DESPERTAR, R.raw.amanhecer),
        SomEmbutido("progressivo_guerra", "Sirene de guerra crescente", "Começa longe e vem chegando", CategoriaSom.PROGRESSIVO, R.raw.progressivo_guerra),
        SomEmbutido("progressivo_evacuar", "Evacuação crescente", "Começa baixo e aperta", CategoriaSom.PROGRESSIVO, R.raw.progressivo_evacuar),
        SomEmbutido("progressivo_sinos", "Sinos que aceleram", "Começam espaçados e apertam", CategoriaSom.PROGRESSIVO, R.raw.progressivo_sinos),
        SomEmbutido("progressivo_metais", "Metais subindo", "Escala que cresce", CategoriaSom.PROGRESSIVO, R.raw.progressivo_metais),
        SomEmbutido("sinos_de_vento", "Sinos de vento", "Toque leve e longo", CategoriaSom.DISCRETO, R.raw.sinos_de_vento),
        SomEmbutido("aviso_ding", "Ding", "Um sino suave", CategoriaSom.DISCRETO, R.raw.aviso_ding),
        SomEmbutido("gongo_suave", "Gongo suave", "Batida macia e longa", CategoriaSom.DISCRETO, R.raw.gongo_suave),
        SomEmbutido("tigela", "Tigela", "Uma nota longa e profunda", CategoriaSom.DISCRETO, R.raw.tigela),
        SomEmbutido("carrilhao", "Carrilhão", "Três notas de sino", CategoriaSom.DISCRETO, R.raw.carrilhao),
        SomEmbutido("gota", "Gota", "Dois pingos suaves", CategoriaSom.DISCRETO, R.raw.gota),
        SomEmbutido("madeira", "Madeira", "Três batidinhas", CategoriaSom.DISCRETO, R.raw.madeira),
        SomEmbutido("sonar", "Sonar", "Um sinal com eco", CategoriaSom.DISCRETO, R.raw.sonar),
        SomEmbutido("curto_sucesso", "Feito", "Duas notas de marimba", CategoriaSom.CURTO, R.raw.curto_sucesso),
        SomEmbutido("curto_piano", "Acorde", "Piano curto", CategoriaSom.CURTO, R.raw.curto_piano),
        SomEmbutido("curto_corda", "Cordas", "Três cordas dedilhadas", CategoriaSom.CURTO, R.raw.curto_corda),
        SomEmbutido("curto_aviso", "Aviso", "Um toque claro", CategoriaSom.CURTO, R.raw.curto_aviso),
        SomEmbutido("curto_aviso2", "Aviso duplo", "Duas notas rápidas", CategoriaSom.CURTO, R.raw.curto_aviso2),
        SomEmbutido("curto_bronze", "Sino de bronze", "Uma batida", CategoriaSom.CURTO, R.raw.curto_bronze)
    )

    /** Sons que saíram (irritantes ou repetidos) e o mais parecido que ficou. */
    private val antigos = mapOf(
        "alarme_carro" to "alarme_evacuar",
        "alarme_evacuar2" to "alarme_evacuar",
        "alarme_evacuar3" to "alarme_evacuar",
        "alarme_evacuar_eletronico" to "alarme_evacuar",
        "alarme_fumaca" to "alarme_evacuar",
        "alarme_fumaca2" to "alarme_evacuar",
        "alarme_gas" to "alarme_evacuar",
        "alarme_incendio_eletronico" to "alarme_evacuar",
        "alarme_piezo" to "despertador_simples",
        "alarme_reator" to "alarme_evacuar",
        "alarme_sirene_predio" to "alarme_evacuar",
        "alto_falante_eletronico" to "bipe_pager",
        "arcade" to "android_neon",
        "bipe_pager_eletronico" to "bipe_pager",
        "bipe_urgente" to "alarme_evacuar",
        "bolhas" to "sinos_de_vento",
        "bomba_infusao" to "bipe_pager",
        "buzina_caminhao" to "alarme_evacuar",
        "buzina_eletronica" to "alarme_evacuar",
        "buzina_eletronica2" to "alarme_evacuar",
        "campainha_escola" to "alarme_evacuar",
        "campainha_escola_eletronico" to "alarme_evacuar",
        "codigo_urgente" to "bipe_pager",
        "comeco_contagem" to "gongo_forte",
        "comeco_energia" to "orquestra",
        "comeco_firme" to "orquestra_curta",
        "comeco_passo" to "marimba_subida",
        "curto_atencao" to "curto_sucesso",
        "curto_buzina" to "curto_sucesso",
        "curto_duplo" to "curto_sucesso",
        "curto_ideia" to "curto_sucesso",
        "curto_ping" to "curto_sucesso",
        "curto_tambor" to "curto_sucesso",
        "despertador_corda" to "alarme_evacuar",
        "despertador_digital" to "alarme_evacuar",
        "despertador_digital_eletronico" to "alarme_evacuar",
        "despertador_mecanico_eletronico" to "alarme_evacuar",
        "eletronico_arpejo" to "android_neon",
        "eletronico_digital" to "android_neon",
        "eletronico_laser" to "android_neon",
        "elevador" to "bipe_pager",
        "elevador_eletronico" to "bipe_pager",
        "fim_apito" to "relogio_parede",
        "fim_descanso" to "fim_noite",
        "fim_missao" to "piano_vitoria",
        "flauta_calma" to "harpa",
        "interfone" to "campainha_casa",
        "interfone_eletronico" to "bipe_pager",
        "monitor_bipe_eletronico" to "bipe_pager",
        "nave" to "android_neon",
        "pager_texto" to "bipe_pager",
        "passagem_nivel" to "alarme_evacuar",
        "passarinho" to "passaros",
        "passaros_eletronico" to "android_argon",
        "passaros_manha" to "passaros",
        "progressivo_bipes" to "progressivo_sinos",
        "progressivo_despertador" to "progressivo_sinos",
        "progressivo_pager" to "progressivo_sinos",
        "progressivo_sirene" to "progressivo_sinos",
        "progressivo_tambores" to "progressivo_sinos",
        "pulso_grave" to "android_neon",
        "radar" to "sonar",
        "radar_eletronico" to "android_neon",
        "robo" to "android_neon",
        "robo2" to "android_neon",
        "robo_eletronico" to "android_neon",
        "sinos_borboleta" to "sinos_de_vento",
        "sinos_vento" to "sinos_de_vento",
        "sintetizador_noite" to "android_neon",
        "sirene_aerea_eletronico" to "sirene_aerea",
        "sirene_ambulancia_eletronico" to "sirene_ambulancia",
        "sirene_bombeiro_eletronico" to "sirene_bombeiro",
        "sirene_continua" to "sirene_classica",
        "sirene_longa" to "sirene_classica",
        "sirene_navio2" to "sirene_classica",
        "sirene_navio_eletronico" to "sirene_navio",
        "sirene_phaser" to "sirene_policia",
        "sirene_policia2" to "sirene_classica",
        "sirene_policia_eletronico" to "sirene_policia",
        "sirene_rapida" to "sirene_ambulancia",
        "sirene_veiculo" to "sirene_classica",
        "sirene_whoop" to "sirene_classica",
        "sonar_agudo" to "sonar",
        "sonar_eletronico" to "sinos_de_vento",
        "telefone_antigo" to "telefone_classico",
        "vidro" to "sinos_de_vento"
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
