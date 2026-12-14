# Day2Day

Journal personnel Android pour suivre ses approches au jour le jour. Toutes les données restent sur le téléphone : l'application n'a pas accès à Internet.

## Fonctionnalités

- **Journal** : calendrier coloré selon le nombre d'approches du jour (échelle relative au meilleur jour du mois, 5 au minimum), statistiques du mois et streak.
- **Approches** : résultat (Instant date, Réussie, Open réussi, Rejet), date, prénom, numéro/Insta, 1er date, notes.
- **Debrief audio** : import d'un fichier ou enregistrement au micro, lecteur intégré, export du fichier.
- **Objectifs** : objectifs chiffrés suivis automatiquement (par jour, semaine ou mois), checklist et notes libres.
- **Réglages** : 4 thèmes de couleur, jours carrés ou ronds, police des titres et du texte, langue (français, anglais, espagnol), sauvegarde par export/import JSON.

Un résultat compte aussi pour tous ceux en dessous : une Instant date compte comme réussite et comme open réussi.

## Structure

| Chemin | Contenu |
|---|---|
| `assets/index.html` | Toute l'interface (HTML, CSS, JavaScript) |
| `assets/fonts/` | Polices intégrées (licence SIL OFL, via Fontsource) |
| `src/fr/day2day/journal/MainActivity.java` | WebView et pont natif : fichier de données, micro, lecture audio, import/export |
| `res/` | Icône (adaptative et classique) et thème Android |
| `tools/make_icon.py` | Génère les icônes dans `res/` (`pip install cairocffi`) |
| `build.sh` | Compile et signe l'APK sans Gradle |

## Compiler

Sur Debian ou Ubuntu :

```sh
sudo apt install default-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
./build.sh
```

L'APK signé se trouve dans `build/Day2Day.apk`.

## Signature

`build.sh` signe avec `release.keystore`, créé au premier build s'il n'existe pas. Le mot de passe se règle avec la variable `KEYSTORE_PASS`.

**Gardez ce fichier en lieu sûr et ne le publiez pas.** Android n'installe une mise à jour par-dessus l'ancienne version que si elle est signée avec la même clé. Avec une nouvelle clé, il faut désinstaller l'app, ce qui efface les données ; exportez une sauvegarde avant.

## Données

- Fiches, objectifs, notes et réglages : `data.json` dans le stockage privé de l'application.
- Audios : fichiers `debrief_*` dans le même dossier.
- L'export JSON contient tout sauf les audios.
- Les captures d'écran de l'application sont bloquées.
