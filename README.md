# BooqIn Android

## Lancer le projet

- Télécharger le SGBD utilisé par le serveur

http://www.h2database.com/html/download.html (sélectionner la version `Binary JAR`)

- Lancer la base de données en tant que serveur
```shell
java -cp h2-{version}.jar org.h2.tools.Server -ifNotExists &
```

Remplacer le `{version}` par la version téléchargée de H2.

- Télécharger le serveur web

https://gitlab.com/Scoutman/booqin-mokeddem

- Compiler le projet avec maven
```shell
cd booqin-mokeddem
mvn clean package
```

- Lancer le serveur web (par défaut sur le port 8080)

️⚠️ N'oubliez pas d'inclure le fichier **.env** (contenant les variables d'environnement) dans le même répertoire que le jar du serveur web

```shell
cd target
java -jar original-booqin-mokeddem-1.0-SNAPSHOT.jar
```
- Ouvrir le projet sur Android Studio et cliquer sur **Run**

### Accès au serveur depuis un émulateur ou un appareil Android

- Lancer un émulateur sur Android Studio

https://developer.android.com/studio/run/managing-avds?hl=fr

ou

- Connecter son appareil sur Android Studio

https://developer.android.com/studio/run/device?hl=fr

- Utiliser la commande adb pour accéder au serveur depuis un appareil Android

#### Linux

```shell
~/Android/Sdk/platform-tools/adb reverse tcp:8080 tcp:8080
```

- (**Optionnel**) Tester le bon fonctionnement du serveur en tapant son adresse dans un navigateur web : `localhost:8080`
