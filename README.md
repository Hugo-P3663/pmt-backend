# Project Management Tool - Backend

Ce dépôt contient le backend de l'application **Project Management Tool** (PMT), développé avec **Spring Boot** et **dockerisé** pour faciliter le déploiement.

## Lancer l'application en local

### Cloner le dépôt

```bash
git clone https://github.com/Hugo-P3663/pmt-backend.git
cd pmt-backend
```

### Lancer l'ensemble (PostgreSQL + Backend)

Lancer Docker sur votre machine, puis exécuter :

```bash
docker-compose up --build
```

**Résultat :**

- Base PostgreSQL : `http://localhost:5432` pour tester : `docker exec -it pmt-db pg_isready -U pmt`
- API Backend : `curl http://localhost:8081/api/utilisateurs`
- Documentation Swagger : `http://localhost:8081/swagger-ui.html`

## Déploiement avec CI/CD

La pipeline **GitHub Actions** s'exécute automatiquement sur :

- `push` et `pull_request` sur `main`
- Manuellement via `workflow_dispatch`

**Étapes automatisées :**

- Tests unitaires + couverture ≥ 60% (JaCoCo)
- Build de l'image Docker
- Push sur Docker Hub : `hugop63/pmt-backend:latest`

**Fichier de configuration :** [`.github/workflows/ci-cd-backend.yml`](.github/workflows/ci-cd-backend.yml)

**Image Docker Hub :** [![Docker Pulls](https://img.shields.io/docker/pulls/hugop63/pmt-backend)](https://hub.docker.com/r/hugop63/pmt-backend)

## Tests et Couverture de Code

**Couverture minimale : 60% instructions et branches** (exigence respectée)

**Rapport JaCoCo généré :**

Pour le générer localement, exécuter :

```bash
./mvnw clean verify
```

[Voir le rapport → `target/site/jacoco/index.html`](target/site/jacoco/index.html)

### Configuration

| Variable                | Valeur par défaut                      | Description         |
| ----------------------- | -------------------------------------- | ------------------- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/pmt` | URL base PostgreSQL |
| `SERVER_PORT`           | `8081`                                 | Port API            |
| `APP_FRONT_BASE_URL`    | `http://localhost:4200`                | URL frontend        |

Pour information l'envoi d'email ne fonctionnera pas si la configuration SMTP n'est pas définie de mon côté j'utilisais mon adresse Gmail et l'envoi d'email fonctionnait parfaitement.

**Scripts base de données :**

```
resources/db/schema.sql     # Structure
resources/db/data.sql       # Données de test
```

Le schéma de la base de données est accessible via `schema/Pmt-Schema-Bd.png`.
