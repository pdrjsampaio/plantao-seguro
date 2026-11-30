"""
Prepara as gravações livres (CC0 / domínio público) para o Plantão Seguro:
corta o melhor trecho, emenda o fim no começo e iguala o volume.

Uso: python preparar_gravacoes.py <pasta_bigsoundbank> <pasta_commons> <saida_raw>
"""
import os
import subprocess
import sys

import numpy as np

SR = 44100
ALVO_LUFS = -14.0
MAXIMO = 10.0

# id: (fonte, modo, segundos). "trecho" corta de uma gravação longa;
# "repete" junta um som curto com pausas; "inteiro" usa do jeito que é;
# "cresce" é um trecho que começa baixo.
SONS = {
    "sirene_classica": ("1464", "trecho", 8), "sirene_aerea": ("c:Civil-defense-siren-waver.ogg", "trecho", 14),
    "sirene_continua": ("c:Civil-defense-siren-constant.ogg", "trecho", 12), "sirene_alerta": ("3259", "trecho", 12),
    "sirene_ambulancia": ("1463", "trecho", 6), "sirene_policia": ("0886", "trecho", 9), "sirene_policia2": ("0887", "trecho", 9),
    "sirene_bombeiro": ("c:Motorsirene_-_Feuerwehralarm.ogg", "trecho", 10), "sirene_veiculo": ("2731", "trecho", 8),
    "sirene_navio": ("3508", "inteiro", 6), "sirene_navio2": ("0261", "inteiro", 9),
    "alarme_evacuar": ("3413", "trecho", 10), "alarme_evacuar2": ("3411", "trecho", 5), "alarme_evacuar3": ("3412", "trecho", 5),
    "alarme_incendio": ("c:NFPA_Fire_Alarm.ogg", "inteiro", 8), "alarme_sirene_predio": ("2249", "trecho", 6),
    "alarme_fumaca": ("0800", "trecho", 8), "alarme_fumaca2": ("c:Smoke_alarm.ogg", "trecho", 8), "alarme_gas": ("0925", "inteiro", 4),
    "buzina_eletronica": ("0173", "inteiro", 6), "buzina_eletronica2": ("0089", "inteiro", 6), "alarme_piezo": ("1592", "trecho", 6),
    "despertador_mecanico": ("2814", "trecho", 7), "despertador_corda": ("2811", "inteiro", 6), "despertador_longo": ("1374", "trecho", 7),
    "despertador_digital": ("2256", "inteiro", 10), "campainha_escola": ("1925", "trecho", 6), "passagem_nivel": ("1064", "trecho", 8),
    "bipe_pager": ("3513", "inteiro", 8), "pager_texto": ("3514", "inteiro", 10), "monitor_bipe": ("c:Heart_Monitor_Beep--freesound.org.oga", "trecho", 8),
    "eletrocardiograma": ("0456", "inteiro", 9), "parada_cardiaca": ("1309", "trecho", 10), "parada_cardiaca2": ("1310", "trecho", 10),
    "interfone": ("2375", "repete", 5), "chamada_enfermagem": ("2365", "inteiro", 7), "campainha_porta": ("2880", "inteiro", 8),
    "elevador": ("2115", "inteiro", 5), "alto_falante": ("1605", "inteiro", 8),
    "sirene_fabrica": ("c:Folha_de_S._Paulo_6pm_Siren.wav", "trecho", 10), "gongo_forte": ("1483", "inteiro", 9),
    "sinos_igreja": ("0829", "trecho", 10), "relogio_parede": ("3361", "inteiro", 10),
    "passaros": ("0999", "trecho", 12), "passaros_manha": ("1906", "trecho", 12), "galo": ("0283", "repete", 8), "gongo_suave": ("1482", "inteiro", 9),
    "radar": ("1920", "trecho", 8), "sonar_agudo": ("1921", "trecho", 8), "robo": ("1973", "repete", 4), "robo2": ("1977", "repete", 3),
    "progressivo_guerra": ("c:Civil-defense-siren-waver.ogg", "cresce", 16), "progressivo_pager": ("3513", "cresce", 8),
    "progressivo_despertador": ("2814", "cresce", 12), "progressivo_evacuar": ("3413", "cresce", 15),
    "sonar": ("1416", "trecho", 8), "sinos_vento": ("2079", "repete", 5), "sinos_borboleta": ("2087", "repete", 5), "passarinho": ("1667", "repete", 5),
    "curto_aviso": ("2059", "repete", 3), "curto_aviso2": ("2063", "repete", 3), "curto_ideia": ("1398", "inteiro", 4),
    "curto_bronze": ("2703", "inteiro", 4), "curto_buzina": ("1584", "repete", 3),
}


def ler(caminho):
    b = subprocess.run(["ffmpeg", "-v", "error", "-i", caminho, "-af", "highpass=f=55", "-ac", "1", "-ar", str(SR), "-f", "f32le", "-"],
                       capture_output=True, check=True).stdout
    return np.frombuffer(b, np.float32).astype(np.float64)


