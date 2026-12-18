# Atelier 7 – Application Android Gestion Étudiants

## C'est quoi cette application ?

Une application Android qui affiche, ajoute, modifie et supprime des étudiants.
Elle communique avec un serveur (API) pour récupérer et enregistrer les données.

---

## Comment ça marche ?

```
Ton téléphone/émulateur  ←→  Spring Boot (serveur sur ton PC)  ←→  MySQL (base de données)
```

- **Android** : l'application que tu lances sur l'émulateur
- **Spring Boot** : le serveur qui tourne sur ton PC (le "backend")
- **MySQL** : la base de données qui stocke les étudiants

---

## Avant de lancer l'application

### Étape 1 — Lance MySQL
Ouvre MySQL Workbench et vérifie que MySQL tourne.
Si la base de données `springetudiant` n'existe pas encore, exécute :
```sql
CREATE DATABASE springetudiant;
```

### Étape 2 — Lance le serveur Spring Boot
1. Ouvre le projet Spring Boot dans IntelliJ
2. Clique sur le bouton vert **Run**
3. Attends que tu voies dans la console :
   ```
   Started GestionEtudiantSpringApplication
   ```
4. Vérifie que ça marche en ouvrant ton navigateur sur :
   ```
   http://localhost:8082/api/etudiants
   ```
   Tu dois voir `[]` ou une liste d'étudiants en JSON.

### Étape 3 — Lance l'application Android
1. Ouvre ce projet dans Android Studio
2. Lance l'émulateur
3. Clique sur **Run**
4. L'application se connecte automatiquement au serveur sur `http://10.0.2.2:8082/`

> ⚠️ `10.0.2.2` est l'adresse spéciale que l'émulateur utilise pour accéder à ton PC.
> C'est l'équivalent de `localhost` mais pour l'émulateur.

---

## Les écrans de l'application

### 🏠 Home
Écran d'accueil. Pas de fonctionnalité particulière.

### 📋 Liste des étudiants
- Affiche tous les étudiants récupérés depuis le serveur
- Clique sur un étudiant pour voir ses détails
- Si le serveur ne répond pas, un message d'erreur s'affiche

### ➕ Ajout d'un étudiant
- Remplis les champs : CIN, Nom, Prénom, Email, Classe
- Clique sur **Enregistrer**
- Si l'ajout réussit, tu es redirigé automatiquement vers la liste

### 📝 Détails d'un étudiant
- Affiche les informations de l'étudiant sélectionné
- Tu peux modifier les champs et cliquer **Update** pour sauvegarder
- Tu peux cliquer **Delete** pour supprimer l'étudiant
- Après Update ou Delete, tu reviens automatiquement à la liste

---

## Structure du projet Android

```
app/src/main/java/com/isetr/tp5app/
│
├── Model/
│   ├── Etudiant.kt          → La classe étudiant (cin, nom, prénom, email, classe)
│   ├── EtudiantApi.kt       → Les 5 appels API (GET, POST, PUT, DELETE)
│   └── RetrofitInstance.kt  → La connexion au serveur (URL de base)
│
├── repository/
│   └── EtudiantRepository.kt → Intermédiaire entre ViewModel et API
│
├── viewModel/
│   ├── EtudiantViewModel.kt        → Toute la logique (appels API, gestion des erreurs)
│   └── EtudiantViewModelFactory.kt → Crée le ViewModel avec le Repository
│
├── ui/
│   ├── home/HomeFragment.kt         → Écran d'accueil
│   ├── liste/ListeFragment.kt       → Liste des étudiants
│   ├── liste/EtudAdapter.kt         → Affichage de chaque étudiant dans la liste
│   ├── ajout/AjoutFragment.kt       → Formulaire d'ajout
│   └── detail/DetailFragment.kt     → Détails + modifier + supprimer
│
└── EtudiantApplication.kt  → Point de départ de l'application
```

---

## Les appels API

| Action | Méthode | Endpoint |
|---|---|---|
| Voir tous les étudiants | GET | `api/etudiants` |
| Voir un étudiant par CIN | GET | `api/etudiant/{cin}` |
| Ajouter un étudiant | POST | `api/addEtudiant` |
| Modifier un étudiant | PUT | `api/update` |
| Supprimer un étudiant | DELETE | `api/delete/{cin}` |

---

## Problèmes fréquents

| Erreur | Cause | Solution |
|---|---|---|
| "Erreur de connexion" | Le serveur Spring Boot n'est pas lancé | Lance Spring Boot dans IntelliJ |
| "Erreur de serveur 404" | Le serveur tourne mais sur un autre port | Vérifie le port dans `application.properties` et mets-le dans `RetrofitInstance.kt` |
| La liste est vide | La base de données est vide | Ajoute un étudiant depuis l'écran Ajout |
| L'app ne se lance pas | Problème de build Android | File → Sync Project with Gradle Files |

---

## Changer l'URL du serveur

Le fichier à modifier est :
```
app/src/main/java/com/isetr/tp5app/Model/RetrofitInstance.kt
```

```kotlin
// Émulateur Android → ton PC
private const val BASE_URL = "http://10.0.2.2:8082/"

// Téléphone physique → remplace par l'IP de ton PC (ipconfig sous Windows)
// private const val BASE_URL = "http://192.168.1.X:8082/"

// Serveur distant (si disponible)
// private const val BASE_URL = "https://gestionetudiantsnew-prod.up.railway.app/"
```
