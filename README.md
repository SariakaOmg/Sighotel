# Projet SIG

Application Spring Boot pour rechercher des hôtels et restaurants à proximité à Antananarivo.

## Prérequis

- Java 21
- PostgreSQL
- Maven installé, ou `mvnw` fonctionnel sur votre machine

## Base de données

La base PostgreSQL doit déjà exister et contenir les tables nécessaires, notamment `etablissement`, `fokontany` et `utilisateur`.

Le schéma n'est pas généré automatiquement par l'application. Spring Boot est configuré pour valider le schéma existant.

## Configuration

Vérifiez les paramètres dans `src/main/resources/application.properties` :

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`

## Lancer l'application

Depuis la racine du projet :

```bash
mvn spring-boot:run
```

Ou avec le wrapper Maven si disponible :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```bat
mvn spring-boot:run
```

## Démarrage

- Ouvrir l'application dans le navigateur.
- La page de démarrage redirige vers la connexion.
- Si vous n'avez pas de compte, aller sur la page d'inscription.
- Après connexion, l'accueil permet de lancer la recherche de proximité.

## Notes

- La session utilisateur est stockée côté serveur dans `HttpSession`.
- Le mot de passe est stocké sous forme de hash BCrypt.