def niveis(x, passo=0.05):
    n = int(passo * SR)
    q = x[: len(x) // n * n].reshape(-1, n)
    return 20 * np.log10(np.sqrt((q ** 2).mean(1)) + 1e-7), n


def aparar(x, folga=0.04):
    r, n = niveis(x)
    quente = np.where(r > np.percentile(r, 98) - 32)[0]
    if not len(quente):
        return x
    f = int(folga * SR)
    return x[max(0, quente[0] * n - f): min(len(x), (quente[-1] + 1) * n + f)]


def melhor_trecho(x, seg):
    tam = int(seg * SR)
    if len(x) <= tam:
        return x
    e = np.concatenate([[0], np.cumsum(x ** 2)])
    passo = SR // 10
    # O trecho mais cheio e parelho: energia alta sem um pico isolado mandar.
    melhor, onde = -1, 0
    for i in range(0, len(x) - tam, passo):
        partes = [(e[i + (k + 1) * tam // 8] - e[i + k * tam // 8]) for k in range(8)]
        nota = np.mean(np.sqrt(partes))
        if nota > melhor:
            melhor, onde = nota, i
    return x[onde: onde + tam]


def emendar(x, seg=0.18):
    """O fim se dissolve no começo: repete sem estalo."""
    n = min(int(seg * SR), len(x) // 4)
    t = np.linspace(0, np.pi / 2, n)
    ini = x[:n] * np.sin(t) + x[-n:] * np.cos(t)
    return np.concatenate([ini, x[n:-n]])


def bordas(x, entra=0.005, sai=0.06):
    x = x.copy()
    a, b = int(entra * SR), int(sai * SR)
    x[:a] *= np.linspace(0, 1, a)
    x[-b:] *= np.linspace(1, 0, b)
    return x


def montar(x, modo, seg):
    if modo == "trecho":
        return emendar(melhor_trecho(aparar(x), seg))
    if modo == "cresce":
        y = melhor_trecho(aparar(x), seg)
        while len(y) < seg * SR * 0.9 and len(y) < 8 * SR:
            y = np.concatenate([y, y])
        return bordas(y * 10 ** (np.linspace(-24, 0, len(y)) / 20))
    y = bordas(aparar(x)[: int(seg * SR)])
    if modo == "inteiro":
        return np.concatenate([y, np.zeros(int(0.35 * SR))])
    pausa = np.zeros(int(min(0.9, 0.25 + len(y) / SR * 0.35) * SR))
    saida = y
    while len(saida) < seg * SR:
        saida = np.concatenate([saida, pausa, y])
    return np.concatenate([saida, pausa])


def lufs(x):
    r = subprocess.run(["ffmpeg", "-hide_banner", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-", "-af", "ebur128=framelog=quiet", "-f", "null", "-"],
                       input=x.astype(np.float32).tobytes(), capture_output=True).stderr.decode("utf-8", "replace")
    return float(r.split("Integrated loudness:")[1].split("I:")[1].split("LUFS")[0])


def igualar(x):
    """Leva ao volume alvo, com um limitador suave nos picos."""
    x = x / (np.max(np.abs(x)) + 1e-9) * 0.9
    for _ in range(4):
        ganho = ALVO_LUFS - lufs(x if len(x) > SR else np.tile(x, 4))
        if abs(ganho) < 0.4:
            break
        y = x * 10 ** (min(ganho, 10) / 20)
        # Acima de 0,8 comprime devagar: o som fica mais alto sem rachar.
        m = np.abs(y)
        x = np.where(m > 0.8, np.sign(y) * (0.8 + 0.17 * np.tanh((m - 0.8) / 0.17)), y)
    return x / max(1.0, np.max(np.abs(x)) / 0.97)


if __name__ == "__main__":
    bsb, com, raw = sys.argv[1:4]
    total = 0
    for nome, (fonte, modo, seg) in SONS.items():
        origem = os.path.join(com, fonte[2:]) if fonte.startswith("c:") else os.path.join(bsb, fonte + ".ogg")
        y = igualar(montar(ler(origem), modo, seg))
        destino = os.path.join(raw, nome + ".ogg")
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-", "-map_metadata", "-1",
                        "-c:a", "libvorbis", "-q:a", "4", destino], input=y.astype(np.float32).tobytes(), check=True)
        kb = os.path.getsize(destino) // 1024
        total += kb
        clip = (np.abs(y) > 0.8).mean() * 100
        print(f"{nome:24} {len(y)/SR:5.1f}s {lufs(y if len(y) > SR else np.tile(y, 4)):6.1f} LUFS pico {np.max(np.abs(y)):.2f} limitado {clip:4.1f}% emenda {abs(y[0]-y[-1]):.3f} {kb} KB")
    print(len(SONS), "sons,", total, "KB")
