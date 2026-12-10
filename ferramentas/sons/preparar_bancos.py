"""
Sons de bancos livres no GitHub, prontos para o Plantão Seguro:
- wyzowl/sfx-kit (CC0 1.0)
- facebookincubator/Meta-open-sound, pacote oculus-audio-pack (CC0 1.0)
- aosp-mirror/platform_frameworks_base, data/sounds (Apache 2.0, Android Open Source Project)

Corta, repete os curtos com pausa e iguala o volume (mesmo método de preparar_gravacoes.py).
Uso: python preparar_bancos.py <pasta_com_os_arquivos_baixados> <saida_raw>
"""
import os
import subprocess
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import preparar_gravacoes as pg  # noqa: E402

# id: (arquivo, modo, segundos). "inicio" usa o começo do arquivo (alarmes já
# feitos para repetir); "repete" junta um som curto com pausas.
SONS = {
    # Alarmes do Android: feitos para acordar sem assustar.
    "android_argon": ("Argon.ogg", "inteiro", 8), "android_carbon": ("Carbon.ogg", "inteiro", 7),
    "android_helium": ("Helium.ogg", "inteiro", 9), "android_neon": ("Neon.ogg", "inicio", 14),
    "android_oxygen": ("Oxygen.ogg", "repete", 7), "android_platinum": ("Platinum.ogg", "inteiro", 8),
    "android_osmium": ("Osmium.ogg", "repete", 7), "android_krypton": ("Krypton.ogg", "inteiro", 6),
    "android_timing": ("Timing.ogg", "repete", 8),
    "android_awaken": ("Awaken_OG7_1ch_48k.ogg", "inicio", 14), "android_rise": ("Rise_OG7_1ch_48k.ogg", "inteiro", 10),
    "android_gallop": ("Gallop_OG7_1ch_48k.ogg", "inteiro", 11), "android_bounce": ("Bounce_OG7_1ch_48k.ogg", "inteiro", 14),
    "android_sway": ("Sway_OG7_1ch_48k.ogg", "inicio", 14), "android_orbit": ("Orbit_OG7_1ch_48k.ogg", "inteiro", 11),
    # Toques de chamada do Android.
    "toque_atria": ("Atria.ogg", "inicio", 14), "toque_luna": ("Luna.ogg", "inteiro", 8),
    "toque_titania": ("Titania.ogg", "inicio", 14), "toque_sedna": ("Sedna.ogg", "repete", 8),
    "toque_oberon": ("Oberon.ogg", "inteiro", 7), "toque_ganymede": ("Ganymede.ogg", "inteiro", 10),
    "toque_callisto": ("Callisto.ogg", "inicio", 14),
    # sfx-kit
    "telefone_classico": ("phone-ring-classic.wav", "repete", 8), "telefone_moderno": ("phone-ring-modern.wav", "repete", 8),
    "despertador_simples": ("time-alarm.wav", "repete", 8), "campainha_casa": ("props-doorbell.wav", "repete", 7),
    "sino_balcao": ("props-shop-bell.wav", "repete", 6), "aviso_sininho": ("notification-success-chime.wav", "repete", 5),
    "aviso_dim_dim": ("notification-success-ding-ding.wav", "repete", 5), "aviso_fanfarra": ("notification-success-fanfare.wav", "repete", 4),
    "aviso_floreio": ("notification-success-flourish.wav", "repete", 4), "aviso_ding": ("tone-ding-mid.wav", "repete", 5),
    # Meta
    "violao_comeco": ("MUSCStngr_AcousticGuitarPositive_OS_01.ogg", "repete", 7), "violao_fim": ("MUSCStngr_AcousticGuitarPositive_OS_02.ogg", "repete", 7),
    "guitarra_comeco": ("MUSCStngr_ElectricGuitarPositive_OS_02.ogg", "repete", 6), "guitarra_fim": ("MUSCStngr_ElectricGuitarPositive_OS_01.ogg", "repete", 6),
    "marimba_subida": ("MUSCStngr_LevelUpMallet_OS_01.ogg", "repete", 6), "orquestra_curta": ("MUSCStngr_LevelUpOrchestral_OS_01.ogg", "repete", 5),
    "orquestra": ("MUSCStngr_LevelUpOrchestral_OS_02.ogg", "repete", 6), "piano_vitoria": ("MUSCStngr_VictoryPiano_OS_01.ogg", "repete", 6),
    "sinos_de_vento": ("MUSCChim_WindChimes_LOOP_01.ogg", "trecho", 12), "praia": ("AMBSea_BeachWavesStonesBirds_LOOP_01.ogg", "trecho", 14),
}


def preparar(x, modo, seg):
    if modo == "inicio":
        return pg.emendar(pg.aparar(x)[: int(seg * pg.SR)])
    return pg.montar(x, modo, seg)


if __name__ == "__main__":
    origem, raw = sys.argv[1:3]
    for nome, (arquivo, modo, seg) in SONS.items():
        y = pg.igualar(preparar(pg.ler(os.path.join(origem, arquivo)), modo, seg))
        destino = os.path.join(raw, nome + ".ogg")
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ar", str(pg.SR), "-ac", "1", "-i", "-", "-map_metadata", "-1",
                        "-c:a", "libvorbis", "-q:a", "4", destino], input=y.astype(np.float32).tobytes(), check=True)
        print(f"{nome:22} {len(y) / pg.SR:5.1f}s {pg.lufs(y if len(y) > pg.SR else np.tile(y, 4)):6.1f} LUFS")
