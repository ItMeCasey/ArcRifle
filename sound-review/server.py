"""The Arc Rifle sound chooser: python sound-review/server.py, then open http://127.0.0.1:8804

Saving a choice converts that take to mono OGG in the mod's assets and points sounds.json at it.
"""
import http.server
import json
import subprocess
from pathlib import Path

HERE = Path(__file__).resolve().parent
ASSETS = HERE.parent / "common/src/main/resources/assets/arcrifle"
SOUNDS = {  # sound id: (label, take prefix, volume)
    "rifle_shot": ("Shot", "shot", 0.6),
    "chain_jump": ("Chain jump", "jump", 0.5),
    "rifle_empty": ("Empty", "empty", 0.6),
    "life_draw": ("Life Draw", "life", 0.7),
}
CHOICES = HERE / "choices.json"


def choices():
    return json.loads(CHOICES.read_text()) if CHOICES.exists() else {}


def choose(sound, take):
    label, prefix, volume = SOUNDS[sound]
    source = HERE / f"{take}.mp3"
    if take not in takes(prefix):
        raise ValueError(take)
    out = ASSETS / "sounds" / f"{sound}.ogg"
    out.parent.mkdir(exist_ok=True)
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", str(source), "-ac", "1", "-ar", "44100",
                    "-af", "silenceremove=start_periods=1:start_threshold=-45dB", "-c:a", "libvorbis", "-q:a", "4", str(out)], check=True)
    index = ASSETS / "sounds.json"
    data = json.loads(index.read_text())
    data[sound]["sounds"] = [{"name": f"arcrifle:{sound}", "volume": volume}]
    index.write_text(json.dumps(data, indent=2))
    CHOICES.write_text(json.dumps({**choices(), sound: take}, indent=2))


def takes(prefix):
    return sorted(p.stem for p in HERE.glob(f"{prefix}_*.mp3"))


class Handler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(HERE), **kwargs)

    def log_message(self, *args):
        pass

    def send(self, data):
        body = json.dumps(data).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def state(self):
        chosen = choices()
        return [{"id": k, "label": v[0], "takes": takes(v[1]), "chosen": chosen.get(k)} for k, v in SOUNDS.items()]

    def do_GET(self):
        if self.path == "/state":
            self.send(self.state())
        else:
            super().do_GET()

    def do_POST(self):
        if self.path != "/choose" or self.headers.get_content_type() != "application/json":
            return self.send_error(400)
        body = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        choose(body["sound"], body["take"])
        self.send(self.state())


http.server.ThreadingHTTPServer(("127.0.0.1", 8804), Handler).serve_forever()
