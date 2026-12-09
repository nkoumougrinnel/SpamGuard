# TP Final SpamGuard — Réponses

## Question de cours

Fermez complètement l'application puis rouvrez-la. Que devient l'historique ? Est-il vidé à chaque fois que l'application est complètement fermée parce que l'historique est stocké dans MutableLiveData à l'intérieur du AnalyseRepository et c'est ? Pourquoi ? Comment le conserver (pensez au TP « Carnet de Personnes ») ?

**Q1.** Un modèle qui répond toujours « ham » aurait une exactitude d'environ 87 % car 87 % du dataset sont normaux ; l'exactitude est donc trompeuse car le modèle ne détecte aucune arnaque.

**Q2.** L'erreur la plus grave est le Faux négatif et la métrique à surveiller est le Recall.

---

## TP Final

### 1)
Sur notre téléphone et sur le PC, ouvrez https://spamguard.sikapal.org/api/sante. Notez la réponse.

### 2)
Ouvrez la documentation interactive https://spamguard.sikapal.org/docs (générée automatiquement par FastAPI).

### 3)
Pour chaque route, cliquez sur **Try it out → Execute**, puis complétez ce tableau dans votre REPONSES.md.

| Méthode | URL | Corps envoyé | Code HTTP reçu | Réponse |
|---------|-----|--------------|----------------|---------|
| GET | /api/sante | — | 200 OK | `{ "statut": "ok" }` |
| GET | /api/modele | — | 200 OK | `{ "algorithme": "Naive Bayes", "exactitude": 0.9874, "precision_spam": 0.9927, "rappel_spam": 0.9128, "f1_spam": 0.951, "nb_entrainement": 4459, "nb_test": 1115, "date_entrainement": "2026-11-11 19:17" }` |
| POST | /api/analyser | `{ "texte": "Congratulations ! you won a free iphone. Click here to claim" }` | 200 OK | `{ "spam": true, "label": "spam", "probabilite_spam": 0.9906 }` |
| POST | /api/analyser avec un texte vide | `{ "texte": " " }` | 200 OK | `{ "status": 422, "message": "Le texte doit contenir entre 1 et 1000 caractères." }` |

### 4)
Dans le projet Android, les fichiers de l'interface Java qui décrit les appels est **APIService.java** ; la classe Java qui correspond à la réponse de `/api/analyser` est la classe **ReponseAnalyse.java**.

### Partie D : 2)

| # | Situation provoquée | Méthode appelée (onResponse ou onFailure) | Message ou exception obtenue | Explication en une phrase |
|---|---------------------|-------------------------------------------|------------------------------|---------------------------|
| 1 | Téléphone en mode avion | onFailure | Le téléphone n'a pas de réseau, il ne peut même pas contacter le serveur DNS | — |
| 2 | Faute de frappe dans le nom de domaine | onFailure | Le nom de domaine n'existe pas sur internet, la requête ne peut pas aboutir | — |
| 3 | URL en http:// au lieu de https:// | onResponse | On essaye de parler en clair (http) à un serveur qui attend une connexion chiffrée | — |
| 4 | Chemin erroné dans ApiService (api/santé) | onResponse | La requête a bien atteint le serveur, mais la page demandée n'existe pas. | — |
| 5 | Analyse d'un texte composé uniquement d'espaces, envoyé sans vérification côté app | onResponse | Le serveur a reçu la requête, mais il refuse de la traiter car les données sont invalides. FASTAPI renvoie un message d'erreur JSON. | — |

---

## Questions de compréhension à répondre dans le fichier readme avec vos noms.

Pour passer de l'API locale à l'API hébergée, une seule ligne Java a changé et le reste du code (modèles, ViewModel, écrans) n'a-t-il pas eu besoin d'être modifié parce que Retrofit utilise le principe d'abstraction en changeant l'URL de base dans RetrofitClient ; toutes les requêtes sont automatiquement redirigées vers cette interface.

L'adresse 10.0.2.2 fonctionne dans l'émulateur, mais pas sur un vrai téléphone, parce que c'est une adresse virtuelle spéciale créée par l'émulateur d'Android.

La différence entre un appel qui arrive dans `onFailure` et une réponse 404 ou 422 qui arrive dans `onResponse` est que `onFailure` est appelé lorsque la requête n'a pas abouti et `onResponse` quand la requête a atteint le serveur mais que celui-ci a renvoyé une erreur.

On n'a plus besoin du fichier `network_security_config.xml` parce qu'il servait de configuration pour autoriser uniquement le trafic http non sécurisé vers l'adresse 10.0.2.2 pendant le développement.

### Livrable :

Deux captures d'écran prises sur un vrai téléphone :

**Pastille verte — message fiable (non-spam) :**

![Pastille verte - message fiable](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/fiable.png)

**Pastille rouge — spam (mode avion) :**

![Pastille rouge - spam en mode avion](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/spam.png)

---

## Captures supplémentaires extraites du fichier tp_final.docx

Les images suivantes étaient intégrées directement dans le document `.docx` original :

| Image | Fichier |
|-------|---------|
| Image 1 | `captures/image1.png` |
| Image 2 | `captures/image2.png` |
| Image 3 | `captures/image3.png` |
| Image 4 | `captures/image4.png` |
| Image 5 | `captures/image5.jpg` |
| Image 6 | `captures/image6.jpg` |

![Image 1](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image1.png)

![Image 2](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image2.png)

![Image 3](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image3.png)

![Image 4](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image4.png)

![Image 5](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image5.jpg)

![Image 6](/Users/roselooga/Documents/Tp_Sikapa/SpamGuard/captures/image6.jpg)