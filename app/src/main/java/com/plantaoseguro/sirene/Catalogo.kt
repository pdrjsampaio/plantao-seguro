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
) {
    /** Gravação de verdade; senão, som eletrônico feito para o projeto. */
    val gravado: Boolean get() = id in GRAVADOS
}

/** Os sons que são gravações (ferramentas/sons/preparar_gravacoes.py). */
private val GRAVADOS = setOf(
    "alarme_evacuar", "alarme_evacuar2", "alarme_evacuar3", "alarme_fumaca", "alarme_fumaca2", "alarme_gas", "alarme_incendio", "alarme_piezo", "alarme_sirene_predio", "alto_falante", "bipe_pager", "buzina_eletronica", "buzina_eletronica2", "campainha_escola", "campainha_porta", "chamada_enfermagem", "curto_aviso", "curto_aviso2", "curto_bronze", "curto_buzina", "curto_ideia", "despertador_corda", "despertador_digital", "despertador_longo", "despertador_mecanico", "eletrocardiograma", "elevador", "galo", "gongo_forte", "gongo_suave", "interfone", "monitor_bipe", "pager_texto", "passagem_nivel", "passarinho", "passaros", "passaros_manha", "progressivo_despertador", "progressivo_evacuar", "progressivo_guerra", "progressivo_pager", "radar", "relogio_parede", "robo", "robo2", "sinos_borboleta", "sinos_igreja", "sinos_vento", "sirene_aerea", "sirene_alerta", "sirene_ambulancia", "sirene_bombeiro", "sirene_classica", "sirene_continua", "sirene_fabrica", "sirene_navio", "sirene_navio2", "sirene_policia", "sirene_policia2", "sirene_veiculo", "sonar", "sonar_agudo"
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
        SomEmbutido("curto_buzina", "Cigarra curta", "Um zumbido rápido", CategoriaSom.CURTO, R.raw.curto_buzina),
        SomEmbutido("sirene_classica_eletronico", "Sirene clássica", "Sobe e desce devagar, como viatura", CategoriaSom.SIRENE, R.raw.sirene_classica_eletronico),
        SomEmbutido("sirene_rapida", "Sirene rápida", "Vai e volta três vezes por segundo", CategoriaSom.SIRENE, R.raw.sirene_rapida),
        SomEmbutido("sirene_europeia", "Sirene de dois tons", "Alterna entre duas notas", CategoriaSom.SIRENE, R.raw.sirene_europeia),
        SomEmbutido("sirene_longa", "Sirene de alerta", "Sobe devagar, sustenta e desce", CategoriaSom.SIRENE, R.raw.sirene_longa),
        SomEmbutido("sirene_whoop", "Sirene crescente", "Repete uma subida curta", CategoriaSom.SIRENE, R.raw.sirene_whoop),
        SomEmbutido("alarme_incendio_eletronico", "Alarme de incêndio eletrônico", "Três toques agudos e uma pausa", CategoriaSom.INTENSO, R.raw.alarme_incendio_eletronico),
        SomEmbutido("despertador_digital_eletronico", "Despertador digital", "Quatro bipes rápidos", CategoriaSom.INTENSO, R.raw.despertador_digital_eletronico),
        SomEmbutido("telefone_antigo", "Telefone antigo", "Campainha de sino", CategoriaSom.INTENSO, R.raw.telefone_antigo),
        SomEmbutido("chamada_enfermagem_eletronico", "Chamada de enfermagem eletrônica", "Dim-dom de dois tons", CategoriaSom.HOSPITALAR, R.raw.chamada_enfermagem_eletronico),
        SomEmbutido("monitor_bipe_eletronico", "Bipe de monitor", "Um bipe por segundo", CategoriaSom.HOSPITALAR, R.raw.monitor_bipe_eletronico),
        SomEmbutido("bipe_pager_eletronico", "Bipe de pager", "Três bipes subindo", CategoriaSom.HOSPITALAR, R.raw.bipe_pager_eletronico),
        SomEmbutido("eletronico_arpejo", "Arpejo", "Quatro notas rápidas, duas vezes", CategoriaSom.ELETRONICO, R.raw.eletronico_arpejo),
        SomEmbutido("eletronico_laser", "Laser", "Três disparos descendo", CategoriaSom.ELETRONICO, R.raw.eletronico_laser),
        SomEmbutido("eletronico_digital", "Digital", "Sequência de bipes de computador", CategoriaSom.ELETRONICO, R.raw.eletronico_digital),
        SomEmbutido("progressivo_bipes", "Bipes que aceleram", "Começa devagar e vai ficando urgente", CategoriaSom.PROGRESSIVO, R.raw.progressivo_bipes),
        SomEmbutido("progressivo_sirene", "Sirene que acelera", "Começa calma e vai ficando mais forte", CategoriaSom.PROGRESSIVO, R.raw.progressivo_sirene),
        SomEmbutido("carrilhao", "Carrilhão", "Três notas de sino", CategoriaSom.DISCRETO, R.raw.carrilhao),
        SomEmbutido("sonar_eletronico", "Sonar eletrônico", "Um sinal com eco", CategoriaSom.DISCRETO, R.raw.sonar_eletronico),
        SomEmbutido("gota", "Gota", "Dois pingos suaves", CategoriaSom.DISCRETO, R.raw.gota),
        SomEmbutido("curto_ping", "Ping", "Um toque curto e claro", CategoriaSom.CURTO, R.raw.curto_ping),
        SomEmbutido("curto_duplo", "Duplo", "Duas notas rápidas", CategoriaSom.CURTO, R.raw.curto_duplo),
        SomEmbutido("curto_atencao", "Atenção", "Três notas subindo", CategoriaSom.CURTO, R.raw.curto_atencao),
        SomEmbutido("sirene_ambulancia_eletronico", "Ambulância eletrônica", "Dois tons rápidos e insistentes", CategoriaSom.SIRENE, R.raw.sirene_ambulancia_eletronico),
        SomEmbutido("sirene_bombeiro_eletronico", "Bombeiro eletrônico", "Sobe forte e cai devagar", CategoriaSom.SIRENE, R.raw.sirene_bombeiro_eletronico),
        SomEmbutido("sirene_policia_eletronico", "Viatura em perseguição", "Alterna a sirene lenta e a rápida", CategoriaSom.SIRENE, R.raw.sirene_policia_eletronico),
        SomEmbutido("sirene_aerea_eletronico", "Sirene de ataque aéreo", "Grave, larga, com duas vozes", CategoriaSom.SIRENE, R.raw.sirene_aerea_eletronico),
        SomEmbutido("sirene_phaser", "Sirene de pulsos", "Subidas muito rápidas", CategoriaSom.SIRENE, R.raw.sirene_phaser),
        SomEmbutido("sirene_navio_eletronico", "Apito de navio eletrônico", "Um longo e um curto, bem grave", CategoriaSom.SIRENE, R.raw.sirene_navio_eletronico),
        SomEmbutido("alarme_carro", "Alarme de carro", "Quatro padrões em sequência", CategoriaSom.INTENSO, R.raw.alarme_carro),
        SomEmbutido("alarme_reator", "Alerta geral", "Buzina grave que sobe", CategoriaSom.INTENSO, R.raw.alarme_reator),
        SomEmbutido("alarme_evacuar_eletronico", "Evacuação eletrônico", "Subida forte com pausa curta", CategoriaSom.INTENSO, R.raw.alarme_evacuar_eletronico),
        SomEmbutido("despertador_mecanico_eletronico", "Despertador de corda eletrônica", "Martelinho batendo no sino", CategoriaSom.INTENSO, R.raw.despertador_mecanico_eletronico),
        SomEmbutido("buzina_caminhao", "Buzina de caminhão", "Duas curtas e uma longa", CategoriaSom.INTENSO, R.raw.buzina_caminhao),
        SomEmbutido("bipe_urgente", "Bipe urgente", "Cinco bipes agudos, sem parar", CategoriaSom.INTENSO, R.raw.bipe_urgente),
        SomEmbutido("campainha_escola_eletronico", "Campainha de escola", "Sino elétrico contínuo", CategoriaSom.INTENSO, R.raw.campainha_escola_eletronico),
        SomEmbutido("codigo_urgente", "Código urgente", "Sequência de prioridade alta", CategoriaSom.HOSPITALAR, R.raw.codigo_urgente),
        SomEmbutido("bomba_infusao", "Bomba de infusão", "Três notas que se repetem", CategoriaSom.HOSPITALAR, R.raw.bomba_infusao),
        SomEmbutido("elevador_eletronico", "Elevador eletrônico", "Duas notas de sino", CategoriaSom.HOSPITALAR, R.raw.elevador_eletronico),
        SomEmbutido("alto_falante_eletronico", "Aviso no alto-falante eletrônico", "Quatro notas antes do anúncio", CategoriaSom.HOSPITALAR, R.raw.alto_falante_eletronico),
        SomEmbutido("interfone_eletronico", "Interfone eletrônico", "Dois zumbidos", CategoriaSom.HOSPITALAR, R.raw.interfone_eletronico),
        SomEmbutido("comeco_passo", "Passo firme", "Ritmo leve e animado", CategoriaSom.COMECO, R.raw.comeco_passo),
        SomEmbutido("comeco_energia", "Energia", "Batida eletrônica animada", CategoriaSom.COMECO, R.raw.comeco_energia),
        SomEmbutido("comeco_sinos", "Sinos subindo", "Notas claras que sobem", CategoriaSom.COMECO, R.raw.comeco_sinos),
        SomEmbutido("comeco_firme", "Chamada firme", "Três toques e um longo", CategoriaSom.COMECO, R.raw.comeco_firme),
        SomEmbutido("comeco_contagem", "Contagem", "Três bipes e a largada", CategoriaSom.COMECO, R.raw.comeco_contagem),
        SomEmbutido("fim_missao", "Fanfarra final", "Metais comemorando", CategoriaSom.FIM, R.raw.fim_missao),
        SomEmbutido("fim_violao", "Violão", "Acordes dedilhados", CategoriaSom.FIM, R.raw.fim_violao),
        SomEmbutido("fim_descanso", "Descanso", "Flauta e acordes calmos", CategoriaSom.FIM, R.raw.fim_descanso),
        SomEmbutido("fim_marimba", "Marimba de despedida", "Melodia leve que desce", CategoriaSom.FIM, R.raw.fim_marimba),
        SomEmbutido("fim_apito", "Apito final", "Dois curtos e um longo", CategoriaSom.FIM, R.raw.fim_apito),
        SomEmbutido("amanhecer", "Amanhecer", "Acordes que vão clareando", CategoriaSom.DESPERTAR, R.raw.amanhecer),
        SomEmbutido("passaros_eletronico", "Pássaros eletrônico", "Canto de manhã cedo", CategoriaSom.DESPERTAR, R.raw.passaros_eletronico),
        SomEmbutido("marimba_alegre", "Marimba alegre", "Ritmo leve e animado", CategoriaSom.DESPERTAR, R.raw.marimba_alegre),
        SomEmbutido("flauta_calma", "Flauta calma", "Melodia lenta", CategoriaSom.DESPERTAR, R.raw.flauta_calma),
        SomEmbutido("tigela", "Tigela", "Uma nota longa e profunda", CategoriaSom.DESPERTAR, R.raw.tigela),
        SomEmbutido("radar_eletronico", "Radar eletrônico", "Ecos que se afastam", CategoriaSom.ELETRONICO, R.raw.radar_eletronico),
        SomEmbutido("nave", "Nave", "Som ondulado de ficção", CategoriaSom.ELETRONICO, R.raw.nave),
        SomEmbutido("arcade", "Fliperama", "Notas rápidas de jogo antigo", CategoriaSom.ELETRONICO, R.raw.arcade),
        SomEmbutido("robo_eletronico", "Robô eletrônico", "Conversa de bipes", CategoriaSom.ELETRONICO, R.raw.robo_eletronico),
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

    /** Ids que já existiram e o som de agora mais parecido (todos os da 4.0.0 voltaram). */
    private val antigos = emptyMap<String, String>()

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
