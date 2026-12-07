# Notes vidéo — Todo App

Ce document sert de support pour expliquer le projet à l'oral / en vidéo.

## 1. Rôle de chaque fichier layout XML

Le découpage suit une règle simple : **un fichier XML par écran**, plus **un fichier pour une ligne de liste**.

| Fichier | Rôle | Pourquoi ce découpage |
|---|---|---|
| `res/layout/activity_main.xml` | Écran principal (liste). Contient l'en-tête "todo list", la zone de saisie rapide (`EditText` + bouton `Add`), la `RecyclerView` qui affiche les tâches, et un bouton flottant `+` pour créer une tâche complète. | C'est l'écran d'entrée : il rassemble la vue d'ensemble et l'action rapide. La liste est déléguée à la RecyclerView pour gérer efficacement beaucoup d'éléments. |
| `res/layout/item_task.xml` | Modèle d'**une seule ligne** de la liste. Contient la `CheckBox`, le titre, la date et l'icône poubelle. | La RecyclerView réutilise ce layout pour chaque tâche. Le séparer évite de dupliquer le XML et permet à `TaskAdapter` de "gonfler" une ligne proprement. |
| `res/layout/activity_task_detail.xml` | Écran détail d'une tâche. Affiche le titre, le badge de statut, la date, la description, la poubelle et un bouton "Modifier". | Le détail est un écran à part pour garder `activity_main.xml` lisible et pour avoir un espace dédié à la lecture complète de la tâche. |
| `res/layout/activity_task_form.xml` | Écran formulaire de création/modification. Contient les champs `Title`, `Description`, `End Date` (avec icône calendrier), le `Spinner` de statut et le bouton "Enregistrer". | Le formulaire est réutilisé pour 2 cas (création et édition). Le mettre dans son propre layout évite de surcharger l'écran détail et isole la saisie. |

**Pourquoi ce découpage est utile :**
- chaque écran a sa responsabilité (liste / détail / formulaire) ;
- `item_task.xml` est réutilisé par la liste (pas de duplication) ;
- les noms correspondent aux activités (`activity_*.xml`) et au composant liste (`item_*.xml`), ce qui rend le projet facile à lire.

## 2. Flux complet de mise à jour du statut d'une tâche

Le statut d'une tâche peut changer par **deux entrées utilisateur** :
- la **case à cocher** dans la liste (écran principal) ;
- le **Spinner** dans le formulaire (écran création/édition).

Dans les deux cas, la règle est la même :
**action utilisateur -> mise à jour en base -> rafraîchissement de l'UI**.

### A. Cas 1 — Cocher / décocher la case dans la liste

Ordre d'exécution :

1. **`res/layout/item_task.xml`** — `CheckBox` (`@+id/taskCheckbox`)
   - L'utilisateur coche ou décoche la case.

2. **`adapter/TaskAdapter.kt`** — `TaskViewHolder.bind(task)`
   - Lors de l'affichage de la ligne, l'adapter branche le listener :
     `binding.taskCheckbox.setOnCheckedChangeListener { _, isChecked -> onStatusChanged(task, isChecked) }`
   - Il appelle le callback `onStatusChanged` fourni par l'activité (l'adapter ne modifie pas la base lui-même).

3. **`MainActivity.kt`** — `onTaskChecked(task, isChecked)`
   - Reçoit l'événement de l'adapter.
   - Traduit la case cochée en statut métier :
     - cochée => `Task.STATUS_DONE` (`"done"`)
     - décochée => `Task.STATUS_TODO` (`"todo"`)
   - Appelle `updateTaskStatus(task.id, newStatus)`.

4. **`MainActivity.kt`** — `updateTaskStatus(taskId, newStatus)`  *(fonction centrale du flux)*
   - **Étape 1 (base)** : `taskDao.updateStatus(taskId, newStatus)`
   - **Étape 2 (UI)** : `loadTasks()`

5. **`data/TaskDao.kt`** — `updateStatus(taskId, newStatus)`
   - Exécute la requête SQL :
     `UPDATE tasks SET status = :newStatus WHERE id = :taskId`
   - Seul le statut est modifié en base.

