"""Verifica permisos y aislamiento sobre la base temporal cargada con datos-demo.sql."""
from datetime import datetime
import base64
import json
from pathlib import Path
import sys
from time import perf_counter
from urllib.error import HTTPError
from urllib.parse import urlencode, urlparse
from urllib.request import Request, urlopen

BASE = sys.argv[1].rstrip("/")
assert urlparse(BASE).hostname in ("localhost", "127.0.0.1"), "Usar la instancia desechable en loopback"
OUTPUT = Path(sys.argv[2])
ROLES = ("ADMIN", "SUPERVISOR", "TESTER", "CLIENTE")
PASSWORD = "EcoPestDemo2026!"
checks = []
matrix = []

def call(method, path, token=None, body=None, params=None, origin=None):
    if params:
        path += "?" + urlencode(params)
    headers = {"Content-Type": "application/json"}
    if origin:
        headers["Origin"] = origin
    if token:
        headers["Authorization"] = "Bearer " + token
    data = body if isinstance(body, bytes) else json.dumps(body).encode() if body is not None else None
    try:
        response = urlopen(Request(BASE + path, data, headers, method=method), timeout=25)
    except HTTPError as error:
        response = error
    with response:
        content = response.read()
        if origin:
            return response.code, response.headers.get("Access-Control-Allow-Origin")
        return response.code, json.loads(content) if content else None

def check(label, expected, actual):
    checks.append((label, expected, actual))

def login(account):
    status, result = call("POST", "/login", body={"username": f"{account}@ecopest.example", "password": PASSWORD})
    assert status == 200, f"Login demo de {account}: HTTP {status}"
    return result["token"]

tokens = {role: login(role.lower()) for role in ROLES}
admin = tokens["ADMIN"]
client_a = tokens["CLIENTE"]
client_b = login("cliente-sur")
no_company = login("cliente-sin-empresa")
_, spec = call("GET", "/v3/api-docs")
api = "/api"
companies = api + "/business-entities"
incidents = api + "/incidents"
inspections = api + "/inspections"
pests = api + "/pest-types"
weather = api + "/weather-data"
evidence = api + "/evidence"
recommendations = api + "/recommendations"

def get(path, token=admin, params=None):
    status, data = call("GET", path, token, params=params)
    assert status == 200, f"{path}: HTTP {status}"
    return data

if "--reportes-vacios" in sys.argv[3:]:
    # Usar solo un PostgreSQL de prueba con cuentas demo y sin entidades ni incidentes.
    for hu, path in (("HU48", companies), ("HU50", evidence), ("HU51", recommendations)):
        status, rows = call("GET", path + "/counts", admin)
        check(f"{hu} CA05: sin registros padre", (200, []), (status, rows))
    with OUTPUT.open("a", encoding="utf-8") as output:
        output.write("\n## Reportes en PostgreSQL temporal sin entidades ni incidentes\n\n")
        for label, expected, actual in checks:
            output.write(f"- {label}. Esperado `{expected}`, obtenido `{actual}`.\n")
    print(f"{sum(expected == actual for _, expected, actual in checks)}/{len(checks)} reportes vacios")
    sys.exit(any(expected != actual for _, expected, actual in checks))

sites = {item["companyName"]: item for item in get(companies)}
a = sites["Alimentos Demo Lima"]["idBusinessEntity"]
b = sites["Distribución Demo Sur"]["idBusinessEntity"]
company_data = {}
resources = {
    companies: "idBusinessEntity", inspections: "idInspection", incidents: "idIncident",
    pests: "idPestType", weather: "idWeatherData", evidence: "idEvidence",
    recommendations: "idRecommendation"
}
for company in (a, b):
    company_inspections = [item for item in get(inspections) if item["businessEntityId"] == company]
    company_incidents = get(incidents + "/by-business-entity", params={"businessEntityId": company})
    company_data[company] = {
        companies: [item for item in sites.values() if item["idBusinessEntity"] == company],
        inspections: company_inspections, incidents: company_incidents,
        pests: [get(f"{pests}/{item['pestTypeId']}") for item in company_incidents],
        weather: get(weather + "/by-business-entity", params={"businessEntityId": company}),
        evidence: [], recommendations: []
    }
    for path in (evidence, recommendations):
        for incident in company_incidents:
            company_data[company][path].extend(get(path + "/by-incident", params={"incidentId": incident["idIncident"]}))

