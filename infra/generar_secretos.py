"""Crea infra/secretos.json una sola vez y los archivos de parametros. Git los ignora."""
import base64, json, secrets
from pathlib import Path

root = Path(__file__).resolve().parent
f = root / "secretos.json"
if not f.exists():
    f.write_text(json.dumps({
        "mysqlPassword": "Ev1-" + secrets.token_hex(16),
        "jwtSecret": base64.b64encode(secrets.token_bytes(48)).decode(),
    }))
s = json.loads(f.read_text())
env = {}
for line in (root.parent / "Back" / ".env").read_text(encoding="utf8").splitlines():
    if "=" in line and not line.lstrip().startswith("#"):
        k, v = line.split("=", 1)
        env[k.strip()] = v.strip().strip("\"'")


def write(name, values):
    (root / name).write_text(json.dumps({
        "$schema": "https://schema.management.azure.com/schemas/2019-04-01/deploymentParameters.json#",
        "contentVersion": "1.0.0.0",
        "parameters": {k: {"value": v} for k, v in values.items()},
    }))


write("base.params.json", {"mysqlPassword": s["mysqlPassword"]})
write("apps.params.json", {**s, "mailUsername": env["MAIL_USERNAME"], "mailPassword": env["MAIL_PASSWORD"]})
print("ok")
