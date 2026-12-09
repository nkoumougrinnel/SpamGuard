# SpamGuard — Réponses aux questions

**Projet :** SpamGuard — détection de SMS frauduleux (modèle scikit-learn + API FastAPI + application Android Java).

**Auteur :** NKOUMOU TJADE (étudiant A, IR).

**Téléphone de test :** itel A671L, Android 14 (SDK 34), 720 × 1600.

> Les résultats de la Partie D et les captures proviennent de tests réels effectués sur ce téléphone avec l'API hébergée `https://spamguard.sikapal.org`.

---

## Partie 1 — Entraîner et évaluer le modèle

### Questions

**1. Un « modèle » qui répond toujours ham aurait quelle exactitude sur ce dataset ? Pourquoi l'exactitude seule est-elle donc trompeuse ?**

Le dataset contient **5 574 SMS** : **4 827 ham** (86,6 %) et **747 spam** (13,4 %). Un modèle qui répond toujours `ham` aurait donc une exactitude de :

**4 827 / 5 574 = 86,6 %**

L'exactitude seule est **trompeuse** parce que le dataset est **déséquilibré** : ce modèle ne détecte **aucun** spam, son **rappel spam est de 0 %** et il n'apporte rien à la tâche. Il faut donc regarder aussi la **précision spam**, le **rappel spam**, le **F1 spam** et la **matrice de confusion** (VN, FP, FN, VP).

**2. Pour un filtre anti-arnaque, quelle erreur est la plus grave : un faux positif ou un faux négatif ? Quelle métrique faut-il surveiller en priorité ?**

- **Faux positif (FP)** : un message légitime est signalé comme spam (fausse alerte).
- **Faux négatif (FN)** : une arnaque est classée comme ham (l'utilisateur n'est pas averti).

Pour un filtre anti-arnaque, le **faux négatif** est le plus grave : une arnaque non signalée peut provoquer une perte financière (lien frauduleux, Mobile Money, code PIN). La métrique à surveiller en priorité est donc le **rappel spam**.

La **précision** reste importante pour ne pas alarmer à tort, et le **F1** résume le compromis. Nuance : si l'application **bloquait** automatiquement les messages, un faux positif deviendrait aussi critique. Ici elle se contente d'afficher un verdict, donc manquer une arnaque est le pire cas.

---

## Partie 2 — L'écran d'analyse

### Test d'un SMS d'arnaque en français (étape 4)

SMS testé sur le téléphone :

> « Felicitations vous avez gagne 500000 FCFA cliquez sur ce lien pour recevoir votre prix »

Résultat obtenu : **« Message fiable »**, confiance du modèle **87 %**, soit une **probabilité de spam d'environ 13 %**.

![Test d'un SMS d'arnaque en français : verdict « Message fiable », confiance 87 %](captures/capture-sms-francais.png)

Le modèle est entraîné sur **SMS Spam Collection**, un corpus **anglais** : le TF-IDF construit son vocabulaire à partir de mots anglais. Les mots français de ce message (« Felicitations », « gagne », « cliquez », « recevoir », « prix ») sont absents de ce vocabulaire : le vecteur obtenu est très pauvre et le modèle le classe **ham** avec une faible probabilité de spam.

Ce n'est pas un bug de l'application mais une **limite du jeu d'entraînement**. Pour améliorer : entraîner le modèle sur un **dataset français** d'arnaques, ajouter des indices indépendants de la langue (URL, numéros surtaxés, montants, mots-clés) ou utiliser un modèle **multilingue**.

---

## Partie 3 — L'écran historique

### Question de cours

**Fermez complètement l'application puis rouvrez-la. Que devient l'historique ? Pourquoi ? Comment le conserver ?**

Après fermeture complète puis réouverture, **l'historique est vide**.

L'historique est stocké uniquement **en mémoire** dans le singleton `AnalyseRepository`, via un `MutableLiveData<List<Analyse>>`. Le singleton vit tant que le **processus** de l'application est vivant. Une rotation d'écran ne le détruit pas (le ViewModel et le Repository survivent au changement de configuration), mais fermer complètement l'application **tue le processus** : la RAM est libérée et la liste disparaît.

Pour le conserver, il faut le **persister** sur le téléphone :

