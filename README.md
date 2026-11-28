# HanoutManager Mobile

Application Android (Java) de gestion d'épicerie, connectée au backend Java pur **HanoutManager**.
Tout le projet est réuni dans un seul dossier : le **backend** et le **frontend Android**.

```
HanoutManagerMobile/
├── app/                  ← Application Android (frontend)
│   └── src/main/java/com/example/hanoutmanager_mobile/
│       ├── LoginActivity.java      Écran de connexion (+ adresse du serveur)
│       ├── MainActivity.java       Navigation du bas (5 onglets) + menu ⋮
│       ├── api/                    Retrofit : HanoutApi (endpoints), ApiClient, ApiCallback, ApiResponse
│       ├── model/                  Objets Java = JSON du backend (Product, Customer, Sale...)
│       │   └── request/            Corps des requêtes POST/PUT (LoginRequest, SaleRequest...)
│       ├── ui/                     Écrans (fragments + activités) et RowAdapter générique
│       │   └── forms/              Formulaires (boîtes de dialogue) produit, client, fournisseur, utilisateur
│       └── util/                   SessionManager, Format, UiUtils
├── backend/              ← Serveur Java HanoutManager (copie autonome)
│   ├── config/database.properties
│   ├── lib/mssql-jdbc-13.4.0.jre11.jar
│   ├── src/              (controller, service, dao, entity, server, util...)
│   └── build.gradle.kts  (module Gradle "backend")
└── docs/API.md           ← Contrat d'API (endpoints, JSON, codes)
```

## Fonctionnalités de l'application

| Écran | Ce qu'on peut faire |
|---|---|
| **Connexion** | Saisir l'adresse du serveur, tester la connexion, se connecter |
| **Accueil** | CA du jour, ventes du jour, produits en alerte, dettes clients, CA du mois, graphique 7 jours, top 5 produits |
| **Produits** | Recherche, filtre par catégorie, filtre « stock bas », ajout / modification / suppression |
| **Caisse** | Choisir les produits, quantités et remises, encaisser en espèces, carte ou crédit (avec client) |
| **Ventes** | Historique (toutes ou du jour), détails, annulation d'une vente |
| **Clients** | Liste + dettes, fiche client (règlements, achats), régler une dette, modifier, supprimer |
| **Menu ⋮** | Catégories, Fournisseurs, Utilisateurs (vendeur principal uniquement), Déconnexion |

## Lancer le projet

### 1. Démarrer SQL Server
L'instance `YAHYA\SQLEXPRESS` doit tourner avec la base `HanoutManager`
(identifiants dans `backend/config/database.properties`).

### 2. Démarrer le backend (depuis Android Studio)
- Panneau **Gradle** (à droite) → `HanoutManager-Mobile` → `backend` → `Tasks` → `application` → **run**
- ou dans le terminal d'Android Studio : `.\gradlew :backend:run`

La console affiche les adresses utiles :
```
✓ HanoutManager démarré sur le port 8081
  → Depuis ce PC          : http://localhost:8081/
  → Émulateur Android     : http://10.0.2.2:8081/
  → Téléphone (même Wi-Fi) : http://192.168.x.x:8081/
```
Tu peux aussi l'ouvrir dans IntelliJ IDEA (dossier `backend/`) et lancer `HanoutManagerApp`.

### 3. Lancer l'application Android
- Choisir l'émulateur (ou ton téléphone) puis cliquer sur ▶ **Run 'app'**.
- Sur l'écran de connexion, vérifier l'adresse du serveur :
  - **Émulateur** : `http://10.0.2.2:8081/` (valeur par défaut)
  - **Téléphone réel** : `http://IP-DU-PC:8081/` (même Wi-Fi, et port 8081 autorisé dans le pare-feu Windows)
- Bouton **« Tester la connexion au serveur »** pour vérifier avant de se connecter.

### Pare-feu Windows (téléphone réel uniquement)
Dans un terminal **administrateur** :
```
netsh advfirewall firewall add rule name="HanoutManager 8081" dir=in action=allow protocol=TCP localport=8081
```

## Ce qui a changé dans la copie du backend

Le dossier d'origine `IdeaProjects\HanoutManager\Backend` **n'a pas été modifié**.
La copie dans `backend/` contient ces ajustements, nécessaires pour le mobile :

| Fichier | Changement | Pourquoi |
|---|---|---|
| `config/AppConfig.java` | Chemin **relatif** `config/database.properties` | La copie est autonome et ne dépend plus du dossier d'origine |
| `server/HTTPServer.java` | Lecture du corps en **octets UTF-8** | Avant, un texte avec accents (é, ç...) envoyé par le mobile pouvait bloquer la lecture |
| `server/HTTPServer.java` | Réponse en UTF-8 + `Content-Length` exact + `Connection: close` | Réponse propre pour OkHttp (Android) |
| `server/HTTPServer.java` | Décodage des paramètres d'URL (`%20` → espace) | Recherche de client par nom avec espaces |
| `server/HTTPServer.java` | Erreur inattendue → réponse JSON 500 | Le mobile reçoit toujours une réponse |
| `util/JsonSerializer.java` | Échappement des retours à la ligne | JSON toujours valide |
| `build.gradle.kts` | Nouveau module Gradle `backend` | Lancement depuis Android Studio |

## Points techniques à connaître

- **Le backend répond toujours en HTTP 200.** Le vrai résultat est dans le champ `status` du JSON
  (`{"status":400,"message":"..."}`). C'est `ApiCallback` qui fait la vérification.
- **Pas de token** : le login renvoie l'utilisateur, l'appli le garde dans `SessionManager` (SharedPreferences).
- **HTTP non chiffré** autorisé par `res/xml/network_security_config.xml` (développement uniquement).
- Les noms des champs Java des classes `model/` doivent être **identiques** aux clés JSON du backend.
- `backend/config/database.properties` contient le mot de passe de la base : ne pas publier le dépôt en public.
