# Contrat d'API — HanoutManager

URL de base : `http://<serveur>:8081/` — Corps des requêtes et réponses en **JSON UTF-8**.

## Format de réponse (toujours le même)

Le code HTTP est **toujours 200**. Le résultat réel est dans `status` :

```json
{ "status": 200, "message": "Succès", "data": { ... } }
{ "status": 400, "message": "Stock insuffisant pour ..." }
```

| status | Signification |
|---|---|
| 200 | Succès |
| 201 | Création réussie |
| 400 | Donnée invalide / règle métier non respectée |
| 404 | Ressource ou route introuvable |
| 500 | Erreur serveur ou base de données |

## Valeurs d'enum (texte exact)

| Champ | Valeurs |
|---|---|
| `typePaiement` | `ESPECE`, `PARCARTE`, `CREDIT` |
| `statut` (vente) | `CONFIRME`, `ANNULE` |
| `fonction` (utilisateur) | `VENDEUR_PRINCIPAL`, `AIDE_VENDEUR` |

## Authentification

| Méthode | URL | Corps | data |
|---|---|---|---|
| POST | `/api/auth/login` | `{"login":"admin","motDePasse":"..."}` | Utilisateur |

Pas de token : l'application garde l'utilisateur renvoyé.

## Tableau de bord

| Méthode | URL | data |
|---|---|---|
| GET | `/api/dashboard` | `{"caJour":0.0,"nbVentesJour":0,"nbProduitsEnAlerte":0,"totalDettesClients":0.0,"topProduits":[Produit...]}` |
| GET | `/api/dashboard/mois?mois=11&annee=2026` | `{"mois":11,"annee":2026,"caMois":0.0}` |
| GET | `/api/dashboard/graphique` | `{"2026-11-09":0.0, ..., "2026-11-15":120.5}` (7 derniers jours) |

## Catégories

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/categories` | — |
| GET | `/api/categories/{id}` | — |
| POST | `/api/categories` | `{"libelle":"Boissons"}` |
| PUT | `/api/categories/{id}` | `{"libelle":"Boissons"}` |
| DELETE | `/api/categories/{id}` | — |

Catégorie : `{"id":1,"libelle":"Boissons"}`

## Produits

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/produits` | — |
| GET | `/api/produits/alertes` | — (stock ≤ seuil) |
| GET | `/api/produits/categorie/{id}` | — |
| GET | `/api/produits/{id}` | — |
| POST | `/api/produits` | Produit (sans id) |
| PUT | `/api/produits/{id}` | Produit |
| DELETE | `/api/produits/{id}` | — |

Produit :
```json
{"id":1,"nom":"Huile d'olive 1L","codeBarre":"P001","prixAchat":45.0,"prixVente":89.99,
 "stockActuel":50,"seuilAlerte":10,"enAlerte":false,"categorieId":1}
```

## Clients

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/clients` | — |
| GET | `/api/clients/search?nom=Fatima` | — |
| GET | `/api/clients/{id}` | — |
| GET | `/api/clients/{id}/reglements` | — |
| POST | `/api/clients` | Client |
| PUT | `/api/clients/{id}` | Client |
| DELETE | `/api/clients/{id}` | — |
| POST | `/api/clients/{id}/regler-dette` | `{"montant":100.0}` |

Client :
```json
{"id":1,"nomComplet":"Fatima Bennani","telephone":"0612345678","email":"","adresse":"Casablanca",
 "detteTotale":120.0,"limiteCredit":500.0,"creditDisponible":380.0,"nombreTransactions":4}
```
Règlement : `{"id":1,"clientId":1,"montantVerse":50.0,"dateReglement":"...","reste":70.0}`

## Ventes

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/ventes` | — |
| GET | `/api/ventes/jour?date=2026-11-15` | — |
| GET | `/api/ventes/client/{id}` | — |
| GET | `/api/ventes/{id}` | — |
| POST | `/api/ventes` | voir ci-dessous |
| PUT | `/api/ventes/{id}/annuler` | — (remet le stock, corrige la dette) |

Création :
```json
{"clientId":1,"utilisateurId":1,"montantPayeCash":50.0,"typePaiement":"CREDIT",
 "lignes":[{"produitId":1,"quantite":2,"remise":0.0}]}
```
- `clientId` absent = vente sans client (interdit pour `CREDIT`).
- Le prix unitaire est toujours pris en base (jamais envoyé par le client).
- `CREDIT` : `montantPayeCash` = acompte ; le reste est ajouté à la dette si le crédit disponible suffit.

Vente renvoyée :
```json
{"id":12,"clientId":1,"utilisateurId":1,"montantTotal":179.98,"montantPayeCash":50.0,
 "resteACredit":129.98,"typePaiement":"CREDIT","statut":"CONFIRME","dateVente":"2026-11-15"}
```

## Utilisateurs

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/users` | — |
| POST | `/api/users` | `{"nom":"","prenom":"","login":"","motDePasse":"","fonction":"AIDE_VENDEUR"}` |
| PUT | `/api/users/{id}` | idem (`motDePasse` vide = inchangé) |
| DELETE | `/api/users/{id}` | — |

Utilisateur : `{"id":1,"nom":"Alami","prenom":"Ahmed","login":"admin","fonction":"VENDEUR_PRINCIPAL"}`

## Fournisseurs

| Méthode | URL | Corps |
|---|---|---|
| GET | `/api/fournisseurs` | — |
| GET | `/api/fournisseurs/{id}` | — |
| POST | `/api/fournisseurs` | Fournisseur |
| PUT | `/api/fournisseurs/{id}` | Fournisseur |
| DELETE | `/api/fournisseurs/{id}` | — |

Fournisseur : `{"id":1,"nom":"","contact":"","telephone":"","email":"","adresse":"","createdAt":"..."}`
