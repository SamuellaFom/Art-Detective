#!/usr/bin/env bash
# Crée les tickets de l'étape 3 (Finitions) sur SamuellaFom/Art-Detective.
# Usage : bash setup-etape3.sh   (gh doit être connecté avec le compte linerol)
set -euo pipefail

REPO="SamuellaFom/Art-Detective"
MILESTONE="Étape 3 · Finitions"

# create <titre> <labels séparés par des virgules> <assigné>  (corps lu sur stdin)
create() {
  gh issue create --repo "$REPO" --milestone "$MILESTONE" \
    --title "$1" --label "$2" --assignee "$3" --body-file -
}

create "Bug : XP infinie en rejouant une œuvre résolue + double validation" "bug" "linerol" <<'EOF'
Retour de review de #35 : on peut relancer une enquête déjà résolue et regagner de l'XP à chaque fois. Un double tap rapide sur « Valider » enregistre aussi la réponse deux fois.

**À faire**
- [ ] Une œuvre déjà dans `unlockedArtworkIds` rapporte 0 XP et n'augmente pas `solvedCount`
- [ ] `isSubmitting` dans `InvestigationUiState` : `submit()` ne fait rien si une validation est en cours
- [ ] Test unitaire : rejouer une œuvre débloquée donne 0 XP
- [ ] Vérifier : résoudre une enquête, la relancer, l'XP ne bouge plus
EOF

create "Favoris : charger les œuvres en un seul appel réseau" "enhancement,données" "SamuellaFom" <<'EOF'
L'onglet Favoris fait aujourd'hui un appel `artworks/{id}` par œuvre. L'API accepte `GET /artworks?ids=1,2,3`.

**À faire**
- [ ] `ArtInstituteApi` : endpoint `artworks` avec le paramètre `ids` (+ `fields`)
- [ ] `ArtworkRepository.getArtworks(ids: List<Int>)` dans les 3 implémentations (Remote, Fake…)
- [ ] `FavoritesViewModel` / use case : un seul appel pour toute la liste
- [ ] Vérifier : 3 favoris → une seule requête dans Logcat (OkHttp)
EOF

create "Série de jours : mettre à jour le compteur « j » de l'accueil" "bug,données" "linerol" <<'EOF'
Retour de review de #35 : `streakDays` n'est jamais mis à jour, l'accueil affiche toujours « 0 j ».

**À faire**
- [ ] `PlayerStatsEntity` : ajouter `lastPlayedDate` (epoch day, `Long?`)
- [ ] Base Room en version 2 (`fallbackToDestructiveMigration` déjà en place) + schéma `2.json` commité
- [ ] `recordAnswer` : même jour → inchangé ; lendemain → +1 ; plus d'un jour d'écart → repart à 1
- [ ] Tests unitaires de la règle de calcul (sans Room)
EOF

create "Navigation : revenir à l'accueil après la fiche artiste" "enhancement,écran" "SamuellaFom" <<'EOF'
Retour de review de #35 : après la fiche artiste, le retour ramène sur l'enquête terminée.

**À faire**
- [ ] En ouvrant la fiche artiste depuis une enquête, retirer l'enquête de la pile (`popUpTo`)
- [ ] Vérifier : Accueil → Enquête → Fiche artiste → Retour = Accueil
EOF

create "Application en anglais avec stringResource" "enhancement,écran" "linerol" <<'EOF'
Tous les textes de l'interface sont écrits en dur en français, et la biographie de l'API est en anglais. On passe toute l'app en anglais, avec les textes dans `strings.xml`.

**Règles**
- Chacun traduit ses écrans : Nerol = enquête, artiste, navigation ; Samuella = accueil, galerie, favoris
- À faire **après** les autres tickets de l'étape 3 (mêmes fichiers → conflits)

**À faire**
- [ ] Textes Compose → `res/values/strings.xml` + `stringResource(R.string.…)`
- [ ] Enums `HintType` et `Rank` : `@StringRes val label: Int`
- [ ] Textes de repli de la couche data (« Date inconnue »…) → en anglais
- [ ] Bonus si le temps le permet : `res/values-fr/strings.xml` pour une app bilingue
EOF

create "Tests des ViewModels avec kotlinx-coroutines-test" "test" "linerol" <<'EOF'
Les use cases, DTO et repositories sont testés, mais aucun ViewModel.

**À faire**
- [ ] Dépendance `testImplementation(kotlinx-coroutines-test)`
- [ ] `MainDispatcherRule` (remplace `Dispatchers.Main` pendant les tests)
- [ ] Déplacer `GalleryViewModelTest` dans `test/.../ui/gallery/` et retirer `@Ignore`
- [ ] `InvestigationViewModelTest` : chargement, indice, bonne et mauvaise réponse
EOF

create "README final" "documentation" "SamuellaFom" <<'EOF'
Le README ne parle pas encore de Room et ne présente pas l'app.

**À faire**
- [ ] Fonctionnalités + captures d'écran des 5 écrans
- [ ] Architecture : MVVM, use cases, Retrofit, Room, `AppContainer`
- [ ] Lancer le projet et les tests
- [ ] Limites connues (bio de l'API, origine de l'artiste, migration destructive…)
EOF

echo "✅ 7 tickets créés dans « $MILESTONE »"
