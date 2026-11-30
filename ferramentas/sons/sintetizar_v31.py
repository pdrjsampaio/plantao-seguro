"""
Segunda leva de sons do Plantão Seguro: instrumentos sintetizados, com eco.

Tudo é gerado matematicamente aqui (nenhuma amostra nem melodia de terceiros).
O eco é circular: a cauda do fim volta no começo, então cada som repete sem emenda.

Uso: python sintetizar_v31.py <pasta_wav> [nome ...]
Depois: ffmpeg -i nome.wav -c:a libvorbis -q:a 4 nome.ogg
"""
import os
import sys
import wave

import numpy as np

SR = 44100
SEMENTE = 20261128


# ---------------------------------------------------------------- base

def tempo(dur):
    return np.arange(int(round(dur * SR))) / SR


def nota(n):
    """Nota MIDI (69 = lá 440 Hz) para Hz."""
    return 440.0 * 2 ** ((n - 69) / 12)


def vazio(dur):
    return np.zeros(int(round(dur * SR)))


def por(alvo, trecho, em):
    """Soma um trecho; o que passa do fim volta no começo (loop sem emenda)."""
    i = (int(round(em * SR)) + np.arange(len(trecho))) % len(alvo)
    np.add.at(alvo, i, trecho)


def envelope(n, ataque=0.004, soltar=0.01):
    e = np.ones(n)
    a, r = max(1, int(ataque * SR)), max(1, int(soltar * SR))
    e[:a] *= np.linspace(0, 1, a)[: len(e[:a])]
    e[-r:] *= np.linspace(1, 0, r)[-len(e[-r:]):]
    return e


def eco(s, mistura=0.25, cauda=1.2):
    """Reverberação circular com ruído que decai."""
    n = len(s)
    rng = np.random.default_rng(SEMENTE)
    m = int(cauda * SR)
    ri = rng.standard_normal(m) * np.exp(-np.arange(m) / SR * 6.0 / cauda)
    ri = np.convolve(ri, np.ones(5) / 5, "same")  # tira o chiado agudo
    ri /= np.sqrt(np.sum(ri ** 2)) + 1e-9
    circ = np.zeros(n)
    np.add.at(circ, np.arange(m) % n, ri)
    molhado = np.real(np.fft.ifft(np.fft.fft(s) * np.fft.fft(circ)))
    molhado *= (np.sqrt(np.mean(s ** 2)) / (np.sqrt(np.mean(molhado ** 2)) + 1e-9))
    return s * (1 - mistura) + molhado * mistura


def fechar(s, drive=1.3, pico=0.9):
    s = s / (np.max(np.abs(s)) + 1e-9)
    s = np.tanh(drive * s) / np.tanh(drive)
    return s / (np.max(np.abs(s)) + 1e-9) * pico


def fase_fechada(f):
    """Fase que termina num número inteiro de ciclos."""
    fase = np.cumsum(f) / SR
    return 2 * np.pi * fase * (max(1, round(fase[-1])) / fase[-1])


def harmonicos(fase, f_max, queda=1.0, impares=False):
    s = np.zeros_like(fase)
    for k in range(1, 30, 2 if impares else 1):
        if k * f_max > 14000:
            break
        s += np.sin(k * fase) / k ** queda
    return s


# ---------------------------------------------------------------- instrumentos

def sino(f, dur, brilho=1.0):
    t = tempo(dur)
    s = np.zeros_like(t)
    for m, a, d in ((0.5, 0.25, 1.4), (1, 1, 2.2), (2.01, .55 * brilho, 3.2), (2.76, .38 * brilho, 4.2), (4.07, .25 * brilho, 6), (5.4, .15 * brilho, 8)):
        if f * m < 15000:
            s += a * np.sin(2 * np.pi * f * m * t) * np.exp(-t * d)
    return s * envelope(len(t), 0.002, 0.08)


def marimba(f, dur=0.9):
    t = tempo(dur)
    s = np.sin(2 * np.pi * f * t) * np.exp(-t * 6)
    s += 0.35 * np.sin(2 * np.pi * f * 3.93 * t) * np.exp(-t * 18)
    s += 0.12 * np.sin(2 * np.pi * f * 9.2 * t) * np.exp(-t * 45) if f * 9.2 < 15000 else 0
    return s * envelope(len(t), 0.002, 0.05)


