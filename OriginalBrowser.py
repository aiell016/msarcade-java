"""Local-only launcher for unmodified Microsoft Arcade binaries. Python 3 + Node.js."""
from pathlib import Path
import hashlib, subprocess, os, sys, tempfile, zipfile, webbrowser, time, urllib.request, json, shutil
root = Path(__file__).resolve().parent
revision = "97c6294d84f7008fe8f96ab2ee686d7eab25b923"
url = "https://codeload.github.com/bassdrum4/windowsappplayer/zip/" + revision
runtime = root / "original-player"
if not shutil.which("node"):
    sys.exit("Install Node.js LTS and rerun this launcher.")
if not runtime.exists():
    print("Download pinned WindowsAppPlayer with Boxedwine and Wine from", url)
    if input("Download and verify? [y/N] ").strip().lower() != "y": sys.exit()
    with tempfile.TemporaryDirectory(dir=root) as temp:
        archive = Path(temp)/"player.zip"
        urllib.request.urlretrieve(url,archive)
        files = json.loads((root/"runtime-hashes.json").read_text())
        with zipfile.ZipFile(archive) as z:
            for name, digest in files.items():
                data=z.read("windowsappplayer-"+revision+"/"+name)
                if hashlib.sha256(data).hexdigest()!=digest:sys.exit("Runtime digest mismatch: "+name)
                target=Path(temp)/"player"/name
                target.parent.mkdir(parents=True,exist_ok=True)
                target.write_bytes(data)
        player=Path(temp)/"player"
        server=player/"server.mjs"
        server.write_text(server.read_text(encoding="utf8").replace("server.listen(PORT,","server.listen(PORT, '127.0.0.1',"),encoding="utf8")
        page=player/"index.html"
        page.write_text(page.read_text(encoding="utf8").replace("</head>",'<script src="runtime/jszip.min.js"></script></head>'),encoding="utf8")
        (player).rename(runtime)
# Do not place game files in the server root. The user picks a local zip.
with zipfile.ZipFile(root/"Originals.zip","w",zipfile.ZIP_DEFLATED) as z:
    for f in (root/"original").iterdir():z.write(f,f.name)
print("Choose ZIP, open Originals.zip, choose the EXE and press Run. Reload to switch games.")
print("Use F2 for a new game. In Tempest use F9 to turn on Display Hyperspace Starfield.")
proc=subprocess.Popen(["node","server.mjs"],cwd=runtime,env={**os.environ,"PORT":"8097"})
try:
    time.sleep(1)
    if proc.poll() is None:
        webbrowser.open("http://127.0.0.1:8097")
        input("Press Enter here to stop the local player.")
finally:
    if proc.poll() is None:proc.terminate()