- une base **SQLite** (`SQLiteOpenHelper` ou **Room**), comme dans le TP « Carnet de Personnes » ;
- un fichier **JSON** ou des **SharedPreferences** ;
- **Firebase** ou un stockage distant.

Le Repository deviendrait alors la couche qui **charge** l'historique au démarrage, **insère** chaque analyse et **supprime** tout lors du vidage.

---

## Partie Finale — Intégrer l'API hébergée

### Partie A — Explorer l'API avant de coder

Réponses relevées sur `https://spamguard.sikapal.org` :

| Méthode | URL | Corps envoyé (JSON) | Code HTTP | Réponse (JSON) |
|---|---|---|---|---|
| GET | `/api/sante` | — | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | — | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,...}` |
| POST | `/api/analyser` | `{"texte":"..."}` | 200 | `{"spam":false,"label":"ham","probabilite_spam":0.13}` (les valeurs dépendent du texte) |
| POST | `/api/analyser` avec un texte vide | `{"texte":""}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Remarque : le tableau `detail: [...]` affiché dans Swagger est le **schéma par défaut** de FastAPI. La réponse réelle de notre API utilise le **gestionnaire d'exception personnalisé** de `api/main.py`, donc `status` + `message`.

Un texte composé uniquement d'espaces (`"   "`) donne aussi **422**, car Pydantic applique `strip_whitespace=True` avant de vérifier `min_length=1`.

Correspondance dans le projet Android :

| Élément | Fichier |
|---|---|
| Interface qui décrit les appels | `network/ApiService.java` |
| Réponse de `/api/analyser` | `model/ReponseAnalyse.java` |
| Réponse de `/api/sante` | `model/EtatServeur.java` |
| Réponse de `/api/modele` | `model/InfosModele.java` |

### Partie B — Faire pointer l'app vers le serveur

**1. La seule ligne à modifier** est l'URL de base dans `network/RetrofitClient.java` :

```java
private static final String BASE_URL = "https://spamguard.sikapal.org/";
```

L'URL doit se terminer par `/`. Sans ce slash, Retrofit lève `IllegalArgumentException: baseUrl must end in /` (ou résout les chemins relatifs au mauvais endroit).

**2. Éléments retirés** (ils ne servaient qu'au HTTP local) :

- l'attribut `android:networkSecurityConfig="@xml/network_security_config"` dans `AndroidManifest.xml` ;
- le fichier `res/xml/network_security_config.xml`.

Élément **conservé** : la permission `INTERNET`. Les fichiers `backup_rules.xml` et `data_extraction_rules.xml` ne concernent pas le réseau et restent en place.

**3. Installation :** l'ancienne version a été désinstallée (`adb uninstall com.supptic.spamguard`, à cause d'une signature différente), puis la nouvelle a été installée avec `./gradlew :app:installDebug`.

**4. Analyse de l'exemple d'arnaque :** la **carte rouge** s'affiche.

![Carte rouge « Arnaque probable » après analyse de l'exemple d'arnaque](captures/spam.png)

**5. Icône de l'APK :** une icône personnalisée a été ajoutée (bouclier + enveloppe sur dégradé bleu) dans `res/drawable/ic_launcher_foreground.xml`, avec les mipmaps adaptatifs `mipmap-anydpi-v26/ic_launcher.xml` et `ic_launcher_round.xml`.

### Partie C — Coder l'appel `/api/sante`

Le chemin respecte le **MVVM** :

`MainActivity → AnalyseViewModel → AnalyseRepository → ApiService (Retrofit) → GET /api/sante`

| Fichier | Ce qui a été écrit |
|---|---|
| `model/EtatServeur.java` | Champ `String statut` (nom identique à la clé JSON) + getter |
| `network/ApiService.java` | `@GET("api/sante") Call<EtatServeur> verifierSante();` |
| `data/AnalyseRepository.java` | `verifierServeur(Rappel<EtatServeur> rappel)` qui réutilise `executer(...)` |
| `viewmodel/AnalyseViewModel.java` | `MutableLiveData<Resultat<EtatServeur>>`, getter en `LiveData`, `verifierServeur()` qui publie d'abord `CHARGEMENT` |
| `ui/MainActivity.java` | Observation du LiveData et mise à jour de la pastille, relance dans `onResume()` et au clic |

Comportement implémenté :