def piano(f, dur=1.6):
    t = tempo(dur)
    s = np.zeros_like(t)
    for k in range(1, 12):
        fk = f * k * np.sqrt(1 + 0.0004 * k * k)
        if fk > 13000:
            break
        s += np.sin(2 * np.pi * fk * t) * np.exp(-t * (1.6 + 0.8 * k)) / k ** 1.15
    return s * envelope(len(t), 0.003, 0.08)


def corda(f, dur=1.5, brilho=0.5):
    """Corda dedilhada (Karplus-Strong)."""
    n, p = int(dur * SR), int(round(SR / f))
    rng = np.random.default_rng(int(f * 10))
    buf = rng.uniform(-1, 1, p)
    buf = brilho * buf + (1 - brilho) * np.roll(buf, 1)
    blocos = []
    for _ in range(n // p + 1):
        blocos.append(buf.copy())
        buf = 0.996 * 0.5 * (buf + np.roll(buf, 1))
    s = np.concatenate(blocos)[:n]
    return s * envelope(n, 0.001, 0.1)


def metal(f, dur):
    """Metal de fanfarra: começa fechado e abre."""
    t = tempo(dur)
    vib = 1 + 0.004 * np.sin(2 * np.pi * 5.2 * t) * np.clip(t * 3 - 0.4, 0, 1)
    fase = 2 * np.pi * np.cumsum(f * vib) / SR
    s = np.zeros_like(t)
    for k in range(1, 16):
        if f * k > 12000:
            break
        s += np.sin(k * fase) / k * (1 - np.exp(-t * 40 / k))
    return s * envelope(len(t), 0.02, 0.08) * (0.8 + 0.2 * np.exp(-t * 6))


def manto(f, dur, ataque=0.5):
    """Acorde macio, com três vozes levemente desafinadas."""
    t = tempo(dur)
    s = np.zeros_like(t)
    for d in (-0.003, 0, 0.003):
        fase = 2 * np.pi * f * (1 + d) * t
        s += np.sin(fase) + 0.4 * np.sin(2 * fase) + 0.15 * np.sin(3 * fase)
    return s / 3 * envelope(len(t), min(ataque, dur / 2), min(ataque, dur / 2))


def flauta(f, dur):
    t = tempo(dur)
    vib = 1 + 0.005 * np.sin(2 * np.pi * 5 * t) * np.clip(t * 4, 0, 1)
    fase = 2 * np.pi * np.cumsum(f * vib) / SR
    return (np.sin(fase) + 0.25 * np.sin(2 * fase) + 0.1 * np.sin(3 * fase)) * envelope(len(t), 0.04, 0.08)


def sintetizador(f, dur, queda=5.0):
    t = tempo(dur)
    s = harmonicos(2 * np.pi * f * t, f, 1.1) + 0.6 * harmonicos(2 * np.pi * f * 1.006 * t, f, 1.1)
    return s * np.exp(-t * queda) * envelope(len(t), 0.004, 0.03)


def bipe(f, dur, cheio=0.4):
    t = tempo(dur)
    fase = 2 * np.pi * f * t
    s = np.sin(fase) + cheio * np.sin(2 * fase) + cheio * 0.5 * np.sin(3 * fase)
    return s * envelope(len(t), 0.003, 0.01)


def buzinaço(fs, dur):
    t = tempo(dur)
    s = sum(harmonicos(2 * np.pi * f * t, f, 0.8) for f in fs)
    return s * envelope(len(t), 0.015, 0.03)


def tambor(f0=160, dur=0.35):
    t = tempo(dur)
    f = f0 * np.exp(-t * 14) + 50
    s = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 9)
    rng = np.random.default_rng(7)
    return s + 0.25 * rng.standard_normal(len(t)) * np.exp(-t * 60)


def tocar(dur, passos, instrumento, forca=1.0):
    """passos: (quando, nota MIDI, duração) ou (quando, nota, duração, força)."""
    s = vazio(dur)
    for p in passos:
        por(s, instrumento(nota(p[1]), p[2]) * forca * (p[3] if len(p) > 3 else 1), p[0])
    return s


def varrer(dur, f):
    t = tempo(dur)
    return t, fase_fechada(f(t))


# ---------------------------------------------------------------- começo e fim de plantão

