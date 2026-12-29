#!/usr/bin/env python3
"""Generate original cinematic-mechanical tripod sounds as Minecraft Vorbis OGG files."""
from __future__ import annotations

import os
import pathlib
import subprocess
import sys

import numpy as np
import soundfile as sf

SR = 22050
OUT = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "build/generated/alienResources/assets/alien/sounds")
OUT.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(20261229)


def env_adsr(t, dur, attack=0.05, release=0.4, sustain=1.0):
    a = np.clip(t / max(attack, 1e-4), 0.0, 1.0)
    r = np.clip((dur - t) / max(release, 1e-4), 0.0, 1.0)
    return np.minimum(a, r) * sustain


def normalize(x, peak=0.88):
    maximum = float(np.max(np.abs(x)))
    if maximum < 1e-9:
        return x.astype(np.float32)
    return (x / maximum * peak).astype(np.float32)


def write_ogg(name, samples):
    wav = OUT / (name + ".wav")
    ogg = OUT / (name + ".ogg")
    sf.write(str(wav), normalize(samples), SR, subtype="PCM_16")
    subprocess.run([
        "ffmpeg", "-y", "-hide_banner", "-loglevel", "error",
        "-i", str(wav), "-ac", "1", "-ar", "22050",
        "-c:a", "libvorbis", "-q:a", "1", str(ogg)
    ], check=True)
    wav.unlink(missing_ok=True)
    print(f"Generated {ogg.name}: {ogg.stat().st_size} bytes")


# Distant warning horn: layered low machine resonances with a descending tail and outdoor echo.
dur = 4.8
t = np.arange(int(SR * dur), dtype=np.float64) / SR
env = env_adsr(t, dur, attack=0.95, release=1.25)
progress = np.clip((t - 0.65) / 3.65, 0.0, 1.0)
f0 = 58.0 - 11.0 * progress + 0.8 * np.sin(2.0 * np.pi * 0.17 * t)
phase = 2.0 * np.pi * np.cumsum(f0) / SR
base = np.zeros_like(t)
for mult, amp, detune in [(1, 0.55, 0), (2.01, 0.24, 0.8), (2.98, 0.18, -0.6),
                          (4.03, 0.11, 1.3), (5.07, 0.06, -1.0), (6.02, 0.035, 0.45)]:
    base += amp * np.sin(phase * mult + detune + 0.05 * np.sin(2.0 * np.pi * (0.21 + mult * 0.03) * t))
noise = rng.normal(0.0, 1.0, len(t))
breath = np.convolve(noise, np.ones(360) / 360.0, mode="same")
breath /= max(float(np.max(np.abs(breath))), 1e-8)
base += 0.07 * breath * np.sin(2.0 * np.pi * (f0 * 0.5) * t)
horn = base * env
for delay, gain in [(0.19, 0.26), (0.37, 0.16), (0.61, 0.10), (0.93, 0.055)]:
    offset = int(delay * SR)
    horn[offset:] += base[:-offset] * env[:-offset] * gain
write_ogg("tripod_horn", horn * 0.8)

# Footfall: low piston impact, steel plate ring and short pneumatic exhaust.
dur = 0.82
t = np.arange(int(SR * dur), dtype=np.float64) / SR
impact = np.exp(-t * 7.5)
pitch = 70.0 - 24.0 * np.clip(t / 0.55, 0.0, 1.0)
phase = 2.0 * np.pi * np.cumsum(pitch) / SR
low = np.sin(phase) * impact
clang = (np.sin(2.0 * np.pi * 415 * t) * np.exp(-t * 5.2) * 0.55
         + np.sin(2.0 * np.pi * 690 * t + 0.2) * np.exp(-t * 7.0) * 0.36
         + np.sin(2.0 * np.pi * 1140 * t + 0.7) * np.exp(-t * 9.5) * 0.20
         + np.sin(2.0 * np.pi * 1760 * t + 0.1) * np.exp(-t * 14.0) * 0.09)
white = rng.normal(0.0, 1.0, len(t))
strike = white * np.exp(-t * 48.0) * 0.10
hiss = rng.normal(0.0, 1.0, len(t)) * np.exp(-np.maximum(t - 0.18, 0.0) * 12.0) * (t > 0.18) * 0.035
write_ogg("tripod_step", low * 0.85 + clang * 0.7 + strike + hiss)

# Probe servo: piston extension, strained motor sweep, then a short locking clack.
dur = 1.15
t = np.arange(int(SR * dur), dtype=np.float64) / SR
sweep = 115.0 + 255.0 * np.sin(np.clip(t / 0.83, 0.0, 1.0) * np.pi / 2.0) ** 1.35
phase = 2.0 * np.pi * np.cumsum(sweep) / SR
motor = np.sin(phase) + 0.30 * np.sin(phase * 2.03) + 0.14 * np.sin(phase * 3.1)
motor *= np.exp(-np.maximum(t - 0.78, 0.0) * 9.0) * np.clip(t / 0.06, 0.0, 1.0)
mod = 0.65 + 0.35 * np.sin(2.0 * np.pi * 17.0 * t)
clack = np.sin(2.0 * np.pi * 970.0 * t) * np.exp(-np.maximum(t - 0.82, 0.0) * 24.0) * (t > 0.82) * 0.32
write_ogg("tripod_servo", motor * mod * 0.42 + clack)

# Metallic damage response: ringing alloy shell, never a fleshy or bone-like hit.
dur = 0.95
t = np.arange(int(SR * dur), dtype=np.float64) / SR
hit_env = np.exp(-t * 5.8)
hit = (np.sin(2.0 * np.pi * 235.0 * t + 0.4) * 0.5
       + np.sin(2.0 * np.pi * 512.0 * t) * 0.5
       + np.sin(2.0 * np.pi * 920.0 * t + 1.1) * 0.28
       + np.sin(2.0 * np.pi * 1480.0 * t + 0.7) * 0.12) * hit_env
hit += rng.normal(0.0, 1.0, len(t)) * np.exp(-t * 58.0) * 0.12
write_ogg("tripod_hit", hit)

# Shutdown: power rail falls in pitch and dissolves into a thin electrical resonance.
dur = 2.4
t = np.arange(int(SR * dur), dtype=np.float64) / SR
pitch = 104.0 - 56.0 * np.clip(t / 1.7, 0.0, 1.0)
phase = 2.0 * np.pi * np.cumsum(pitch) / SR
shutdown = (np.sin(phase) + 0.24 * np.sin(phase * 2.02) + 0.1 * np.sin(phase * 3.0)) * np.exp(-t * 1.5)
shutdown += 0.08 * np.sin(2.0 * np.pi * 1860.0 * t) * np.exp(-t * 5.0)
shutdown *= np.clip(t / 0.15, 0.0, 1.0)
write_ogg("tripod_shutdown", shutdown)