| État reçu | Texte | Couleur |
|---|---|---|
| `CHARGEMENT` | Vérification… | `on_primary_20` (blanc translucide) |
| `SUCCES` et `statut == "ok"` | Serveur en ligne | `safe` (vert) |
| `ERREUR` | Serveur hors ligne | `danger` (rouge) |

![Pastille verte « Serveur en ligne » sur le téléphone](captures/capture-pastille-verte.png)

Aucun appel Retrofit n'est fait dans l'Activity : elle ne connaît que le ViewModel et les `LiveData`.

### Partie D — Comprendre les erreurs réseau

Modification de `AnalyseRepository.onFailure` pour afficher et journaliser la vraie cause :

```java
public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
    String message = t.getClass().getSimpleName() + " : " + t.getMessage();
    Log.e(TAG, message, t);
    rappel.surResultat(Resultat.erreur(message));
}
```

Un log a aussi été ajouté dans la branche `onResponse` en erreur :

```java
String message = messageErreur(response);
Log.e(TAG, "HTTP " + response.code() + " : " + message);
```

Résultats **réellement observés** sur le téléphone :

| # | Situation provoquée | Méthode appelée | Message / exception obtenue | Explication |
|---|---|---|---|---|
| 1 | Téléphone en mode avion (réseau coupé) | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Aucune interface réseau : le DNS ne peut pas résoudre le domaine. La pastille passe au rouge (capture : `captures/capture-pastille-rouge.png`). |
| 2 | Faute de frappe dans le domaine (`spamguard.sikapal.orgg`) | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.orgg": No address associated with hostname` | Le nom de domaine n'existe pas : résolution DNS impossible. |
| 3 | URL en `http://` au lieu de `https://` | `onFailure` | `UnknownServiceException : CLEARTEXT communication to spamguard.sikapal.org not permitted by network security policy` | Android bloque le HTTP non chiffré depuis API 28, et la configuration réseau locale a été retirée. |
| 4 | Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` (404) | `HTTP 404 : Erreur 404` | Le serveur répond ; `isSuccessful()` est faux. `messageErreur` ne trouve pas de clé `message` dans `{"detail":"Not Found"}` et renvoie « Erreur 404 ». |
| 5 | Texte composé uniquement d'espaces, envoyé sans contrôle côté app | `onResponse` (422) | `HTTP 422 : Le texte doit contenir entre 1 et 1000 caractères.` | Le serveur valide et rejette : `strip_whitespace` rend le texte vide. C'est une erreur HTTP, pas une erreur réseau. Le contrôle côté app a été temporairement désactivé pour le test, puis remis. |

![Pastille rouge « Serveur hors ligne » en mode avion](captures/capture-pastille-rouge.png)

Après chaque test, le code correct a été remis (URL, domaine, chemin) et l'application réinstallée.

### Questions de compréhension

**1. Pour passer de l'API locale à l'API hébergée, une seule ligne Java a changé. Pourquoi le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié ?**

Parce que l'adresse est **centralisée** dans `RetrofitClient` et que le reste du code dépend d'**abstractions** : `ApiService` décrit le contrat (routes et types), le Repository orchestre, le ViewModel expose des `LiveData`, l'Activity affiche. Le contrat d'API (routes, JSON) est identique ; seule la **configuration** change. C'est l'intérêt de la séparation des responsabilités : la logique métier ne connaît pas l'adresse du serveur.

**2. Pourquoi l'adresse `10.0.2.2` fonctionnait-elle dans l'émulateur, mais pas sur un vrai téléphone ?**

`10.0.2.2` est une **adresse spéciale de l'émulateur Android** qui pointe vers la boucle locale de l'ordinateur hôte (`127.0.0.1`). Sur un vrai téléphone, `10.0.2.2` ne désigne pas le PC. Il faut soit l'**IP locale du PC** (téléphone et PC sur le même Wi-Fi, pare-feu ouvert sur le port 8000), soit un **serveur accessible publiquement** comme ici.

**3. Quelle est la différence entre un appel qui arrive dans `onFailure` et une réponse 404 ou 422 qui arrive dans `onResponse` ?**

- `onFailure` : l'appel échoue **sans réponse HTTP valide** — DNS, connexion refusée, timeout, TLS, HTTP non autorisé, etc.
- `onResponse` : une **réponse HTTP est arrivée**, même si le statut est 4xx ou 5xx (404 route inconnue, 422 validation). Il faut tester `response.isSuccessful()` et lire `response.errorBody()` pour les erreurs.

Autrement dit : `onFailure` = « je n'ai pas pu parler au serveur » ; `onResponse` = « le serveur m'a répondu, mais peut-être avec une erreur ».

**4. Pourquoi n'avez-vous plus besoin du fichier `network_security_config.xml` ?**

Ce fichier autorisait le **HTTP en clair** vers des adresses locales de développement (`10.0.2.2`, IP du PC). L'API hébergée utilise **HTTPS**, et Android autorise HTTPS par défaut. Le fichier ne servait donc plus à rien ; le retirer est aussi une bonne pratique de sécurité (on n'autorise plus de trafic non chiffré).

### Bonus

**1. Temps de réponse**

Principe d'intégration : mesurer la durée autour de l'appel et l'afficher sous la carte de résultat.

```java
// dans MainActivity, au moment de lancer l'analyse
long debut = System.currentTimeMillis();
viewModel.analyser(texte);