6. **`MainActivity.kt`** — `loadTasks()`
   - Relit les tâches depuis la base : `taskDao.getAll()`
   - Envoie la liste à l'adapter : `adapter.submitList(tasks)`

7. **`adapter/TaskAdapter.kt`** — `submitList(newTasks)` puis `bind(task)`
   - `submitList` remplace la liste et appelle `notifyDataSetChanged()`.
   - `bind` réaffiche chaque ligne :
     - `taskCheckbox.isChecked = task.isDone()` (case cohérente avec la base)
     - `updateTitleStrike(task.isDone())` (titre barré si `done`, normal sinon)

**Résultat visible :** la case est cochée, le titre est barré, et le statut est bien sauvegardé en base.

### B. Cas 2 — Changer le statut dans le formulaire (Spinner)

Ordre d'exécution :

1. **`res/layout/activity_task_form.xml`** — `Spinner` (`@+id/spinnerStatus`) + bouton `Enregistrer`
   - L'utilisateur choisit `todo` / `in progress` / `done` puis appuie sur "Enregistrer".

2. **`TaskFormActivity.kt`** — `setupStatusSpinner()`
   - Remplit le Spinner avec les libellés issus de `Task.ALL_STATUSES` / `Task.statusLabel()`.

3. **`TaskFormActivity.kt`** — `selectedStatus()`
   - Lit la position sélectionnée dans le Spinner et retourne le statut technique (`todo`, `in_progress` ou `done`).

4. **`TaskFormActivity.kt`** — `saveTask()`
   - Lit les champs du formulaire (titre, description, date, statut).
   - **Mise à jour en base** :
     - mode édition : `taskDao.update(updatedTask)` (la tâche copiée contient le nouveau statut)
     - mode création : `taskDao.insert(newTask)` (la nouvelle tâche contient le statut choisi)
   - Ferme l'écran avec `finish()`.

5. **`data/TaskDao.kt`** — `update(task)` ou `insert(task)`
   - Room écrit la tâche en base SQLite.

6. **`MainActivity.kt`** — `onResume()` puis `loadTasks()`
   - Quand on revient sur la liste, `onResume()` recharge les données depuis la base.
   - `loadTasks()` lit `taskDao.getAll()` puis appelle `adapter.submitList(tasks)`.

7. **`adapter/TaskAdapter.kt`** — `bind(task)` / `updateTitleStrike(done)`
   - La ligne est réaffichée avec le bon état (case cochée si `done`, titre barré si `done`).

8. **`TaskDetailActivity.kt`** — `onResume()` puis `loadTask()` puis `displayTask(task)` *(si on revient sur le détail)*
   - Le détail recharge la tâche depuis la base et met à jour le badge de statut / les textes.

**Résultat visible :** le statut choisi dans le formulaire est sauvegardé, et la liste/détail affichent le bon badge, la bonne case et le titre barré si nécessaire.

## 3. Fonctions à montrer dans la vidéo (résumé rapide)

| Ordre | Fichier | Fonction | Rôle |
|---|---|---|---|
| 1 | `adapter/TaskAdapter.kt` | `bind()` | Détecte le clic sur la case et appelle le callback |
| 2 | `MainActivity.kt` | `onTaskChecked()` | Convertit "coché ?" en statut `done` / `todo` |
| 3 | `MainActivity.kt` | `updateTaskStatus()` | Fonction centrale : met à jour la base puis l'UI |
| 4 | `data/TaskDao.kt` | `updateStatus()` | Requête SQL de mise à jour du statut |
| 5 | `MainActivity.kt` | `loadTasks()` | Recharge la liste depuis Room |
| 6 | `adapter/TaskAdapter.kt` | `submitList()` / `bind()` / `updateTitleStrike()` | Rafraîchit l'affichage (case + titre barré) |
| 7 | `TaskFormActivity.kt` | `selectedStatus()` | Lit le statut choisi dans le Spinner |
| 8 | `TaskFormActivity.kt` | `saveTask()` | Sauvegarde la tâche (statut inclus) en base |
| 9 | `data/TaskDao.kt` | `update()` / `insert()` | Écrit la tâche en base |
| 10 | `MainActivity.kt` / `TaskDetailActivity.kt` | `onResume()` | Recharge l'UI au retour sur l'écran |
