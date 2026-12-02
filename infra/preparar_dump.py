"""Une los .sql de Dump/ en infra/import.sql, listo para Azure.

Cambia las URL de S3 por las de Azure y quita las líneas que exigen
permisos de superusuario (Azure no los da).

Uso: python infra/preparar_dump.py https://CUENTA.blob.core.windows.net/imagenes
"""
import re
import sys
from pathlib import Path

S3 = b"https://sistemawebvedas.s3.us-east-2.amazonaws.com"
root = Path(__file__).resolve().parent.parent

if len(sys.argv) != 2:
    sys.exit(__doc__)

files = sorted((root / "Dump").glob("sistemagestion_*.sql"))
# Se trabaja en bytes: las columnas bit guardan bytes que no son texto
data = b"\n".join(f.read_bytes() for f in files)
urls = data.count(S3)
data = data.replace(S3, sys.argv[1].rstrip("/").encode())
data, quitadas = re.subn(
    rb"(?m)^SET (?:@MYSQLDUMP_TEMP_LOG_BIN|@@SESSION\.SQL_LOG_BIN|@@GLOBAL\.GTID_PURGED).*\r?\n",
    b"", data)
# En el dump de embarcacion, el CREATE TABLE no sigue el orden de los datos:
# el cuarto valor es el id (coincide con inspector_embarcacion: 17, 18, 33, 34, 35)
viejo = b"INSERT INTO `embarcacion` VALUES"
assert data.count(viejo) == 1
data = data.replace(viejo, b"INSERT INTO `embarcacion` (activo, tripulacion, carga, id_embarcacion, "
                    b"representante_id, celular, matricula, nombres, url) VALUES")
(root / "infra" / "import.sql").write_bytes(data)
print(f"{len(files)} tablas, {urls} URL cambiadas, {quitadas} líneas de superusuario quitadas")
