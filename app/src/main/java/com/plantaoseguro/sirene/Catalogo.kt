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
 * Sons que vêm dentro do app. Todos foram sintetizados para este projeto
 * (o gerador está em ferramentas/sons), então podem ser distribuídos sem
 * direitos de terceiros.
 */
object Catalogo {

    val sons: List<SomEmbutido> = listOf(
        SomEmbutido("sirene_classica", "Sirene clássica", "Sobe e desce devagar, como viatura", CategoriaSom.SIRENE, R.raw.sirene_classica),
        SomEmbutido("sirene_rapida", "Sirene rápida", "Vai e volta três vezes por segundo", CategoriaSom.SIRENE, R.raw.sirene_rapida),
        SomEmbutido("sirene_europeia", "Sirene de dois tons", "Alterna entre duas notas", CategoriaSom.SIRENE, R.raw.sirene_europeia),
        SomEmbutido("sirene_longa", "Sirene de alerta", "Sobe devagar, sustenta e desce", CategoriaSom.SIRENE, R.raw.sirene_longa),
        SomEmbutido("sirene_whoop", "Sirene crescente", "Repete uma subida curta", CategoriaSom.SIRENE, R.raw.sirene_whoop),
        SomEmbutido("alarme_incendio", "Alarme de incêndio", "Três toques agudos e uma pausa", CategoriaSom.INTENSO, R.raw.alarme_incendio),
        SomEmbutido("despertador_digital", "Despertador digital", "Quatro bipes rápidos", CategoriaSom.INTENSO, R.raw.despertador_digital),
        SomEmbutido("telefone_antigo", "Telefone antigo", "Campainha de sino", CategoriaSom.INTENSO, R.raw.telefone_antigo),
        SomEmbutido("chamada_enfermagem", "Chamada de enfermagem", "Dim-dom de dois tons", CategoriaSom.HOSPITALAR, R.raw.chamada_enfermagem),
        SomEmbutido("monitor_bipe", "Bipe de monitor", "Um bipe por segundo", CategoriaSom.HOSPITALAR, R.raw.monitor_bipe),
        SomEmbutido("bipe_pager", "Bipe de pager", "Três bipes subindo", CategoriaSom.HOSPITALAR, R.raw.bipe_pager),
        SomEmbutido("eletronico_arpejo", "Arpejo", "Quatro notas rápidas, duas vezes", CategoriaSom.ELETRONICO, R.raw.eletronico_arpejo),
        SomEmbutido("eletronico_laser", "Laser", "Três disparos descendo", CategoriaSom.ELETRONICO, R.raw.eletronico_laser),
        SomEmbutido("eletronico_digital", "Digital", "Sequência de bipes de computador", CategoriaSom.ELETRONICO, R.raw.eletronico_digital),
        SomEmbutido("progressivo_bipes", "Bipes que aceleram", "Começa devagar e vai ficando urgente", CategoriaSom.PROGRESSIVO, R.raw.progressivo_bipes),
        SomEmbutido("progressivo_sirene", "Sirene que acelera", "Começa calma e vai ficando mais forte", CategoriaSom.PROGRESSIVO, R.raw.progressivo_sirene),
        SomEmbutido("carrilhao", "Carrilhão", "Três notas de sino", CategoriaSom.DISCRETO, R.raw.carrilhao),
        SomEmbutido("sonar", "Sonar", "Um sinal com eco", CategoriaSom.DISCRETO, R.raw.sonar),
        SomEmbutido("gota", "Gota", "Dois pingos suaves", CategoriaSom.DISCRETO, R.raw.gota),
        SomEmbutido("curto_ping", "Ping", "Um toque curto e claro", CategoriaSom.CURTO, R.raw.curto_ping),
        SomEmbutido("curto_duplo", "Duplo", "Duas notas rápidas", CategoriaSom.CURTO, R.raw.curto_duplo),
        SomEmbutido("curto_atencao", "Atenção", "Três notas subindo", CategoriaSom.CURTO, R.raw.curto_atencao),
        SomEmbutido("sirene_ambulancia", "Ambulância", "Dois tons rápidos e insistentes", CategoriaSom.SIRENE, R.raw.sirene_ambulancia),
        SomEmbutido("sirene_bombeiro", "Bombeiro", "Sobe forte e cai devagar", CategoriaSom.SIRENE, R.raw.sirene_bombeiro),
        SomEmbutido("sirene_policia", "Viatura em perseguição", "Alterna a sirene lenta e a rápida", CategoriaSom.SIRENE, R.raw.sirene_policia),
        SomEmbutido("sirene_aerea", "Sirene de ataque aéreo", "Grave, larga, com duas vozes", CategoriaSom.SIRENE, R.raw.sirene_aerea),
        SomEmbutido("sirene_phaser", "Sirene de pulsos", "Subidas muito rápidas", CategoriaSom.SIRENE, R.raw.sirene_phaser),
        SomEmbutido("sirene_navio", "Apito de navio", "Um longo e um curto, bem grave", CategoriaSom.SIRENE, R.raw.sirene_navio),
        SomEmbutido("alarme_carro", "Alarme de carro", "Quatro padrões em sequência", CategoriaSom.INTENSO, R.raw.alarme_carro),
        SomEmbutido("alarme_reator", "Alerta geral", "Buzina grave que sobe", CategoriaSom.INTENSO, R.raw.alarme_reator),
        SomEmbutido("alarme_evacuar", "Evacuação", "Subida forte com pausa curta", CategoriaSom.INTENSO, R.raw.alarme_evacuar),
        SomEmbutido("despertador_mecanico", "Despertador de corda", "Martelinho batendo no sino", CategoriaSom.INTENSO, R.raw.despertador_mecanico),
        SomEmbutido("buzina_caminhao", "Buzina de caminhão", "Duas curtas e uma longa", CategoriaSom.INTENSO, R.raw.buzina_caminhao),
        SomEmbutido("bipe_urgente", "Bipe urgente", "Cinco bipes agudos, sem parar", CategoriaSom.INTENSO, R.raw.bipe_urgente),
        SomEmbutido("campainha_escola", "Campainha de escola", "Sino elétrico contínuo", CategoriaSom.INTENSO, R.raw.campainha_escola),
        SomEmbutido("codigo_urgente", "Código urgente", "Sequência de prioridade alta", CategoriaSom.HOSPITALAR, R.raw.codigo_urgente),
        SomEmbutido("bomba_infusao", "Bomba de infusão", "Três notas que se repetem", CategoriaSom.HOSPITALAR, R.raw.bomba_infusao),
        SomEmbutido("elevador", "Elevador", "Duas notas de sino", CategoriaSom.HOSPITALAR, R.raw.elevador),
        SomEmbutido("alto_falante", "Aviso no alto-falante", "Quatro notas antes do anúncio", CategoriaSom.HOSPITALAR, R.raw.alto_falante),
        SomEmbutido("interfone", "Interfone", "Dois zumbidos", CategoriaSom.HOSPITALAR, R.raw.interfone),
        SomEmbutido("comeco_plantao", "Nascer do dia", "Melodia que sobe, macia e clara", CategoriaSom.COMECO, R.raw.comeco_plantao),
        SomEmbutido("comeco_passo", "Passo firme", "Ritmo leve e animado", CategoriaSom.COMECO, R.raw.comeco_passo),
        SomEmbutido("comeco_horizonte", "Horizonte", "Acordes largos com sinos", CategoriaSom.COMECO, R.raw.comeco_horizonte),
        SomEmbutido("comeco_energia", "Energia", "Batida eletrônica animada", CategoriaSom.COMECO, R.raw.comeco_energia),
        SomEmbutido("comeco_sinos", "Sinos subindo", "Notas claras que sobem", CategoriaSom.COMECO, R.raw.comeco_sinos),
        SomEmbutido("comeco_firme", "Chamada firme", "Três toques e um longo", CategoriaSom.COMECO, R.raw.comeco_firme),
        SomEmbutido("comeco_piano", "Piano de abertura", "Acordes que se abrem", CategoriaSom.COMECO, R.raw.comeco_piano),
        SomEmbutido("comeco_contagem", "Contagem", "Três bipes e a largada", CategoriaSom.COMECO, R.raw.comeco_contagem),
        SomEmbutido("fim_plantao", "Fim de tarde", "Melodia que desce e descansa", CategoriaSom.FIM, R.raw.fim_plantao),
        SomEmbutido("fim_por_do_sol", "Pôr do sol", "Violão macio", CategoriaSom.FIM, R.raw.fim_por_do_sol),
        SomEmbutido("fim_noite", "Boa noite", "Sinos suaves", CategoriaSom.FIM, R.raw.fim_noite),
        SomEmbutido("fim_missao", "Fanfarra final", "Metais comemorando", CategoriaSom.FIM, R.raw.fim_missao),
        SomEmbutido("fim_violao", "Violão", "Acordes dedilhados", CategoriaSom.FIM, R.raw.fim_violao),
        SomEmbutido("fim_descanso", "Descanso", "Flauta e acordes calmos", CategoriaSom.FIM, R.raw.fim_descanso),
        SomEmbutido("fim_marimba", "Marimba de despedida", "Melodia leve que desce", CategoriaSom.FIM, R.raw.fim_marimba),
        SomEmbutido("fim_apito", "Apito final", "Dois curtos e um longo", CategoriaSom.FIM, R.raw.fim_apito),
        SomEmbutido("amanhecer", "Amanhecer", "Acordes que vão clareando", CategoriaSom.DESPERTAR, R.raw.amanhecer),
        SomEmbutido("passaros", "Pássaros", "Canto de manhã cedo", CategoriaSom.DESPERTAR, R.raw.passaros),
        SomEmbutido("caixinha", "Caixinha de música", "Melodia delicada", CategoriaSom.DESPERTAR, R.raw.caixinha),
        SomEmbutido("harpa", "Harpa", "Cordas subindo", CategoriaSom.DESPERTAR, R.raw.harpa),
        SomEmbutido("marimba_alegre", "Marimba alegre", "Ritmo leve e animado", CategoriaSom.DESPERTAR, R.raw.marimba_alegre),
        SomEmbutido("flauta_calma", "Flauta calma", "Melodia lenta", CategoriaSom.DESPERTAR, R.raw.flauta_calma),
        SomEmbutido("piano_manha", "Piano da manhã", "Arpejos tranquilos", CategoriaSom.DESPERTAR, R.raw.piano_manha),
        SomEmbutido("tigela", "Tigela", "Uma nota longa e profunda", CategoriaSom.DESPERTAR, R.raw.tigela),
        SomEmbutido("radar", "Radar", "Ecos que se afastam", CategoriaSom.ELETRONICO, R.raw.radar),
        SomEmbutido("nave", "Nave", "Som ondulado de ficção", CategoriaSom.ELETRONICO, R.raw.nave),
        SomEmbutido("arcade", "Fliperama", "Notas rápidas de jogo antigo", CategoriaSom.ELETRONICO, R.raw.arcade),
        SomEmbutido("robo", "Robô", "Conversa de bipes", CategoriaSom.ELETRONICO, R.raw.robo),
        SomEmbutido("pulso_grave", "Pulso grave", "Batida forte com graves", CategoriaSom.ELETRONICO, R.raw.pulso_grave),
        SomEmbutido("sintetizador_noite", "Sintetizador", "Arpejo noturno", CategoriaSom.ELETRONICO, R.raw.sintetizador_noite),
        SomEmbutido("progressivo_sinos", "Sinos que aceleram", "Começam espaçados e apertam", CategoriaSom.PROGRESSIVO, R.raw.progressivo_sinos),
        SomEmbutido("progressivo_tambores", "Tambores que aceleram", "Batida cada vez mais rápida", CategoriaSom.PROGRESSIVO, R.raw.progressivo_tambores),
        SomEmbutido("progressivo_metais", "Metais subindo", "Escala que cresce", CategoriaSom.PROGRESSIVO, R.raw.progressivo_metais),
        SomEmbutido("madeira", "Madeira", "Três batidinhas", CategoriaSom.DISCRETO, R.raw.madeira),
        SomEmbutido("vidro", "Vidro", "Duas notas cristalinas", CategoriaSom.DISCRETO, R.raw.vidro),
        SomEmbutido("bolhas", "Bolhas", "Cinco estalos subindo", CategoriaSom.DISCRETO, R.raw.bolhas),
        SomEmbutido("curto_sucesso", "Feito", "Duas notas de marimba", CategoriaSom.CURTO, R.raw.curto_sucesso),
        SomEmbutido("curto_piano", "Acorde", "Piano curto", CategoriaSom.CURTO, R.raw.curto_piano),
        SomEmbutido("curto_corda", "Cordas", "Três cordas dedilhadas", CategoriaSom.CURTO, R.raw.curto_corda),
        SomEmbutido("curto_tambor", "Tambor", "Três batidas", CategoriaSom.CURTO, R.raw.curto_tambor)
    )

    val padrao: SomEmbutido get() = sons.first()

    fun porId(id: String): SomEmbutido? = sons.firstOrNull { it.id == id }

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
