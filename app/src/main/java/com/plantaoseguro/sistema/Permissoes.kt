package com.plantaoseguro.sistema

import android.os.Process
import android.app.AppOpsManager
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.plantaoseguro.sentinela.SentinelaService
import androidx.core.net.toUri

/** O que o app precisa que a pessoa libere, em linguagem simples. */
enum class Requisito(
    val titulo: String,
    val porque: String,
    /** Falso = ajuda, mas o alerta toca sem ele. */
    val essencial: Boolean = true
) {
    NOTIFICACOES(
        "Mostrar notificações",
        "Para mostrar o alarme e o botão de parar."
    ),
    ESCUTA(
        "Acesso às notificações",
        "Para saber quando chega mensagem nos apps que você escolheu. O texto não é guardado."
    ),
    NAO_PERTURBE(
        "Controlar o Não Perturbe",
        "Para tirar o celular do mudo quando o plantão começa."
    ),
    TELA_CHEIA(
        "Abrir com a tela bloqueada",
        "Para a tela acender quando o alarme tocar."
    ),
    BATERIA(
        "Bateria sem restrição",
        "Para o celular não fechar o app. Escolha Sem restrições, se perguntar."
    ),
    ALARMES(
        "Alarmes no horário exato",
        "Para o plantão começar e terminar na hora certa."
    ),
    SEM_PAUSA(
        "Não pausar o app",
        "Deixe desligado \"Pausar atividade do app quando sem uso\". Se ficar ligado, o Android pode tirar as permissões.",
        essencial = false
    ),
    ABRIR_APPS(
        "Abrir o ponto sozinho",
        "Ligue \"Aparecer sobre outros apps\". Sem isso, você abre o ponto pelo aviso.",
        essencial = false
    )
}

enum class Fabricante(val nome: String) {
    XIAOMI("Xiaomi, Redmi e POCO"),
    SAMSUNG("Samsung"),
    MOTOROLA("Motorola"),
    HUAWEI("Huawei e Honor"),
    OPPO("OPPO, realme e OnePlus"),
    VIVO("vivo"),
    ASUS("ASUS"),
    OUTRO("seu celular")
}

/** Um ajuste do fabricante que o Android não deixa o app conferir. */
data class Dica(
    val titulo: String,
    val passos: String,
    val atalhos: List<Intent>,
    /** Permissões da Xiaomi que, quando dá para ler, dizem se o ajuste foi feito. */
    val ops: List<Int> = emptyList()
)

/** "Permitir configurações restritas" (Android 13+, app instalado por arquivo). */
enum class EstadoRestritas { NAO_PRECISA, FALTA, LIBERADA }

object Permissoes {

    /** Requisitos que existem nesta versão do Android. [comPonto] = há um app do ponto escolhido. */
    fun aplicaveis(comPonto: Boolean = false): List<Requisito> = Requisito.entries.filter {
        when (it) {
            Requisito.TELA_CHEIA -> Build.VERSION.SDK_INT >= 34
            Requisito.ALARMES -> Build.VERSION.SDK_INT >= 31
            Requisito.SEM_PAUSA -> Build.VERSION.SDK_INT >= 30
            Requisito.ABRIR_APPS -> comPonto
            else -> true
        }
    }

    fun ok(context: Context, r: Requisito): Boolean = when (r) {
        Requisito.NOTIFICACOES ->
            (Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED) &&
                NotificationManagerCompat.from(context).areNotificationsEnabled()
        Requisito.ESCUTA -> SentinelaService.autorizada(context)
        Requisito.NAO_PERTURBE ->
            context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
        Requisito.TELA_CHEIA ->
            Build.VERSION.SDK_INT < 34 || context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
        Requisito.BATERIA ->
            context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
        Requisito.ALARMES ->
            Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
        Requisito.SEM_PAUSA ->
            Build.VERSION.SDK_INT < 30 || runCatching { context.packageManager.isAutoRevokeWhitelisted }.getOrDefault(true)
        Requisito.ABRIR_APPS -> Settings.canDrawOverlays(context)
    }

    /** O que falta e faz o alerta falhar. */
    fun pendentes(context: Context): List<Requisito> = aplicaveis().filter { it.essencial && !ok(context, it) }

