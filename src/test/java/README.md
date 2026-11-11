# Tests d'intégration REST

Les tests d'intégration du dossier `com/wgt/imt/architecture/interfaces/rest/` exercent les
endpoints des contrôleurs (clients, véhicules, contrats) via Spring MVC et une vraie
instance MongoDB :

- `ClientsAndVehiculesControllerIntegrationTest` : clients et véhicules
- `ContratsControllerIntegrationTest` : contrats et règles de réservation
- `ContratsEventsIntegrationTest` : panne d'un véhicule et contrats en retard

## Pourquoi Docker ?

Les tests utilisent [Testcontainers](https://testcontainers.com/) pour démarrer
automatiquement MongoDB (`mongo:8.0.4`) dans un conteneur temporaire. Cela permet
de tester le parcours HTTP jusqu'à la persistance réelle, sans mocker les
repositories ni dépendre d'une base locale partagée. Les fixtures sont chargées
avant chaque test, les collections nettoyées après chaque test, puis le conteneur
est arrêté et supprimé à la fin de la suite.

Il faut donc qu'un moteur compatible Docker soit démarré et accessible depuis la
JVM qui lance les tests. Un serveur MongoDB local seul ne remplace pas ce
prérequis : la suite utilise l'URI fournie par le conteneur éphémère.

## Prérequis et installation

### Développement local sous Windows

1. Activer la virtualisation matérielle dans le BIOS/UEFI :
   - sur un processeur AMD, activer **SVM Mode** ;
   - sur un processeur Intel, activer **Intel Virtualization Technology (VT-x)**.

   Enregistrer les modifications et redémarrer Windows. Dans le Gestionnaire des
   tâches, la page **Performances > Processeur** doit indiquer que la
   virtualisation est activée.
2. Ouvrir PowerShell **en tant qu'administrateur**, puis installer WSL 2 et une
   distribution Linux par défaut :

   ```powershell
   wsl --install
   ```

   Redémarrer Windows si cela est demandé. Au premier lancement de la
   distribution, terminer sa configuration en créant le compte Linux. Vérifier
   l'installation avec :

   ```powershell
   wsl --status
   ```

   Si WSL est déjà installé, le mettre à jour avec `wsl --update`.
3. Installer et démarrer [Docker Desktop](https://docs.docker.com/desktop/setup/install/windows-install/),
   en utilisant le backend **WSL 2**. Dans les paramètres de Docker Desktop,
   vérifier que **Use the WSL 2 based engine** est activé. Si nécessaire, activer
   l'intégration WSL pour la distribution Linux utilisée.
4. Vérifier que Docker Desktop indique que le moteur est démarré. Dans PowerShell,
   vérifier que le moteur est joignable :

   ```powershell
   docker info
   ```

   Cette commande doit afficher les informations du serveur Docker, sans erreur
   de connexion. Si elle échoue, démarrer Docker Desktop et vérifier que le
   contexte Docker sélectionné pointe vers son moteur.

### Intégration continue

Sur un runner GitHub-hosted Linux tel que `ubuntu-latest`, Docker est déjà
disponible : aucune installation supplémentaire n'est nécessaire dans le
workflow. Il suffit d'y lancer les tests Maven.

Sur un runner auto-hébergé ou un autre fournisseur CI, installer/démarrer un
moteur Docker compatible sur le runner, puis s'assurer que l'utilisateur qui
exécute Maven a le droit d'y accéder. La configuration doit rendre le moteur
accessible à Testcontainers (par exemple via le socket Docker sur Linux). Le
runner doit également pouvoir télécharger l'image MongoDB si elle n'est pas
déjà présente localement.

## Exécution

Depuis la racine du dépôt, lancer uniquement cette suite :

```shell
mvn -Dtest=*IntegrationTest test
```

Ou lancer toute la suite de tests :

```shell
mvn test
```

Le premier lancement peut prendre plus longtemps, car Docker doit télécharger
l'image MongoDB. Aucun service MongoDB local n'est à configurer : Testcontainers
fournit l'URI et supprime le conteneur après les tests.

Si Testcontainers affiche `Could not find a valid Docker environment`, vérifier
que le moteur Docker est démarré et joignable par le même utilisateur/processus
qui lance Maven ou IntelliJ.