def kalimba(f, dur=1.4):
    """Lâmina de metal dedilhada: macia, com um estalo curto."""
    t = tempo(dur)
    s = np.sin(2 * np.pi * f * t) * np.exp(-t * 3.2)
    s += 0.18 * np.sin(2 * np.pi * f * 2 * t) * np.exp(-t * 5)
    s += 0.10 * np.sin(2 * np.pi * f * 5.4 * t) * np.exp(-t * 22) if f * 5.4 < 15000 else 0
    return s * envelope(len(t), 0.003, 0.12)


def grave(f, dur=0.8):
    t = tempo(dur)
    return (np.sin(2 * np.pi * f * t) + 0.3 * np.sin(4 * np.pi * f * t)) * np.exp(-t * 3) * envelope(len(t), 0.012, 0.1)


def base_de_acordes(dur, acordes, forca):
    """acordes: (quando, duração, notas); entram e saem macios."""
    s = vazio(dur)
    for q, d, ns in acordes:
        for n in ns:
            por(s, manto(nota(n), d + .5, .45) * forca, q)
    return s


def comeco_plantao():
    """Nascer do dia: kalimba que sobe sobre acordes abertos."""
    s = base_de_acordes(8.0, [(0, 2, (60, 64, 67, 74)), (2, 2, (57, 64, 67, 72)), (4, 2, (53, 60, 64, 69)), (6, 2, (55, 62, 67, 71))], .13)
    frase = [67, 72, 74, 76, 72, 76, 79, 81, 69, 72, 76, 79, 71, 74, 79, 83]
    s += tocar(8.0, [(k * .5, n, 1.5, .75 + .25 * (k % 4 == 0)) for k, n in enumerate(frase)], kalimba, .9)
    s += tocar(8.0, [(k * .5 + .25, n + 12, 1.0, .28) for k, n in enumerate(frase)], kalimba)
    s += tocar(8.0, [(0, 48, 1.2), (2, 45, 1.2), (4, 41, 1.2), (6, 43, 1.2)], grave, .7)
    return fechar(eco(s, .28, 1.8), 1.5)


def comeco_horizonte():
    """Acordes largos que abrem, com sinos no alto."""
    s = base_de_acordes(8.0, [(0, 4, (50, 57, 62, 66, 69)), (4, 4, (55, 59, 62, 66, 71))], .22)
    s += tocar(8.0, [(0, 81, 2.4), (.75, 78, 2.2, .7), (1.5, 86, 2.6), (3, 83, 2, .6), (4, 83, 2.4), (4.75, 79, 2.2, .7), (5.5, 86, 2.6), (7, 78, 2, .6)], lambda f, d: sino(f, d, .35), .42)
    s += tocar(8.0, [(0, 38, 1.4), (2, 38, 1.4, .7), (4, 43, 1.4), (6, 43, 1.4, .7)], grave, .7)
    return fechar(eco(s, .34, 2.2), 1.4)


def comeco_passo():
    """Pulso leve e animado, para acordar sem susto."""
    s = tocar(6.4, [(k * .4, n, .9, 1 if k % 4 == 0 else .6) for k, n in enumerate([69, 73, 76, 73, 71, 74, 78, 74, 66, 69, 73, 69, 68, 71, 76, 71])], marimba, .9)
    s += tocar(6.4, [(k * .8, n, .7) for k, n in enumerate([45, 45, 47, 47, 42, 42, 40, 40])], grave, .8)
    s += base_de_acordes(6.4, [(0, 1.6, (57, 61, 64)), (1.6, 1.6, (59, 62, 66)), (3.2, 1.6, (54, 57, 61)), (4.8, 1.6, (52, 56, 59))], .10)
    return fechar(eco(s, .2, 1.2), 1.6)


def comeco_energia():
    s = tocar(4.0, [(i * .25, n, .5) for i, n in enumerate([57, 64, 69, 64, 72, 69, 76, 72, 60, 67, 72, 67, 76, 72, 79, 76])], sintetizador)
    for i in range(8):
        por(s, tambor(150) * 1.4, i * .5)
    return fechar(eco(s, .15), 1.8)


def comeco_sinos():
    s = tocar(4.0, [(0, 72, 2), (.4, 76, 2), (.8, 79, 2), (1.2, 84, 2.4), (2.2, 79, 1.5, .7), (2.6, 84, 1.5, .8)], sino)
    return fechar(eco(s, .3), 1.3)


