# Mode Banque A56

Petit utilitaire personnel pour Samsung Galaxy A56 (non rooté, One UI 9).

Une tuile Réglages rapides **« Mode Banque »** (+ une icône d'accueil) qui, en **un tap** :

- **ON** : désactive les options développeur + coupe le(s) service(s) d'accessibilité
  (c'est ce que CIH Bank / Attijariwafa détectent et qui bloque leur ouverture).
- **OFF** (2ᵉ tap, ou auto après 5 min) : **restaure fidèlement** l'état d'origine —
  options dév, accessibilité, **et la disposition des tuiles** (donc ta tuile *Sensors Off*
  revient toute seule à sa place).

Rien n'est contourné : pendant le mode banque, les options dév et l'accessibilité
sont **réellement** coupées. L'app ne fait que t'éviter la manip manuelle.

## Installation (une seule fois)

L'APK est compilée automatiquement par GitHub Actions (onglet **Actions** → dernier run →
artefact **ModeBanqueA56-debug**).

1. Installer l'APK (Play Protect bloque le sideload → passer par ADB) :
   ```
   adb install --user 0 app-debug.apk
   ```
2. Accorder la permission système (indispensable, une seule fois) :
   ```
   adb shell pm grant ma.amine.modebanque android.permission.WRITE_SECURE_SETTINGS
   ```
3. Ajouter la tuile **Mode Banque** dans le volet des Réglages rapides
   (dérouler → ＋ / Modifier les boutons → glisser la tuile).

## Rappel capteurs

Sur l'A56, la tuile *Sensors Off* (tous capteurs) n'est pilotable que manuellement.
L'app remet la tuile **en place** au retour ; il te reste juste à **la taper** si tu veux
recouper les capteurs. Une notification te le rappelle.

## Build local (optionnel)

Nécessite le SDK Android + JDK 17 :
```
./gradlew assembleDebug
```
APK produite : `app/build/outputs/apk/debug/app-debug.apk`
