# BooqIn Android

## Lancer le projet

- Télécharger le serveur web à l'adresse suivante : https://gitlab.com/Scoutman/booqin-mokeddem
- Compiler le projet avec maven :
```shell
cd booqin-mokeddem
mvn clean package
```
- Télécharger le SGBD utilisé par le serveur à l'adresse suivante : http://www.h2database.com/html/download.html (sélectionner la version `Binary JAR`)
- Lancer la base de données en tant que serveur :
```shell
java -cp h2-{version}.jar org.h2.tools.Server -ifNotExists &
```
- Lancer le serveur web (par défaut sur le port 8080) en n'oubliant pas de copier le fichier **.env** (contenant les variables d'environnement) dans le même répertoire que le jar du serveur web
```shell
cd target
java -jar original-booqin-mokeddem-1.0-SNAPSHOT.jar
```
- Ouvrir le projet sur Android Studio et cliquer sur **Run**

### Accès au serveur sur l'émulateur d'Android Studio

- Lancer l'émulateur sur Android Studio puis taper les commandes suivantes :
```shell
cd ~/Android/Sdk/platform-tools/
./adb reverse tcp:8080 tcp:8080
```
Sur linux, le dossier **Android** se trouve par défaut dans le répertoire personnel.

- (**Optionnel**) Tester le bon fonctionnement du serveur sur l'émulateur en tapant son adresse dans un navigateur web : `localhost:8080`