    /**
     * Do Android 13 em diante, app instalado por arquivo só recebe o acesso às
     * notificações depois de "Permitir configurações restritas".
     */
    fun estadoRestritas(context: Context, feito: Boolean, viuFaltar: Boolean, tentou: Boolean): EstadoRestritas = decidirRestritas(
        Build.VERSION.SDK_INT, ok(context, Requisito.ESCUTA), opRestritas(context), feito, viuFaltar, tentou, fabricante() == Fabricante.XIAOMI
    )

    /** Nulo = o celular não deixa ler. */
    private fun opRestritas(context: Context): Boolean? {
        if (Build.VERSION.SDK_INT < 33) return null
        return runCatching {
            context.getSystemService(AppOpsManager::class.java)
                .unsafeCheckOpNoThrow("android:access_restricted_settings", Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
        }.getOrNull()
    }

    /**
     * O "permitido" do Android só é prova se o app viu a mudança acontecer: em
     * alguns celulares ele já responde "permitido" com a opção desligada.
     */
    fun decidirRestritas(
        sdk: Int, escutaOk: Boolean, op: Boolean?, feito: Boolean, viuFaltar: Boolean, tentou: Boolean, xiaomi: Boolean
    ): EstadoRestritas = when {
        sdk < 33 -> EstadoRestritas.NAO_PRECISA
        escutaOk || feito -> EstadoRestritas.LIBERADA
        op != true -> EstadoRestritas.FALTA
        viuFaltar -> EstadoRestritas.LIBERADA
        tentou || xiaomi -> EstadoRestritas.FALTA
        else -> EstadoRestritas.NAO_PRECISA
    }

    /** Marca guardada em Ajustes.feitos. */
    const val FEITO_RESTRITAS = "restritas"
    const val FEITO_SEM_PAUSA = "sem-pausa"

    fun chave(d: Dica): String = "dica:" + d.titulo

    /** Como [ok], contando o que a pessoa marcou onde o celular não responde direito. */
    fun ok(context: Context, r: Requisito, feitos: Set<String>): Boolean = when {
        r != Requisito.SEM_PAUSA -> ok(context, r)
        FEITO_SEM_PAUSA in feitos -> true
        // Na Xiaomi a resposta do Android não acompanha o botão da tela.
        fabricante() == Fabricante.XIAOMI -> false
        else -> ok(context, r)
    }

    fun feita(context: Context, d: Dica, feitos: Set<String>): Boolean =
        chave(d) in feitos || (d.ops.isNotEmpty() && d.ops.all { opXiaomi(context, it) })

    /** Lê uma permissão própria da Xiaomi. Qualquer dúvida conta como "não sei" (falso). */
    private fun opXiaomi(context: Context, op: Int): Boolean = runCatching {
        val m = AppOpsManager::class.java.getMethod(
            "checkOpNoThrow", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, String::class.java
        )
        m.invoke(context.getSystemService(AppOpsManager::class.java), op, Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    /** Pode aparecer "Acesso negado" ao ligar o acesso às notificações. */
    fun podeTerAcessoNegado(context: Context): Boolean = Build.VERSION.SDK_INT >= 33 && !ok(context, Requisito.ESCUTA)

    fun passosRestritas(f: Fabricante): List<String> = listOf(
        "Toque em \"Abrir informações do app\".",
        if (f == Fabricante.XIAOMI) "Role até o fim e ligue \"Permitir configurações restritas\"."
        else "Toque nos três pontinhos, no alto, e em \"Permitir configurações restritas\".",
        "Volte para cá e libere o Acesso às notificações."
    )

    fun abrirInformacoes(context: Context): Boolean = abrirPrimeiro(
        context,
        listOf(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
    )

    /** Telas de configuração do sistema para cada requisito, da mais direta para a mais genérica. */
    fun atalhos(context: Context, r: Requisito): List<Intent> {
        val pkg = context.packageName
        val pacoteUri = "package:$pkg".toUri()
        val detalhes = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pacoteUri)
        return when (r) {
            Requisito.NOTIFICACOES -> listOf(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, pkg),
                detalhes
            )
            Requisito.ESCUTA -> buildList {
                if (Build.VERSION.SDK_INT >= 30) {
                    add(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                            Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                            SentinelaService.componente(context).flattenToString()
                        )
                    )
                }
                add(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
            Requisito.NAO_PERTURBE -> listOf(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS), detalhes)
            Requisito.TELA_CHEIA -> buildList {
                if (Build.VERSION.SDK_INT >= 34) add(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pacoteUri))
                add(detalhes)
            }
            Requisito.BATERIA -> listOf(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, pacoteUri),
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                detalhes
            )
            Requisito.ALARMES -> buildList {
                if (Build.VERSION.SDK_INT >= 31) add(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pacoteUri))
                add(detalhes)
            }
            Requisito.SEM_PAUSA -> listOf(detalhes)
            Requisito.ABRIR_APPS -> listOf(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pacoteUri), detalhes)
        }
    }

    fun abrir(context: Context, r: Requisito): Boolean = abrirPrimeiro(context, atalhos(context, r))

    fun abrirPrimeiro(context: Context, intents: List<Intent>): Boolean {
        for (i in intents) {
            try {
                context.startActivity(Intent(i).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return true
            } catch (e: Exception) {
                // tenta o próximo
            }
        }
        return false
    }

    fun fabricante(): Fabricante = when (Build.MANUFACTURER.lowercase()) {
        "xiaomi", "redmi", "poco" -> Fabricante.XIAOMI
        "samsung" -> Fabricante.SAMSUNG
        "motorola", "lenovo" -> Fabricante.MOTOROLA
        "huawei", "honor" -> Fabricante.HUAWEI
        "oppo", "realme", "oneplus" -> Fabricante.OPPO
        "vivo", "iqoo" -> Fabricante.VIVO
        "asus" -> Fabricante.ASUS
        else -> Fabricante.OUTRO
    }

    /** Ajustes que cada fabricante esconde e que o Android não deixa conferir. */
    fun dicas(context: Context, f: Fabricante = fabricante()): List<Dica> {
        val pkg = context.packageName
        val detalhes = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$pkg".toUri())
        fun comp(p: String, c: String) = Intent().setComponent(ComponentName(p, c))
        return when (f) {
            Fabricante.XIAOMI -> listOf(
                Dica(
                    "Inicialização automática",
                    "Ative o Plantão Seguro na lista, para ele voltar sozinho depois que o celular reiniciar.",
                    listOf(comp("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"), detalhes),
                    ops = listOf(10008)
                ),
                Dica(
                    "Outras permissões",
                    "Ligue Mostrar na tela de bloqueio e Abrir novas janelas em segundo plano. É o que deixa o alarme acender a tela e o ponto abrir sozinho.",
                    listOf(
                        comp("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
                            .setAction("miui.intent.action.APP_PERM_EDITOR").putExtra("extra_pkgname", pkg),
                        detalhes
                    ),
                    ops = listOf(10020, 10021)
                ),
                Dica(
                    "Travar nos apps recentes",
                    "Abra os apps recentes, segure o card do Plantão Seguro e toque no cadeado.",
                    emptyList()
                )
            )
            Fabricante.SAMSUNG -> listOf(
                Dica(
                    "Apps que nunca entram em suspensão",
                    "Em Bateria, abra Limites de uso em segundo plano e adicione o Plantão Seguro em Apps que nunca entram em suspensão.",
                    listOf(
                        comp("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"),
                        comp("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"),
                        detalhes
                    )
                )
            )
            Fabricante.HUAWEI -> listOf(
                Dica(
                    "Inicialização de apps",
                    "Desligue o gerenciamento automático do Plantão Seguro e deixe as três opções ligadas.",
                    listOf(
                        comp("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
                        comp("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"),
                        detalhes
                    )
                )
            )
            Fabricante.OPPO -> listOf(
                Dica(
                    "Início automático",
                    "Permita que o Plantão Seguro inicie sozinho e funcione em segundo plano.",
                    listOf(
                        comp("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                        comp("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
                        comp("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"),
                        detalhes
                    )
                )
            )
            Fabricante.VIVO -> listOf(
                Dica(
                    "Segundo plano",
                    "Permita que o Plantão Seguro funcione em segundo plano e com alto consumo.",
                    listOf(
                        comp("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
                        comp("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
                        detalhes
                    )
                )
            )
            Fabricante.ASUS -> listOf(
                Dica(
                    "Início automático",
                    "Permita o início automático do Plantão Seguro.",
                    listOf(comp("com.asus.mobilemanager", "com.asus.mobilemanager.autostart.AutoStartActivity"), detalhes)
                )
            )
            // Aqui só há a bateria, que já está nas permissões.
            Fabricante.MOTOROLA, Fabricante.OUTRO -> emptyList()
        }
    }
}
