import os
import zlib
import struct
import wave
import math
import json

MODID = "multiverse_tva"
BASE_DIR = f"src/main/resources/assets/{MODID}"

# Палитра УВИ (R, G, B, A)
PALETTE = {
    '.': (0, 0, 0, 0),
    'B': (43, 27, 18, 255),
    'M': (89, 58, 38, 255),
    'G': (218, 165, 32, 255),
    'O': (255, 106, 0, 255),
    'Y': (255, 195, 77, 255),
    'P': (168, 50, 255, 255),
    'S': (110, 118, 125, 255),
    'R': (255, 42, 42, 255),
}

TEXTURES_16 = {
    "item/agent_tempad": [
        "................", "..BBBBBBBBBBBB..", ".BMMMMMMMMMMMMB.", ".BMOOOOOOOOOOMB.",
        ".BMOYYYYOOOOOMB.", ".BMOOOOOOOOOOMB.", ".BMOORROOOOOOMB.", ".BMMMMMMMMMMMMB.",
        ".BMBBMBBMBBMBMB.", ".BMBBMBBMBBMBMB.", ".BMMMMMMMMMMMMB.", "..BBBBBBBBBBBB..",
        "................", "................", "................", "................",
    ],
    "item/he_who_remains_tempad": [
        "................", "..GGGGGGGGGGGG..", ".GBBBBBBBBBBBBG.", ".GBOOOOOOOOOOBG.",
        ".GBOYYYYYYYYOBG.", ".GBOOOOOOOOOOBG.", ".GBBBBBBBBBBBBG.", ".GBGGGBGGGBGGBG.",
        ".GBGGGBGGGBGGBG.", ".GBOOOOOOOOOOBG.", ".GBBBBBBBBBBBBG.", "..GGGGGGGGGGGG..",
        "................", "................", "................", "................",
    ],
    "item/variant_tracker": [
        ".....BBBBBB.....", "....BSSSSSSB....", "...BSOOOOOOSB...", "...BSOYYYYOSB...",
        "...BSOYRRYOSB...", "...BSOYYYYOSB...", "...BSOOOOOOSB...", "....BSSSSSSB....",
        ".....BSMMSB.....", ".....BSMMSB.....", ".....BSMMSB.....", "......BBBB......",
        "................", "................", "................", "................",
    ],
    "item/time_stick": [
        ".............OO.", "............OYO.", "...........OYO..", "..........OSO...",
        ".........BSB....", "........BSB.....", ".......BSB......", "......BSB.......",
        ".....BMB........", "....BMB.........", "...BMB..........", "..BMB...........",
        ".BB.............", "................", "................", "................",
    ],
    "block/reset_charge": [
        "....SSSSSSSS....", "...SMMMMMMMMS...", "...SMPPPPPPMs...", "...SMPPPPPPMs...",
        "...SMPOOOOPMs...", "...SMPPPPPPMs...", "...SMPPPPPPMs...", "...SMMMMMMMMS...",
        "....SSSSSSSS....", "....SBBBBBBs....", "....SBBBBBBs....", "....SSSSSSSS....",
        "................", "................", "................", "................",
    ],
    "block/timeline_projector": [
        "BBBBBBBBBBBBBBBB", "BMMMMMMMMMMMMMMB", "BMOOOOOOOOOOOOMB", "BMOYYYYYYYYYYOMB",
        "BMOOOOOOOOOOOOMB", "BMMMMMMMMMMMMMMB", "BBSSSSSSSSSSSSBB", "BSMMMMMMMMMMMMSB",
        "BSMRROOYYOORRMsB", "BSMMMMMMMMMMMMSB", "BSMBBBBBBBBBBMSB", "BSMBBBBBBBBBBMSB",
        "BSMMMMMMMMMMMMSB", "BBSSSSSSSSSSSSBB", "BBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBB",
    ],
    "block/tva_admin_console": [
        "BBBBBBBBBBBBBBBB", "BMMMMMMMMMMMMMMB", "BMOOOOOOOOOOOOMB", "BMOYYYYOOOOOOMMB",
        "BMOOOOOOOOOOOOMB", "BMMMMMMMMMMMMMMB", "BMBBMBBMBBMBBMMB", "BMRRMRRMOOMOOMMB",
        "BMMMMMMMMMMMMMMB", "BBBBBBBBBBBBBBBB", "BSSSSSSSSSSSSSSB", "BSMMMMMMMMMMMMSB",
        "BSMMMMMMMMMMMMSB", "BSSSSSSSSSSSSSSB", "BBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBB",
    ],
}


