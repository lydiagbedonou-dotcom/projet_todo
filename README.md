# Todo App (Android / Kotlin / XML Views)

Petite application Android de gestion de tâches (Todo), réalisée avec **Kotlin** et des **layouts XML** (système Views, pas Jetpack Compose).

## Fonctionnalités

- **Liste des tâches** : affichage des tâches dans une `RecyclerView`.
- **Ajout rapide** : saisie d'un titre + bouton **Add** sur l'écran principal.
- **Ajout complet** : bouton `+` (flottant) pour ouvrir le formulaire complet.
- **Détail d'une tâche** : clic sur une tâche pour voir titre, statut, date, description.
- **Modification** : depuis l'écran détail, bouton **Modifier** ouvre le formulaire pré-rempli.
- **Suppression** : icône poubelle dans la liste et dans l'écran détail.
- **Statut** : `todo`, `in progress`, `done`.
  - cocher la case dans la liste => la tâche passe en `done` (titre barré) ;
  - décocher => la tâche repasse en `todo` ;
  - le statut peut aussi être choisi dans le formulaire (Spinner).
- **Persistance locale** : les tâches sont sauvegardées dans une base **Room** (SQLite).

## Structure du projet

```
app/src/main/java/com/example/todo/
  MainActivity.kt                 # Écran liste (affichage, ajout rapide, suppression, changement de statut)
  TaskDetailActivity.kt           # Écran détail d'une tâche
  TaskFormActivity.kt             # Écran formulaire (création / édition)
  model/
    Task.kt                       # Modèle de données + constantes de statut
  data/
    TaskDao.kt                    # Requêtes SQL (Room DAO)
    AppDatabase.kt                # Base de données Room (singleton)
  adapter/
    TaskAdapter.kt                # Adaptateur RecyclerView (affichage des lignes)

app/src/main/res/layout/
  activity_main.xml               # Layout écran liste
  item_task.xml                   # Layout d'une ligne de tâche dans la liste
  activity_task_detail.xml        # Layout écran détail
  activity_task_form.xml          # Layout écran formulaire
```

## Modèle de données (`Task`)

| Champ | Type | Rôle |
|---|---|---|
| `id` | `Long` | Identifiant unique (auto-généré par Room) |
| `title` | `String` | Titre de la tâche |
| `description` | `String` | Description |
| `endDateMillis` | `Long` | Date de fin (millisecondes) |
| `status` | `String` | `todo`, `in_progress` ou `done` |

## Lancer le projet

1. Ouvrir le dossier `C:\src\Todo` dans **Android Studio**.
2. Laisser Gradle synchroniser le projet (Sync).
3. Choisir un émulateur (AVD) ou un téléphone branché.
4. Cliquer sur **Run** (▶).

En ligne de commande (depuis le dossier du projet) :

```powershell
.\gradlew.bat :app:assembleDebug
```

L'APK généré se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

## Flux de mise à jour du statut (résumé)

Le statut peut changer à deux endroits :

1. **Case à cocher (liste)** : `TaskAdapter` détecte le clic -> `MainActivity.onTaskChecked()` -> `MainActivity.updateTaskStatus()` -> `TaskDao.updateStatus()` (base) -> `MainActivity.loadTasks()` (UI).
2. **Spinner (formulaire)** : l'utilisateur choisit un statut puis appuie sur **Enregistrer** -> `TaskFormActivity.saveTask()` -> `TaskDao.update()` / `insert()` (base) -> `finish()` -> retour sur l'écran précédent -> `onResume()` recharge la liste depuis la base.

Le détail complet (fichier + fonction + ordre) est dans `NOTES_VIDEO.md`.
