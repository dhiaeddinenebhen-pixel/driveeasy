# DriveEasy

Prototype de gestion de locations de véhicules, conforme au cahier des charges fourni.

## Architecture

`service-registry` (8761) → `config-server` (8888) → services métier (8081–8083) → `api-gateway` (8090, Oracle utilisant déjà 8080 sur cette machine). Le frontend Angular (4200) appelle uniquement la gateway. Zipkin écoute sur 9411. Les données sont conservées en mémoire et réinitialisées au redémarrage.

## Prérequis

JDK 21, Maven 3.9+, Node.js compatible Angular 22, npm et Docker Compose.

## Lancement

1. Démarrer Zipkin : `docker compose up -d zipkin`.
2. Depuis `backend`, compiler : `mvn clean package`.
3. Dans des terminaux distincts, depuis `backend`, démarrer dans l’ordre :
   `mvn -pl service-registry spring-boot:run`
   `mvn -pl config-server spring-boot:run`
   `mvn -pl vehicule-service spring-boot:run`
   `mvn -pl client-service spring-boot:run`
   `mvn -pl location-service spring-boot:run`
   `mvn -pl api-gateway spring-boot:run`
4. Depuis `frontend`, `npm install` puis `npm start`.
5. Ouvrir `http://localhost:4200`, Eureka `http://localhost:8761`, Zipkin `http://localhost:9411`.

Les configurations centralisées sont dans `backend/config-server/src/main/resources/config/`. Les exemples initiaux sont ajoutés en mémoire au démarrage de chaque service.

## Routes principales

La gateway expose `/api/vehicules/**`, `/api/clients/**` et `/api/locations/**`. Les services métier exposent aussi Actuator `health` et `info`.

## Dépôt et rapport

Le dossier contient le backend, le frontend bonus, `docker-compose.yml`, et `rapport/rapport.md` comme base de rapport. Compléter l’identité, ajouter des captures prises sur une instance en marche (Eureka, UI, Zipkin) et exporter le rapport en PDF avant remise. Le cahier exige deux dépôts GitHub distincts; ce livrable local regroupe les deux parties pour faciliter la revue.

## Données

Jeux de démonstration intégrés en mémoire. Aucun compte ni secret n’est nécessaire. Les données sont synthétiques.

Catalogue de démonstration : 20 voitures, réparties sur 10 modèles avec fiches détaillées.
