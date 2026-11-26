# Projet DriveEasy — plateforme de location de véhicules

**Nom et prénom : Dhia Eddine Nebhen**

<div style="page-break-after: always;"></div>

## 1. Introduction et contexte

DriveEasy est un prototype de gestion du parc automobile, des clients et du cycle de location. L'objectif est de séparer ces responsabilités en services Spring Boot et de fournir une interface d'agence Angular. L'application couvre la consultation et la gestion des véhicules et clients, l'éligibilité, la réservation, le départ, le retour, l'annulation, la tarification, les pénalités de retard et quelques indicateurs.

Le stockage est volontairement limité à la mémoire vive conformément au cahier des charges. Les données d'exemple sont perdues au redémarrage; cette version n'est donc pas un système de production.

<div style="page-break-after: always;"></div>

## 2. Sommaire

1. Introduction et contexte  
2. Sommaire  
3. Analyse des besoins  
4. Architecture proposée  
5. Réalisation backend  
6. Réalisation frontend  
7. Scénarios de démonstration  
8. Bilan et perspectives  
9. Annexes

<div style="page-break-after: always;"></div>

## 3. Analyse des besoins

### Acteurs et cas d'utilisation

L'agent d'agence consulte la flotte, recherche un client, contrôle son éligibilité, crée une réservation, marque le départ et enregistre le retour. Le service de location coordonne les contrôles métier avec les services client et véhicule.

### Règles métier implémentées

- Immatriculation véhicule, CIN, e-mail et permis client sont uniques.
- Un client est éligible à partir de 21 ans avec permis non expiré.
- Une réservation exige un véhicule disponible et une période sans chevauchement avec une réservation active.
- Le tarif est le nombre de jours × tarif journalier, avec remise de 5 % pour FIDELE et 10 % pour VIP.
- Le retard est facturé à 1,5 fois le tarif journalier par jour.
- Le véhicule devient LOUE au départ puis DISPONIBLE au retour.
- Après 5 retours terminés, le client passe FIDELE; après 15, VIP.

## 4. Architecture proposée

```text
Navigateur Angular :4200
          │ /api/**
          ▼
API Gateway :8090 (8080 réservé par Oracle sur cette machine) ───── Eureka :8761
   ├── vehicule-service :8081
   ├── client-service :8082
   └── location-service :8083 ── appels REST client et véhicule

Config Server :8888 → configuration YAML de chaque service
Zipkin :9411 ← traces distribuées
```

Le frontend ne cible que l'API Gateway. Eureka fournit la découverte de services et Spring Cloud Gateway utilise des routes `lb://`. Le Config Server sert les YAML de configuration locaux (`native`) pour rendre le projet immédiatement démarrable sans dépôt Git externe. La configuration peut être déplacée vers un dépôt Git avant remise si l'enseignant l'exige.

| Composant | Port | Responsabilité |
|---|---:|---|
| Service Registry | 8761 | Annuaire Eureka |
| Config Server | 8888 | Configuration centralisée |
| API Gateway | 8090 | Entrée HTTP unique et CORS |
| vehicule-service | 8081 | Parc automobile |
| client-service | 8082 | Dossiers client et éligibilité |
| location-service | 8083 | Réservation et cycle de location |
| Angular | 4200 | Interface d'agence |
| Zipkin | 9411 | Traces distribuées en mémoire |

## 5. Réalisation backend

Le backend est un réacteur Maven Java 21 / Spring Boot 3.4 / Spring Cloud 2024.0, organisé en six modules. Les trois services métier exposent des API REST, Bean Validation et Actuator (`health`, `info`). Les données sont détenues dans des collections concurrentes en mémoire.

### API principale

| Service | Routes principales |
|---|---|
| Véhicules | GET/POST `/vehicules`, GET/PUT/DELETE `/vehicules/{id}`, GET `/vehicules/disponibles`, PATCH `/vehicules/{id}/statut` |
| Clients | GET/POST `/clients`, GET/PUT/DELETE `/clients/{id}`, GET `/clients/{id}/eligibilite`, PATCH `/clients/{id}/categorie` |
| Locations | GET/POST `/locations`, POST `/locations/simulation`, PATCH `/{id}/depart`, `/{id}/retour`, `/{id}/annulation`, GET `/locations/statistiques` |

Le service de location vérifie l'éligibilité et la disponibilité avant d'enregistrer la réservation. L'état n'est enregistré qu'après les lectures interservices nécessaires. Les erreurs fonctionnelles utilisent les statuts HTTP 400, 404 et 409 selon le cas. Pour une robustesse accrue, une stratégie de compensation distribuée avec persistance et reprise sur incident serait nécessaire.

### Observabilité

Zipkin est lancé par Docker Compose. L'échantillonnage de développement est configuré à 100 %. Après lancement, joindre une capture de l'interface Eureka avec toutes les instances visibles et une trace Zipkin d'une requête de location.

**Capture Eureka à ajouter :** `captures/eureka.png`  
**Capture Zipkin et analyse des durées à ajouter :** `captures/zipkin.png`

## 6. Réalisation frontend

L'application Angular utilise des composants standalone, le routeur et `HttpClient`. Les écrans présents sont le tableau de bord, le catalogue de véhicules, les clients et les locations. Des formulaires permettent l'ajout d'un véhicule et d'un client; un assistant de réservation vérifie l'éligibilité, simule le tarif puis crée la location. L'interface utilise des filtres, statuts visuels, indicateurs et actions de cycle de vie. Les appels sont adressés à `/api`, donc au proxy de développement Angular vers la gateway.

Les formulaires d'édition, la fiche détaillée et l'historique d'un client, la pagination serveur et l'impression du reçu restent à finaliser pour couvrir l'ensemble des écrans décrits dans la spécification.

**Captures des écrans à ajouter :** `captures/dashboard.png`, `vehicules.png`, `clients.png`, `locations.png`.

## 7. Scénarios de démonstration

1. Ouvrir Eureka et vérifier les services enregistrés.
2. Parcourir les véhicules via `GET http://localhost:8090/api/vehicules`.
3. Tester l'éligibilité d'un client via `GET /api/clients/1/eligibilite`.
4. Simuler une location via `POST /api/locations/simulation` avec `clientId`, `vehiculeId`, `dateDebut`, `dateFinPrevue`.
5. Créer, démarrer puis terminer la réservation en transmettant `kmRetour`.
6. Rechercher la trace correspondante dans Zipkin et commenter les temps observés.

## 8. Bilan et perspectives

Le prototype matérialise le découpage en services, la découverte, la configuration centralisée, le routage, les échanges REST et l'observabilité. Les principales limites viennent de l'absence de persistance, de sécurité et de reprise transactionnelle durable. Les suites recommandées sont les formulaires frontend complets, les tests automatisés, une base persistante si l'interdiction est levée, la sécurisation des API et la génération effective des captures pour le rapport final.

## 9. Annexes

- Dépôt backend : [ajouter URL GitHub]
- Dépôt frontend : [ajouter URL GitHub]
- Références : documentation officielle Spring Boot, Spring Cloud, Angular et OpenZipkin.