// dans l'observer, sur SUCCES ou ERREUR
long duree = System.currentTimeMillis() - debut;
tvTempsReponse.setText("Réponse en " + duree + " ms");
```

Il suffit d'ajouter un `TextView` (`@+id/tvTempsReponse`) sous `cardResultat` dans `activity_main.xml`, et de le remettre à vide quand l'état repasse à `CHARGEMENT`.

Mesures réseau effectuées sur l'API hébergée (HTTPS, depuis le même accès que le téléphone) :

| Essai | Durée totale | Connexion TCP | Poignée de main TLS |
|---|---|---|---|
| 1 | 1,42 s | 178 ms | 824 ms |
| 2 | 0,91 s | 78 ms | 571 ms |
| 3 | 1,03 s | 56 ms | 626 ms |

Le premier appel à froid a pris environ **4,9 s** (résolution DNS + TLS + démarrage côté serveur). Les appels suivants se stabilisent autour de **1 s**, dominés par la latence réseau et TLS plutôt que par le modèle lui-même.

Pour comparer **Wi-Fi et 4G**, il faut répéter une dizaine d'analyses sur chaque réseau et prendre la moyenne. Le passage de l'un à l'autre n'a pas été refait ici pour ne pas couper la connexion utilisée pendant la session ; en 4G, la latence RTT est généralement plus élevée et la durée devrait augmenter.

**2. Bascule local / serveur**

Principe : stocker l'URL choisie dans les `SharedPreferences` et reconstruire Retrofit quand elle change.

- Ajouter une entrée de menu « Serveur » dans `menu_main.xml`.
- Au clic, ouvrir un `AlertDialog` avec deux choix : « Serveur hébergé » (`https://spamguard.sikapal.org/`) et « PC local » (`http://10.0.2.2:8000/` pour l'émulateur, `http://<IP_DU_PC>:8000/` pour un vrai téléphone).
- Enregistrer le choix : `prefs.edit().putString("api_url", url).apply();`.
- Dans `RetrofitClient`, lire l'URL depuis les préférences et reconstruire l'instance Retrofit si elle a changé ; le Repository doit appeler `RetrofitClient.getApi()` à chaque requête au lieu de garder une référence figée.

Attention : le serveur local en **HTTP** exige de réautoriser le trafic en clair (fichier `network_security_config.xml` en debug, ou `android:usesCleartextTraffic="true"`), alors que le serveur hébergé reste en **HTTPS**. Sur un vrai téléphone, `10.0.2.2` ne fonctionne pas : il faut l'IP LAN du PC et ouvrir le pare-feu.

### Livrables de la partie finale

- [x] `REPONSES.md` complété (ce fichier).
- [x] Application fonctionnelle sur un **vrai téléphone** (itel A671L, Android 14), avec l'API hébergée, sans serveur sur le PC.
- [x] Pastille d'état : capture **verte** (`captures/capture-pastille-verte.png`) et capture **rouge** en mode avion (`captures/capture-pastille-rouge.png`).
- [x] Partie C intégrée en respectant le MVVM : **aucun appel Retrofit dans l'Activity**.
- [x] Icône personnalisée de l'APK (bouclier + enveloppe, dégradé bleu).
- [x] Pull Request `feature/api-hebergee` → `develop`.
