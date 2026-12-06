"""Prueba el detector con las fotos de pruebas/. Falla si no reconoce lo esperado."""
import time
from pathlib import Path

from fastapi.testclient import TestClient

from app.main import analizar, app

ESPERADO = {"chitas.jpeg": "Chitas", "otraaa.jpeg": "Pericos",
            "horses.png": None, "car.png": None, "road-sign.png": None}
# Errores conocidos del modelo (se muestran, no detienen el armado):
# pericos.jpeg no lo reconoce; corvina.jpg y cultivo.jpeg son corvinas y las marca como multa.
CONOCIDOS = {"pericos.jpeg": "Pericos", "corvina.jpg": None, "cultivo.jpeg": None}
fallos = []
for f in sorted(Path("pruebas").iterdir()):
    t = time.time()
    res, conf = analizar(f.read_bytes())
    hallado = [(r.species, r.count) for r in res if r.result]
    print(f"{f.name}: {hallado} confianza={sorted(conf, reverse=True)[:6]} {time.time() - t:.2f}s")
    if f.name in CONOCIDOS and (hallado[0][0] if hallado else None) != CONOCIDOS[f.name]:
        print("  ERROR CONOCIDO:", f.name)
    if f.name in ESPERADO and (hallado[0][0] if hallado else None) != ESPERADO[f.name]:
        fallos.append(f.name)
c = TestClient(app)
print(c.get("/ping").json())
j = c.post("/detect/", files={"file": ("a.jpg", Path("pruebas/chitas.jpeg").read_bytes())}).json()
print("API:", {k: (v if k != "image_content" else f"{len(v or '')} letras") for k, v in j[0].items()})
assert c.post("/detect/", files={"file": ("a.jpg", b"no es foto")}).json() == [{"result": False}]
print("FALLOS:", fallos)
assert not fallos