for own, other, token in ((a, b, client_a), (b, a, client_b)):
    for path, id_field in resources.items():
        own_ids = sorted({item[id_field] for item in company_data[own][path]})
        check(f"CLIENTE empresa {own} GET {path}, IDs", own_ids, sorted(item[id_field] for item in get(path, token)))
        own_id = own_ids[0]
        foreign_id = company_data[other][path][0][id_field]
        check(f"CLIENTE empresa {own} GET {path}/{own_id}", 200, call("GET", f"{path}/{own_id}", token)[0])
        check(f"CLIENTE empresa {own} GET {path}/{foreign_id} ajeno", 404, call("GET", f"{path}/{foreign_id}", token)[0])
        check(f"CLIENTE empresa {own} DELETE {path}/{foreign_id} ajeno", 403, call("DELETE", f"{path}/{foreign_id}", token)[0])
        update = company_data[other][path][0]
        check(f"CLIENTE empresa {own} PUT {path} con ID ajeno {foreign_id}", 403, call("PUT", path, token, update)[0])
    name = company_data[other][companies][0]["companyName"]
    foreign_incident = company_data[other][incidents][0]
    filters = {
        incidents + "/by-business-entity": {"businessEntityId": other},
        weather + "/by-business-entity": {"businessEntityId": other},
        evidence + "/by-incident": {"incidentId": foreign_incident["idIncident"]},
        recommendations + "/by-incident": {"incidentId": foreign_incident["idIncident"]},
        inspections + "/pending-by-company": {"companyName": name, "incidentStatus": "PENDIENTE"},
        incidents + "/by-pest-and-company": {"companyName": name, "pestName": company_data[other][pests][0]["name"]}
    }
    for path, params in filters.items():
        check(f"CLIENTE empresa {own} GET {path}, filtro ajeno", [], get(path, token, params))

def totals(token, expected, label):
    reports = [(inspections, "/counts"), (incidents, "/counts"), (incidents, "/counts-by-risk-level"),
               (evidence, "/counts"), (recommendations, "/counts"), (companies, "/counts")]
    for (path, suffix), count in zip(reports, expected):
        body = get(path + suffix, token)
        check(f"{label} {path}{suffix}, total", count, sum(item["quantity"] for item in body))

for role in ROLES[:3]:
    token = tokens[role]
    for path, id_field in resources.items():
        ids = sorted({item[id_field] for site in company_data.values() for item in site[path]})
        check(f"{role} GET {path}, IDs de ambas empresas", ids, sorted(item[id_field] for item in get(path, token)))
    totals(token, (2, 3, 3, 3, 3, 5), role)
    check(f"{role} clima, ambas empresas", sorted(sites), sorted(row["name"] for row in get(weather + "/averages", token)))
totals(client_a, (1, 2, 2, 2, 2, 4), "CLIENTE Lima")
totals(client_b, (1, 1, 1, 1, 1, 1), "CLIENTE Sur")
for company, token in ((a, client_a), (b, client_b)):
    site_name = company_data[company][companies][0]["companyName"]
    check(f"CLIENTE empresa {company}, promedio de clima",
          {site_name: [22.0, 72.33]}, {row["name"]: [row["avgTemperature"], row["avgHumidity"]]
                                      for row in get(weather + "/averages", token)})
for path in (*resources, companies + "/counts", inspections + "/counts", incidents + "/counts",
             incidents + "/counts-by-risk-level", evidence + "/counts", recommendations + "/counts",
             weather + "/averages", weather + "/forecast"):
    check(f"CLIENTE sin empresa GET {path}", [], get(path, no_company))
check("Sin sesión GET incidentes", 401, call("GET", incidents)[0])

for role in ROLES[:3]:
    token = tokens[role]
    body = {"name": f"Ensayo {role}", "companyName": f"Ensayo {role}", "type": "EMPRESA", "active": True}
    status, record = call("POST", companies, token, body)
    check(f"{role} crea una empresa temporal", 201, status)
    if status != 201:
        continue
    record["active"] = False
    status, _ = call("PUT", companies, token, record)
    check(f"{role} actualiza una empresa temporal", 200, status)
    status, _ = call("DELETE", f"{companies}/{record['idBusinessEntity']}", token)
    check(f"{role} elimina una empresa temporal", 204, status)

