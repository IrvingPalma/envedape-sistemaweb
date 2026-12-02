"""Carga infra/import.sql en MySQL y cuenta las filas de cada tabla.

Uso: python infra/cargar_datos.py SERVIDOR   (requiere: pip install pymysql cryptography)
"""
import json
import ssl
import sys
from pathlib import Path

import pymysql
from pymysql.constants import CLIENT

root = Path(__file__).resolve().parent
password = json.loads((root / "secretos.json").read_text())["mysqlPassword"]
con = pymysql.connect(
    host=sys.argv[1], user="envedaadmin", password=password, database="sistemagestion",
    charset="utf8mb4", client_flag=CLIENT.MULTI_STATEMENTS, autocommit=True,
    ssl=ssl.create_default_context())
cur = con.cursor()
cur.execute((root / "import.sql").read_text(encoding="utf8"))
while cur.nextset():
    pass
cur.execute("SHOW TABLES")
for (table,) in cur.fetchall():
    cur.execute(f"SELECT COUNT(*) FROM `{table}`")
    print(table, cur.fetchone()[0])
cur.execute("SELECT nombre_comun FROM especie ORDER BY id")
print([r[0] for r in cur.fetchall()])
cur.execute("SELECT resultado + 0 FROM inspeccion ORDER BY id_inspeccion")
print("resultado:", [r[0] for r in cur.fetchall()])
cur.execute("SELECT @@version, @@time_zone")
print(cur.fetchone())
for t, c, r, k in [("inspector_embarcacion", "id_embarcacion", "embarcacion", "id_embarcacion"),
                   ("inspector_embarcacion", "id_inspector", "inspector", "id_inspector"),
                   ("inspeccion", "embarcacion_id", "embarcacion", "id_embarcacion"),
                   ("inspeccion", "inspector_id", "inspector", "id_inspector"),
                   ("embarcacion", "representante_id", "representante_entidad_publica", "id_representante"),
                   ("pesca", "inspeccion_id", "inspeccion", "id_inspeccion"),
                   ("multa", "pesca_id", "pesca", "id_pesca"),
                   ("pesca_fotos", "pesca_id", "pesca", "id_pesca")]:
    cur.execute(f"SELECT COUNT(*) FROM {t} a LEFT JOIN {r} b ON a.{c}=b.{k} WHERE a.{c} IS NOT NULL AND b.{k} IS NULL")
    print("sin pareja", t, c, cur.fetchone()[0])
cur.execute("SELECT id_embarcacion, nombres, tripulacion, carga, representante_id FROM embarcacion")
print(cur.fetchall())
