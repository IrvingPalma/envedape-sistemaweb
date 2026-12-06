import base64
import os
import threading
from collections import Counter
from pathlib import Path
from typing import List, Union

import cv2
import numpy as np
from fastapi import FastAPI, File, UploadFile
from pydantic import BaseModel
from ultralytics import YOLO

CONFIANZA = float(os.getenv("CONFIANZA", "0.25"))
# El backend compara con estos nombres, siempre en plural
PLURAL = {"Chita": "Chitas", "Perico": "Pericos"}

# El modelo se carga una sola vez. Usa GPU si la hay; si no, CPU.
modelo = YOLO(str(Path(__file__).parent / "weights" / "best.pt"))
candado = threading.Lock()
app = FastAPI()


class DetectionResult(BaseModel):
    species: str
    count: int
    result: bool = True
    image_content: Union[str, None] = None  # imagen marcada, en base64


class NoDetectionResult(BaseModel):
    result: bool = False


def analizar(contenido: bytes):
    """Devuelve (resultados, confianza de cada pez)."""
    imagen = cv2.imdecode(np.frombuffer(contenido, np.uint8), cv2.IMREAD_COLOR) if contenido else None
    if imagen is None:
        return [NoDetectionResult()], []
    with candado:
        r = modelo.predict(imagen, imgsz=640, conf=CONFIANZA, verbose=False)[0]
    confianzas = [round(float(c), 2) for c in r.boxes.conf]
    nombres = [PLURAL.get(r.names[int(c)], r.names[int(c)]) for c in r.boxes.cls]
    if not nombres:
        return [NoDetectionResult()], confianzas
    resultados = [DetectionResult(species=e, count=n) for e, n in Counter(nombres).most_common()]
    ok, jpg = cv2.imencode(".jpg", r.plot())
    if ok:
        resultados[0].image_content = base64.b64encode(jpg.tobytes()).decode()
    return resultados, confianzas


@app.get("/ping")
def ping():
    return {"message": "pong", "device": str(modelo.device), "classes": modelo.names}


@app.post("/detect/", response_model=List[Union[DetectionResult, NoDetectionResult]])
def detect(file: UploadFile = File(...)):
    return analizar(file.file.read())[0]