# HU03: detalle, contrato de respuesta, error y autenticacion.
role_path = api + "/roles/1"
role = get(role_path)
check("HU03 CA01: ID solicitado", 1, role.get("idRole"))
check("HU03 CA04/CA05: campos exactos del rol", ["active", "description", "idRole", "name"], sorted(role))
status, error = call("GET", api + "/roles/999999", admin)
check("HU03 CA02: rol inexistente", 404, status)
check("HU03 CA02: cuerpo de error descriptivo", True, bool(error and error.get("message")))
check("HU03 CA03: detalle de rol sin JWT", 401, call("GET", role_path)[0])

# Detalles con ID valido, ID inexistente, JWT y latencia local.
for hu, path, id_field, fields in (
    ("HU08", pests, "idPestType", {"name", "riskLevel", "description"}),
    ("HU18", api + "/users", "idUser", {"name", "email", "roleId", "businessEntityId"}),
    ("HU23", inspections, "idInspection", {"inspectionDate", "status", "observations", "businessEntityId", "userId"}),
    ("HU28", incidents, "idIncident", {"incidentDate", "description", "status", "inspectionId", "pestTypeId"}),
    ("HU33", evidence, "idEvidence", {"fileUrl", "fileType", "uploadDate", "incidentId"}),
    ("HU38", recommendations, "idRecommendation", {"description", "status", "generationDate", "incidentId", "responsibleUserId"}),
    ("HU43", weather, "idWeatherData", {"date", "temperature", "humidity", "source", "businessEntityId"}),
):
    item = get(path)[0]
    item_path = f"{path}/{item[id_field]}"
    start = perf_counter()
    detail = get(item_path)
    elapsed = (perf_counter() - start) * 1000
    check(f"{hu} CA01: ID y campos del registro", True,
          detail[id_field] == item[id_field] and fields.issubset(detail))
    check(f"{hu} CA02: ID inexistente", 404, call("GET", f"{path}/999999", admin)[0])
    check(f"{hu} CA03: sin JWT", 401, call("GET", item_path)[0])
    check(f"{hu} CA05: latencia local ({elapsed:.1f} ms) menor que 500 ms", True, elapsed < 500)
    if hu == "HU08":
        check("HU08 CA04: contrato del detalle de plaga", sorted(fields | {id_field}), sorted(detail))
    if hu == "HU18":
        check("HU18 CA04: respuesta pública del usuario sin campo password", False, "password" in detail)

for account in ("admin", "usuario-ausente-10c"):
    check(f"HU56 CA05: credenciales rechazadas ({account})", 401,
          call("POST", "/login", body={"username": f"{account}@ecopest.example",
                                       "password": "clave demo incorrecta"})[0])

# HU80: autenticacion y alcance de la politica vigente en 10A.
for role_name, token in tokens.items():
    payload = token.split(".")[1]
    claims = json.loads(base64.urlsafe_b64decode(payload + "=" * (-len(payload) % 4)))
    check(f"HU80 CA02: JWT para {role_name}", True, role_name in json.dumps(claims))
status, allowed_origin = call("GET", incidents, admin, origin="http://localhost:4200")
check("HU80 CA04: peticion desde Angular local", (200, "http://localhost:4200"), (status, allowed_origin))

# HU48, HU50 y HU51: los agregados conservan filas con cero.
company_name = "Ensayo de conteo sin usuarios"
status, company = call("POST", companies, admin, {"name": company_name, "companyName": company_name,
                                                 "type": "EMPRESA", "active": True})
assert status == 201, f"Preparacion de HU48: HTTP {status}"
incident_name = "Ensayo de conteo sin registros asociados"
sample = company_data[a][incidents][0]
body = {k: sample[k] for k in ("incidentDate", "status", "inspectionId", "pestTypeId")}
body["description"] = incident_name
status, incident = call("POST", incidents, admin, body)
assert status == 201, f"Preparacion de HU50 y HU51: HTTP {status}"
for hu, path, name in (("HU48", companies, company_name), ("HU50", evidence, incident_name),
                       ("HU51", recommendations, incident_name)):
    report = path + "/counts"
    check(f"{hu} CA02: informe sin JWT", 401, call("GET", report)[0])
    rows = get(report)
    check(f"{hu} CA03/CA04: fila con cero y campos exactos", [{"name": name, "quantity": 0}],
          [row for row in rows if row["name"] == name])
    check(f"{hu} CA01: conteo positivo en datos demo", True, any(row["quantity"] > 0 for row in rows))
    check(f"{hu} CA05: sin filas visibles para CLIENTE sin empresa", [], get(report, no_company))
