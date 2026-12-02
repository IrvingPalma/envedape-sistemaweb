FROM python:3.10-slim
WORKDIR /srv
RUN apt-get update && apt-get install -y --no-install-recommends libglib2.0-0 && rm -rf /var/lib/apt/lists/*
COPY requirements-docker.txt .
RUN pip install --no-cache-dir -r requirements-docker.txt
COPY app app
# Si el modelo no carga, la imagen no se crea
RUN cd app && python -c "from models.experimental import attempt_load; print(attempt_load('runs/train/yolov7-fishes/weights/best.pt', map_location='cpu').names)"
EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