def comeco_firme():
    s = vazio(3.0)
    for i in range(3):
        por(s, buzinaço([nota(58), nota(65)], .32) * .6, i * .45)
    por(s, buzinaço([nota(62), nota(69)], .8) * .7, 1.35)
    return fechar(eco(s, .12), 1.6)


def comeco_piano():
    s = tocar(5.0, [(0, 60, 2), (0, 64, 2), (0, 67, 2), (.6, 72, 1.6), (.9, 74, 1.6), (1.2, 76, 2), (2.0, 65, 2), (2.0, 69, 2), (2.0, 72, 2), (2.6, 77, 1.6), (2.9, 79, 1.8), (3.3, 84, 2)], piano)
    return fechar(eco(s, .25), 1.3)


def comeco_contagem():
    s = vazio(4.0)
    for i in range(3):
        por(s, bipe(660, .16), i * .7)
    por(s, bipe(1320, .9), 2.1)
    return fechar(eco(s, .12), 1.5)


def fim_plantao():
    """Fim de tarde: kalimba que desce devagar e repousa."""
    s = base_de_acordes(8.0, [(0, 2, (53, 60, 64, 69)), (2, 2, (55, 59, 62, 67)), (4, 4, (48, 55, 64, 67, 71))], .15)
    s += tocar(8.0, [(0, 84, 1.8), (.5, 81, 1.8, .8), (1, 79, 1.8, .9), (1.5, 76, 1.8, .7), (2, 83, 1.8), (2.5, 79, 1.8, .8), (3, 74, 1.8, .9), (4, 76, 2), (4.5, 79, 2, .7), (5, 84, 2.4, .9), (6, 72, 2.2, .6)], kalimba, .9)
    s += tocar(8.0, [(0, 41, 1.4), (2, 43, 1.4), (4, 36, 1.8), (6, 36, 1.4, .6)], grave, .7)
    return fechar(eco(s, .34, 2.0), 1.4)


def fim_por_do_sol():
    """Violão macio com acordes ao fundo."""
    s = base_de_acordes(8.0, [(0, 2, (57, 61, 64)), (2, 2, (54, 57, 61)), (4, 2, (50, 57, 62)), (6, 2, (52, 56, 59))], .10)
    passos = []
    for q, ns in ((0, (45, 57, 61, 64)), (2, (42, 54, 57, 61)), (4, (38, 50, 57, 62)), (6, (40, 52, 56, 59))):
        passos += [(q + k * .25, ns[m], 2.0, .9 if k == 0 else .6) for k, m in enumerate((0, 1, 2, 3, 2, 3, 1, 2))]
    s += tocar(8.0, passos, lambda f, d: corda(f, d, .22), .9)
    return fechar(eco(s, .26, 1.6), 1.4)


def fim_noite():
    """Acalanto de sinos suaves."""
    s = base_de_acordes(8.0, [(0, 4, (55, 62, 66, 71)), (4, 4, (48, 55, 64, 71))], .2)
    s += tocar(8.0, [(0, 79, 2), (.67, 78, 2, .7), (1.33, 74, 2, .8), (2.67, 71, 2, .7), (4, 76, 2), (4.67, 74, 2, .7), (5.33, 71, 2, .8), (6.67, 67, 2, .6)], lambda f, d: sino(f, d, .25), .5)
    return fechar(eco(s, .38, 2.2), 1.3)


def fim_missao():
    s = tocar(4.4, [(0, 72, .18), (.2, 76, .18), (.4, 79, .18), (.6, 84, .7), (1.4, 81, .3), (1.75, 84, 1.4)], metal)
    s += tocar(4.4, [(.6, 76, .7, .5), (1.75, 79, 1.4, .5), (1.75, 72, 1.4, .5)], metal)
    return fechar(eco(s, .25), 1.5)


def fim_violao():
    s = tocar(5.0, [(0, 52, 2), (.12, 59, 2), (.24, 64, 2), (.36, 68, 2), (.48, 71, 2), (1.4, 57, 2), (1.52, 64, 2), (1.64, 69, 2), (1.76, 73, 2), (2.8, 52, 2.4), (2.9, 59, 2.4), (3.0, 64, 2.4), (3.1, 71, 2.4), (3.2, 76, 2.4)], corda)
    return fechar(eco(s, .2), 1.3)