for path, item_id in ((incidents, incident["idIncident"]), (companies, company["idBusinessEntity"])):
    check(f"Limpieza de los datos de conteo: {path}", 204, call("DELETE", f"{path}/{item_id}", admin)[0])

for path, operations in spec["paths"].items():
    for verb, operation in operations.items():
        if verb not in ("get", "post", "put", "delete"):
            continue
        cells = []
        internal = path.startswith(("/api/users", "/api/roles"))
        actual_path = path.replace("{id}", "1" if verb == "get" else "999999")
        params = {}
        for param in operation.get("parameters", []):
            if param["in"] == "query" and "example" in param:
                params[param["name"]] = param["example"]
        for role in ROLES:
            token = tokens[role]
            body = None
            if path == "/login":
                expected = 200
                body = {"username": f"{role.lower()}@ecopest.example", "password": PASSWORD}
            elif verb == "get":
                expected = 403 if internal and role == "CLIENTE" else 200
                if path.endswith("/species"):
                    params["q"] = "a"
                    expected = 400
                if path.endswith("/forecast"):
                    params["days"] = 0
                    expected = 400
            else:
                allowed = role == "ADMIN" or (role in ROLES[:3] and not internal)
                expected = 400 if allowed else 403
                if verb == "delete":
                    if path.endswith("/by-status"):
                        params["status"] = "TMP_10A_INEXISTENTE"
                        expected = 204 if allowed else 403
                    elif path == incidents + "/by-business-entity/{id}":
                        expected = 204 if allowed else 403
                    else:
                        expected = 404 if allowed else 403
                elif "requestBody" in operation:
                    body = b"{"
                else:
                    params = {}  # Omite el parámetro obligatorio y evita llamadas externas.
            actual, _ = call(verb.upper(), actual_path, token, body, params)
            cells.append(f"{expected}/{actual}")
            check(f"{role} {verb.upper()} {path}", expected, actual)
        matrix.append((verb.upper(), path, *cells))

missing_docs = sum(not (spec["paths"][path][verb.lower()].get("summary") and
                        spec["paths"][path][verb.lower()].get("description")) for verb, path, *_ in matrix)
check("Operaciones OpenAPI sin resumen o descripción", 0, missing_docs)
lines = [
    "# Evidencia de pruebas de API", "",
    f"Raspberry, aplicación y PostgreSQL 17 temporales, datos demo. Fecha {datetime.now().astimezone().isoformat(timespec='seconds')}.", "",
    "ADMIN, SUPERVISOR y TESTER gestionan datos de todas las empresas. La gestión de cuentas y roles es de ADMIN. "
    "CLIENTE solo lee datos de la entidad asignada por ID, con 404 para recursos ajenos y listas vacías sin empresa. "
    "El pronóstico usa la ubicación de la empresa y la búsqueda de especies consulta un catálogo público.", "",
    "Cada celda de la matriz muestra HTTP esperado/obtenido. Para las escrituras de la matriz se usan cuerpos "
    "malformados, parámetros ausentes o IDs inexistentes. Los casos adicionales comprueban operaciones CRUD válidas "
    "y el contenido de lecturas y reportes. Las llamadas externas se excluyen mediante entradas inválidas.", "",
    "| Verbo | Endpoint | ADMIN | SUPERVISOR | TESTER | CLIENTE |",
    "|---|---|---|---|---|---|",
]
lines += ["| " + " | ".join(row) + " |" for row in matrix]
matrix_pass = sum(cell.split("/")[0] == cell.split("/")[1] for row in matrix for cell in row[2:])
additional_checks = checks[:len(checks) - 4 * len(matrix) - 1] + checks[-1:]
failures = [item for item in checks if item[1] != item[2]]
lines += ["", f"**Matriz** {matrix_pass}/{4 * len(matrix)}. **Total** {len(checks) - len(failures)}/{len(checks)}.", "",
          "## Aislamiento, contenido de reportes y escrituras válidas", "",
          "| Caso | Esperado | Obtenido |", "|---|---|---|"]
lines += [f"| {label} | `{expected}` | `{actual}` |" for label, expected, actual in additional_checks]
OUTPUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
for item in failures:
    print(item)
print(f"{len(checks) - len(failures)}/{len(checks)} verificaciones")
sys.exit(bool(failures))
