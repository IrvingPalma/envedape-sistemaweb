from fastapi import FastAPI, File, UploadFile
from pydantic import BaseModel
from fastapi.middleware.cors import CORSMiddleware
from typing import List, Union
import subprocess
import os
import shutil
import base64

app = FastAPI()
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Permitir todos los orígenes
    allow_credentials=True,
    allow_methods=["*"],  # Permitir todos los métodos
    allow_headers=["*"],  # Permitir todos los encabezados
)
class DetectionResult(BaseModel):
    species: str
    count: int
    result: bool = True
    image_content: Union[str, None] = None  # Base64 encoded image content

class NoDetectionResult(BaseModel):
    result: bool = False
@app.get("/")
def read_root():
    return {"message": "Hello from FastAPI"}

@app.get("/ping")
def ping():
    return {"message": "pong"}


@app.post("/detect/", response_model=List[Union[DetectionResult, NoDetectionResult]])
async def detect(file: UploadFile = File(...)) -> List[Union[DetectionResult, NoDetectionResult]]:
    # Imprimir el directorio de trabajo actual
    print("Current working directory:", os.getcwd())

    # Crear el directorio 'inference' si no existe
    os.makedirs("app/inference", exist_ok=True)

    # Guardar el archivo subido en la carpeta 'inference'
    file_path = f"app/inference/{file.filename}"
    print(f"Saving uploaded file to {file_path}")
    with open(file_path, "wb") as f:
        f.write(await file.read())

    # Verificar si el archivo fue guardado correctamente
    if not os.path.exists(file_path):
        print(f"Failed to save file to {file_path}")
        return [NoDetectionResult()]

    # Ejecutar YOLOv7 en el archivo guardado
    result = subprocess.run(
        [
            "python", "app/detect.py",
            "--weights", "app/runs/train/yolov7-fishes/weights/best.pt",
            "--source", file_path,
            "--no-trace"  # evita escribir 146 MB por foto
        ],
        capture_output=True,
        text=True
    )

    print("YOLOv7 output:", result.stdout)
    print("YOLOv7 error (if any):", result.stderr)

    # Leer y devolver los resultados de detección
    detection_results = parse_yolo_output(result.stdout)
    return detection_results

def parse_yolo_output(output: str) -> List[Union[DetectionResult, NoDetectionResult]]:
    results = []
    image_result_path = None
    lines = output.split('\n')
    for line in lines:
        if 'Done.' in line:
            if any(sp in line for sp in ['Chita', 'Chitas', 'Perico', 'Pericos']):
                parts = line.split(',')
                for part in parts:
                    if ' ' in part:
                        items = part.strip().split(' ')
                        if len(items) >= 2 and items[0].isdigit():
                            count = int(items[0])
                            species = items[1]
                            results.append(DetectionResult(species=species, count=count))
            else:
                if not results:
                    results.append(NoDetectionResult())

        if "The image with the result is saved in:" in line:
            relative_image_path = line.split("The image with the result is saved in: ")[1].strip()
            image_result_path = os.path.abspath(relative_image_path)


    # Añadir contenido de la imagen al último resultado verdadero si la ruta está disponible
    if image_result_path and results:
        with open(image_result_path, "rb") as img_file:
            image_content = base64.b64encode(img_file.read()).decode('utf-8')
            for result in results:
                if isinstance(result, DetectionResult) and result.result:
                    result.image_content = image_content
                    break

    if not results:
        results.append(NoDetectionResult())
    return results