def fim_descanso():
    s = vazio(6.0)
    for q, ns in ((0, (60, 64, 67, 71)), (2, (57, 60, 64, 67)), (4, (53, 57, 60, 65))):
        for n in ns:
            por(s, manto(nota(n), 2.4, .5) * .4, q)
    s += tocar(6.0, [(.5, 79, .8), (1.3, 76, .8), (2.5, 76, .8), (3.3, 72, .8), (4.5, 72, 1.4)], flauta, .6)
    return fechar(eco(s, .35, 1.8), 1.2)


def fim_marimba():
    s = tocar(3.6, [(0, 84, .8), (.2, 79, .8), (.4, 76, .8), (.6, 79, .8), (.8, 72, 1), (1.4, 77, .8), (1.6, 76, .8), (1.8, 74, .8), (2.0, 72, 1.2), (2.0, 64, 1.2)], marimba)
    return fechar(eco(s, .2), 1.4)


def fim_apito():
    s = vazio(3.6)
    for q, d in ((0, .35), (.5, .35), (1.0, 1.1)):
        t = tempo(d)
        f = 2350 + 130 * np.sign(np.sin(2 * np.pi * 34 * t))
        por(s, np.sin(2 * np.pi * np.cumsum(f) / SR) * envelope(len(t), .02, .05), q)
    return fechar(eco(s, .15), 1.2)


# ---------------------------------------------------------------- sirenes

