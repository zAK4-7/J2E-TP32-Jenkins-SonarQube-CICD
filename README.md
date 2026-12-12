# TP32 — CI/CD microservices : Jenkins + GitHub + SonarQube + Docker Compose + ngrok

Pipeline Jenkins pour 4 microservices Spring Cloud : clone GitHub → build + analyse SonarQube **en parallèle** → déploiement Docker Compose.

## Architecture

```
gateway (8888) ──┬──> car (8082)
                 └──> client (8083)
        eureka-server (8761)  ← enregistrement
```

## Pipeline

![Stage View](docs/04-jenkins-stage-view.png)

Stages : `Build Car Service` / `SonarQube Analysis Car Service` ‖ `Build Client Service` / `SonarQube Analysis Client Service` ‖ `Gateway Service` ‖ `Eureka Server` → `Docker Compose`.

## SonarQube

![SonarQube car](docs/05-sonarqube-car.png)

| Projet | LOC | Bugs | Vulnérabilités | Code smells | Quality Gate |
|---|---|---|---|---|---|
| `car` | 82 | 0 | 0 | 0 | **Passed** |
| `client` | 81 | 0 | 0 | 0 | **Passed** |

![SonarQube client](docs/06-sonarqube-client.png)

## Déploiement vérifié

![Eureka](docs/01-eureka-dashboard.png)

`GATEWAY`, `CAR`, `CLIENT` enregistrés `UP` dans Eureka.

![Routage gateway](docs/02-gateway-cars.png)

```
GET http://localhost:8888/api/cars     → [{"id":1,"brand":"Dacia","model":"Logan","year":2024}, ...]
GET http://localhost:8888/api/clients  → [{"id":1,"firstName":"Oussama",...}, ...]
GET http://localhost:8761/actuator/health → {"status":"UP"}
```

## Contenu

| Chemin | Rôle |
|---|---|
| `server_eureka/` | Eureka Server (8761) |
| `gateway/` | Spring Cloud Gateway (8888), routes `/api/cars/**` et `/api/clients/**` |
| `car/`, `client/` | microservices REST |
| `deploy/docker-compose.yml` | stack microservices |
| `deploy/sonarqube-compose.yml` | SonarQube (9999) + PostgreSQL |
| `deploy/Jenkinsfile` | pipeline |

## Mise en place

```bash
docker compose -f deploy/sonarqube-compose.yml up -d   # SonarQube sur 9999
# Jenkins + Maven 'maven' + JDK 17 + Docker CLI + socket monté
```

1. SonarQube → créer les projets `car` et `client`, générer un token pour chacun.
2. Jenkins → *Manage Jenkins → System* : serveurs SonarQube `SonarQube-Car` / `SonarQube-Client`.
3. Jenkins → credentials `sonar-car-token` / `sonar-client-token` (Secret text).
4. Job Pipeline `microservices-ci-cd` + `github/Jenkinsfile`.
5. Webhook GitHub `http://<ngrok>/github-webhook/`, event push.

## Points durs rencontrés

- **Tomcat 10 refuse les `_` dans un nom d'hôte** : `http://server_eureka:8761` provoque `IllegalArgumentException: The character [_] is never valid in a domain name` puis `Connection refused`. Service renommé `eureka-server`.
- **`docker: not found` / `docker compose` absent** de l'image Jenkins → CLI Docker statique + plugin compose v2.29.7, socket `/var/run/docker.sock` monté et utilisateur `jenkins` ajouté au groupe du socket.
- **Port 8761 déjà alloué** après renommage du service : les anciens conteneurs restaient orphelins → `docker compose down --remove-orphans` avant `up`.
- **`bat` inutilisable** (contrôleur Linux) → `sh`.
- **SonarScanner** : installé en CLI (`/opt/sonar-scanner`) car l'intégration outil Jenkins demande une configuration lourde ; tokens passés via `withCredentials` plutôt qu'en clair dans le script.
- **SonarQube 10.6 impose de changer le mot de passe `admin`** à la première connexion.
- **ngrok v3 exige un authtoken** pour ouvrir un tunnel public (compte gratuit).

## Tests

10 tests JUnit publiés par le stage principal : `CarControllerTest` (3), `ClientControllerTest` (3), `GatewayRouteTest` (1), + exécution Maven des 4 modules.