def write_png(filepath, grid):
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    raw = bytearray()
    for row in grid:
        raw.append(0)
        for char in row:
            raw.extend(PALETTE.get(char, (0, 0, 0, 0)))

    def chunk(tag, data):
        return struct.pack("!I", len(data)) + tag + data + struct.pack("!I", zlib.crc32(tag + data) & 0xffffffff)

    png = bytearray(b"\x89PNG\r\n\x1a\n")
    png.extend(chunk(b"IHDR", struct.pack("!IIBBBBB", 16, 16, 8, 6, 0, 0, 0)))
    png.extend(chunk(b"IDAT", zlib.compress(bytes(raw))))
    png.extend(chunk(b"IEND", b""))
    with open(filepath, "wb") as f:
        f.write(png)


def write_wav(filepath, duration, freq_start, freq_end, wave_type="sine", volume=0.4):
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    sample_rate = 22050  # вдвое меньше -> вдвое компактнее, для ретро-звука достаточно
    n = int(sample_rate * duration)
    with wave.open(filepath, "w") as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(sample_rate)
        frames = bytearray()
        for i in range(n):
            t = i / sample_rate
            p = i / n
            freq = freq_start + (freq_end - freq_start) * p
            env = math.sin(math.pi * p)
            if wave_type == "sine":
                val = math.sin(2 * math.pi * freq * t)
            elif wave_type == "square":
                val = 1.0 if math.sin(2 * math.pi * freq * t) >= 0 else -1.0
            else:
                val = 2.0 * (t * freq - math.floor(0.5 + t * freq))
            s = int(val * env * volume * 32767)
            frames.extend(struct.pack("<h", max(-32768, min(32767, s))))
        wav.writeframes(bytes(frames))


def main():
    for name, grid in TEXTURES_16.items():
        write_png(f"{BASE_DIR}/textures/{name}.png", grid)

    sounds = {
        "time_door_open": (0.6, 180.0, 520.0, "sine"),
        "nexus_alarm": (1.0, 650.0, 880.0, "square"),
        "reset_charge_tick": (0.1, 900.0, 900.0, "sine"),
        "prune_zap": (0.4, 800.0, 110.0, "saw"),
    }
    sounds_json = {}
    for name, (dur, f1, f2, wtype) in sounds.items():
        write_wav(f"{BASE_DIR}/sounds/{name}.wav", dur, f1, f2, wtype)
        sounds_json[name] = {
            "subtitle": f"subtitles.{MODID}.{name}",
            "sounds": [f"{MODID}:{name}"],
        }
    with open(f"{BASE_DIR}/sounds.json", "w", encoding="utf-8") as f:
        json.dump(sounds_json, f, indent=2)

    # Конвертация WAV -> OGG/Vorbis (нужно для Minecraft).
    try:
        import soundfile as sf
        for wav_path in os.listdir(f"{BASE_DIR}/sounds"):
            if not wav_path.endswith(".wav"):
                continue
            full = f"{BASE_DIR}/sounds/{wav_path}"
            data, rate = sf.read(full)
            sf.write(full[:-4] + ".ogg", data, rate, format="OGG", subtype="VORBIS")
            os.remove(full)
    except ImportError:
        print("soundfile не установлен: WAV оставлены без конвертации")

    print("generated textures and sounds")


if __name__ == "__main__":
    main()