def sirene_ambulancia():
    t, fase = varrer(6.4, lambda t: np.where((t // .4) % 2 == 0, 960.0, 770.0))
    return fechar(eco(harmonicos(fase, 960, 1.0, True), .1), 1.7)


def sirene_bombeiro():
    def f(t):
        x = (t % 4.5) / 4.5
        return 330 + 420 * np.where(x < .35, 1 - np.exp(-x * 9), np.exp(-(x - .35) * 2.6) * (1 - np.exp(-.35 * 9)))
    t, fase = varrer(9.0, f)
    return fechar(eco(harmonicos(fase, 750, .9), .18), 1.8)


def sirene_policia():
    def f(t):
        rapida = 650 + 750 * (.5 - .5 * np.cos(2 * np.pi * t * 3.5))
        lenta = 650 + 750 * (.5 - .5 * np.cos(2 * np.pi * t * .5))
        return np.where(t < 4, lenta, rapida)
    t, fase = varrer(8.0, f)
    return fechar(eco(harmonicos(fase, 1400, 1.0), .1), 1.7)


def sirene_aerea():
    def f(t):
        return 300 + 160 * (.5 - .5 * np.cos(2 * np.pi * t / 8))
    t, fase = varrer(8.0, f)
    _, fase2 = varrer(8.0, lambda t: f(t) * 1.2)
    return fechar(eco(harmonicos(fase, 460, .9) + harmonicos(fase2, 560, .9), .25), 1.9)


def sirene_phaser():
    t, fase = varrer(3.0, lambda t: 700 + 1100 * ((t * 10) % 1))
    return fechar(harmonicos(fase, 1800, 1.1), 1.7)


def sirene_navio():
    s = vazio(5.0)
    por(s, buzinaço([98, 147, 196], 2.6), 0)
    por(s, buzinaço([98, 147, 196], 1.0), 3.2)
    return fechar(eco(s, .25), 2.2)


# ---------------------------------------------------------------- alarmes intensos

def alarme_carro():
    blocos = [
        lambda t: 800 + 900 * ((t * 4) % 1), lambda t: np.where((t * 6).astype(int) % 2 == 0, 1500.0, 1000.0),
        lambda t: 1700 - 900 * ((t * 3) % 1), lambda t: 900 + 600 * (.5 - .5 * np.cos(2 * np.pi * 8 * t)),
    ]
    t = tempo(1.2)
    s = np.concatenate([harmonicos(2 * np.pi * np.cumsum(f(t)) / SR, 1800, 1.1) * envelope(len(t), .01, .02) for f in blocos])
    return fechar(s, 1.8)


def alarme_reator():
    s = vazio(4.0)
    for i in range(2):
        t = tempo(1.2)
        f = 320 + 260 * (t / 1.2)
        por(s, harmonicos(2 * np.pi * np.cumsum(f) / SR, 580, .8) * envelope(len(t), .03, .08), i * 2.0)
    return fechar(eco(s, .2), 2.2)


def alarme_evacuar():
    t = tempo(3.0)
    f = 500 + 700 * ((t % 1.0) / .85).clip(0, 1)
    s = harmonicos(2 * np.pi * np.cumsum(f) / SR, 1200, 1.0) * ((t % 1.0) < .85)
    s = np.convolve(s, np.ones(8) / 8, "same")
    return fechar(s, 1.7)


def despertador_mecanico():
    s = vazio(2.4)
    for i in range(36):
        por(s, sino(1870 if i % 2 else 2210, .25, 1.4) * .8, i * .055)
    return fechar(eco(s, .08), 1.7)


def buzina_caminhao():
    s = vazio(3.0)
    for q, d in ((0, .3), (.4, .3), (.8, 1.2)):
        por(s, buzinaço([233, 277, 349], d), q)
    return fechar(eco(s, .12), 2.2)


def bipe_urgente():
    s = vazio(2.0)
    for g in range(2):
        for i in range(5):
            por(s, bipe(2300, .055, .7), g * 1.0 + i * .1)
    return fechar(s, 1.8)


def campainha_escola():
    s = vazio(3.0)
    t = tempo(2.2)
    s0 = sum(np.sin(2 * np.pi * f * t) * a for f, a in ((1180, 1), (1765, .7), (2930, .5), (4100, .3)))
    por(s, s0 * (.55 + .45 * np.sign(np.sin(2 * np.pi * 22 * t))) * envelope(len(t), .01, .3), 0)
    return fechar(eco(s, .15), 1.8)


# ---------------------------------------------------------------- hospital

def codigo_urgente():
    s = vazio(3.2)
    for q in (0, .2, .4, .75, .95):
        for k in (0, 1.6):
            por(s, bipe(nota(84 if q < .5 else 79), .14, .5), q + k)
    return fechar(eco(s, .12), 1.4)


def bomba_infusao():
    s = tocar(3.0, [(0, 76, .3), (.35, 79, .3), (.7, 76, .3), (1.5, 76, .3), (1.85, 79, .3), (2.2, 76, .3)], lambda f, d: bipe(f, d, .25))
    return fechar(eco(s, .12), 1.3)


def elevador():
    s = tocar(2.6, [(0, 76, 1.8), (.5, 72, 2.0)], sino)
    return fechar(eco(s, .35), 1.2)


def alto_falante():
    s = tocar(4.0, [(0, 67, 1.6), (.45, 72, 1.6), (.9, 76, 1.6), (1.35, 79, 2.4)], lambda f, d: sino(f, d, .5))
    return fechar(eco(s, .35, 1.6), 1.2)


def interfone():
    s = vazio(2.4)
    for q in (0, .5):
        t = tempo(.4)
        por(s, harmonicos(2 * np.pi * 140 * t, 140, .7) * envelope(len(t), .01, .02), q)
    return fechar(s, 2.0)


# ---------------------------------------------------------------- eletrônicos

def radar():
    s = vazio(2.4)
    for i in range(6):
        por(s, sintetizador(nota(88), .18, 16) * (1 - i * .13), i * .11)
        por(s, sintetizador(nota(83), .18, 16) * (1 - i * .13), 1.2 + i * .11)
    return fechar(eco(s, .25), 1.4)


def nave():
    t, fase = varrer(3.2, lambda t: 420 + 260 * np.sin(2 * np.pi * t * 2.5) + 60 * np.sin(2 * np.pi * t * 10))
    return fechar(eco(np.sin(fase) + .5 * np.sin(2 * fase) + .25 * np.sin(3 * fase), .25), 1.5)


def arcade():
    passos = [(i * .1, n, .14) for i, n in enumerate([72, 76, 79, 84, 79, 76, 72, 67, 74, 77, 81, 86, 81, 77, 74, 69])]
    def quad(f, d):
        t = tempo(d)
        return harmonicos(2 * np.pi * f * t, f, 1, True) * envelope(len(t), .003, .02)
    return fechar(tocar(2.0, passos, quad), 1.4)


def robo():
    s = vazio(2.4)
    rng = np.random.default_rng(3)
    for i in range(12):
        d = .07 + .06 * rng.random()
        t = tempo(d)
        f = rng.uniform(500, 2200)
        por(s, (np.sin(2 * np.pi * f * t) * (1 + .5 * np.sin(2 * np.pi * 60 * t))) * envelope(len(t), .004, .01), i * .14)
    return fechar(eco(s, .12), 1.4)


def pulso_grave():
    s = vazio(2.0)
    for i in range(4):
        por(s, tambor(220, .4) * 1.6, i * .5)
        por(s, sintetizador(nota(45), .4, 6), i * .5)
        por(s, sintetizador(nota(81), .15, 14) * .6, i * .5 + .25)
    return fechar(eco(s, .1), 2.0)


def sintetizador_noite():
    s = tocar(4.8, [(i * .2, n, .6) for i, n in enumerate([57, 60, 64, 69, 64, 60] * 2 + [53, 57, 60, 65, 60, 57] + [55, 59, 62, 67, 62, 59])], sintetizador)
    return fechar(eco(s, .25), 1.5)


# ---------------------------------------------------------------- progressivos

def progressivo_sinos():
    dur = 8.0
    s = vazio(dur)
    q = 0.0
    i = 0
    while q < 7.5:
        x = q / dur
        por(s, sino(nota([72, 76, 79, 84][i % 4]), .9) * (.25 + .75 * x), q)
        q += .9 - .68 * x
        i += 1
    return fechar(eco(s, .2), 1.4)


def progressivo_tambores():
    dur = 8.0
    s = vazio(dur)
    q = 0.0
    while q < 7.8:
        x = q / dur
        por(s, tambor(150 + 120 * x) * (.3 + .9 * x), q)
        if x > .5:
            por(s, bipe(900, .06) * (x - .4), q)
        q += .75 - .6 * x
    return fechar(eco(s, .12), 1.9)


def progressivo_metais():
    s = vazio(8.0)
    for i, n in enumerate([60, 62, 64, 65, 67, 69, 71, 72]):
        por(s, metal(nota(n), .85) * (.25 + .1 * i), i * 1.0)
        por(s, metal(nota(n + 7), .85) * (.1 * i), i * 1.0)
    return fechar(eco(s, .2), 1.6)


# ---------------------------------------------------------------- despertar

def amanhecer():
    s = vazio(9.0)
    for q, ns in ((0, (53, 60, 64, 69)), (3, (55, 62, 67, 71)), (6, (60, 64, 67, 72))):
        for n in ns:
            por(s, manto(nota(n), 3.4, .9) * .35, q)
    s += tocar(9.0, [(1.0, 81, 1.2), (2.2, 84, 1.2), (4.0, 83, 1.2), (5.2, 86, 1.2), (7.0, 84, 1.2), (8.0, 88, 1.2)], lambda f, d: sino(f, d, .4), .4)
    return fechar(eco(s, .35, 1.8), 1.3)


def passaros():
    s = vazio(6.0)
    rng = np.random.default_rng(11)
    for _ in range(13):
        q, base = rng.uniform(0, 5.6), rng.uniform(2400, 4200)
        for k in range(rng.integers(2, 6)):
            t = tempo(.09)
            f = base + 700 * np.sin(np.pi * t / .09 * rng.uniform(.6, 1.6))
            por(s, np.sin(2 * np.pi * np.cumsum(f) / SR) * envelope(len(t), .015, .03) * rng.uniform(.4, 1), q + k * .12)
    return fechar(eco(s, .3), 1.2)


def caixinha():
    s = tocar(5.6, [(i * .28, n, 1.6) for i, n in enumerate([84, 88, 91, 88, 86, 89, 93, 89, 84, 88, 91, 96, 93, 91, 88, 86, 84, 79, 84, 88])], lambda f, d: sino(f, d, .3))
    return fechar(eco(s, .25), 1.2)


def harpa():
    s = tocar(5.0, [(i * .14, n, 2) for i, n in enumerate([48, 55, 60, 64, 67, 72, 76, 79, 84, 88])] + [(2.4 + i * .14, n, 2) for i, n in enumerate([53, 60, 65, 69, 72, 77, 81, 84, 89])], corda)
    return fechar(eco(s, .35), 1.2)


def marimba_alegre():
    s = tocar(4.0, [(i * .25, n, .9) for i, n in enumerate([72, 76, 79, 76, 81, 79, 76, 79, 74, 77, 81, 77, 83, 81, 79, 74])], marimba)
    s += tocar(4.0, [(i * 1.0, n, 1.0) for i, n in enumerate([48, 57, 50, 55])], marimba)
    return fechar(eco(s, .18), 1.4)


def flauta_calma():
    s = tocar(6.0, [(0, 74, .9), (1.0, 76, .45), (1.5, 79, 1.2), (3.0, 81, .9), (4.0, 79, .45), (4.5, 74, 1.2)], flauta)
    return fechar(eco(s, .35, 1.8), 1.2)


def piano_manha():
    s = tocar(6.4, [(i * .4, n, 1.8) for i, n in enumerate([60, 67, 72, 76, 57, 64, 69, 72, 53, 60, 65, 69, 55, 62, 67, 71])] + [(0, 84, 2, .6), (1.6, 81, 2, .6), (3.2, 77, 2, .6), (4.8, 79, 2, .6)], piano)
    return fechar(eco(s, .25), 1.3)


def tigela():
    s = vazio(6.0)
    t = tempo(5.5)
    for f, a, d in ((294, 1, .5), (296, .6, .5), (795, .5, .9), (1490, .25, 1.5)):
        por(s, a * np.sin(2 * np.pi * f * t) * np.exp(-t * d) * envelope(len(t), .02, .4), 0)
    return fechar(eco(s, .3), 1.2)


# ---------------------------------------------------------------- discretos e curtos

def madeira():
    s = vazio(1.6)
    for q in (0, .18, .5):
        por(s, marimba(nota(69), .25), q)
    return fechar(eco(s, .15), 1.2)


def vidro():
    s = tocar(2.0, [(0, 96, 1.4), (.15, 100, 1.4)], sino)
    return fechar(eco(s, .3), 1.1)


def bolhas():
    s = vazio(2.0)
    for i in range(5):
        t = tempo(.12)
        f = 400 + 120 * i + 900 * t / .12
        por(s, np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 18) * envelope(len(t), .004, .02), i * .17)
    return fechar(eco(s, .2), 1.1)


def curto_sucesso():
    return fechar(eco(tocar(1.0, [(0, 79, .5), (.1, 84, .6)], marimba), .2), 1.3)


def curto_piano():
    return fechar(eco(tocar(1.4, [(0, 72, 1.1), (.0, 76, 1.1), (.14, 84, 1.1)], piano), .2), 1.3)


def curto_corda():
    return fechar(eco(tocar(1.2, [(0, 64, 1), (.09, 71, 1), (.18, 76, 1)], corda), .2), 1.3)


def curto_tambor():
    s = vazio(.8)
    for q in (0, .14, .28):
        por(s, tambor(200, .3), q)
    return fechar(s, 1.6)


NOMES = [
    "comeco_plantao", "comeco_horizonte", "comeco_passo", "comeco_energia", "comeco_sinos", "comeco_firme", "comeco_piano", "comeco_contagem",
    "fim_plantao", "fim_por_do_sol", "fim_noite", "fim_missao", "fim_violao", "fim_descanso", "fim_marimba", "fim_apito",
    "sirene_ambulancia", "sirene_bombeiro", "sirene_policia", "sirene_aerea", "sirene_phaser", "sirene_navio",
    "alarme_carro", "alarme_reator", "alarme_evacuar", "despertador_mecanico", "buzina_caminhao", "bipe_urgente", "campainha_escola",
    "codigo_urgente", "bomba_infusao", "elevador", "alto_falante", "interfone",
    "radar", "nave", "arcade", "robo", "pulso_grave", "sintetizador_noite",
    "progressivo_sinos", "progressivo_tambores", "progressivo_metais",
    "amanhecer", "passaros", "caixinha", "harpa", "marimba_alegre", "flauta_calma", "piano_manha", "tigela",
    "madeira", "vidro", "bolhas", "curto_sucesso", "curto_piano", "curto_corda", "curto_tambor",
]


def salvar(pasta, nome, s):
    with wave.open(os.path.join(pasta, nome + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((np.clip(s, -1, 1) * 32767).astype("<i2").tobytes())


if __name__ == "__main__":
    pasta = sys.argv[1]
    os.makedirs(pasta, exist_ok=True)
    for nome in sys.argv[2:] or NOMES:
        s = globals()[nome]()
        salvar(pasta, nome, s)
        rms = 20 * np.log10(np.sqrt(np.mean(s ** 2)) + 1e-9)
        print(f"{nome}: {len(s) / SR:.2f}s rms {rms:.1f} dB emenda {abs(s[0] - s[-1]):.3f}")
