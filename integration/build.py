"""Build the unsigned integrated APK from the supplied TikTok You APK and a built P-EGE release."""
import argparse
import pathlib
import re
import shutil
import subprocess
import tempfile
import zipfile

parser = argparse.ArgumentParser()
for name in ("client", "module", "editor", "output"):
    parser.add_argument(name, type=pathlib.Path)
args = parser.parse_args()
root = pathlib.Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory() as work, zipfile.ZipFile(args.client) as client, zipfile.ZipFile(args.module) as module:
    temp = pathlib.Path(work)
    manifest = temp / "manifest.bin"
    manifest.write_bytes(client.read("AndroidManifest.xml"))
    modified = temp / "modified.bin"
    subprocess.run(["java", "-cp", str(args.editor), str(root / "integration/Manifest.java"), str(manifest), str(modified)], check=True)
    dex = [int(m[1] or 1) for n in client.namelist() if (m := re.fullmatch(r"classes(\d*)\.dex", n))]
    with zipfile.ZipFile(args.output, "w") as out:
        for entry in client.infolist():
            if entry.filename == "AndroidManifest.xml" or re.fullmatch(r"META-INF/(MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC))", entry.filename, re.I):
                continue
            with client.open(entry) as src, out.open(entry,"w") as dest:
                shutil.copyfileobj(src,dest)
        out.write(modified,"AndroidManifest.xml")
        out.writestr(f"classes{max(dex)+1}.dex",module.read("classes.dex"))
        out.writestr("assets/bank.json",module.read("assets/bank.json"))
        out.write(root/"app/src/main/res/drawable-nodpi/sheep.png","assets/pege-sheep.png")
