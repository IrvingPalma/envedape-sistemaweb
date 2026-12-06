FROM python:3.11-slim AS base
WORKDIR /srv
ENV YOLO_CONFIG_DIR=/tmp YOLO_AUTOINSTALL=false
RUN apt-get update && apt-get install -y --no-install-recommends libgl1 libglib2.0-0 libxcb1 && rm -rf /var/lib/apt/lists/*
# cpu o una variante con GPU, por ejemplo cu126
ARG TORCH=cpu
RUN pip install --no-cache-dir torch torchvision --index-url https://download.pytorch.org/whl/$TORCH
COPY requirements-docker.txt .
RUN pip install --no-cache-dir -r requirements-docker.txt
COPY app/main.py app/main.py
COPY app/weights app/weights

FROM base AS prueba
COPY probar.py .
COPY pruebas pruebas
# Si el modelo no reconoce las fotos de prueba, la imagen no se crea
RUN python probar.py && touch /ok

FROM base
COPY --from=prueba /ok /ok
EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
