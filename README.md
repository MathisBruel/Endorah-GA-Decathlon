# DecathlonGAHE

Un plugin Minecraft complet pour organiser et gérer des événements de décathlon avec interface web intégrée.

## 🎯 Description

DecathlonGAHE est un plugin Minecraft développé pour Endorah qui permet d'organiser des événements de décathlon avec plusieurs mini-jeux. Le plugin inclut une interface web moderne pour suivre les classements en temps réel et gérer les événements.

## ✨ Fonctionnalités

### 🎮 Gestion des Jeux
- **Système de mini-jeux modulaire** : Support pour différents types de jeux (Jump, etc.)
- **Gestion d'arènes multiples** : Chaque jeu peut avoir plusieurs arènes
- **Système de classement automatique** : Calcul automatique des scores et classements
- **Historique complet** : Sauvegarde de tous les jeux joués avec timestamps

### 🌐 Interface Web
- **Site web intégré** : Interface moderne accessible via navigateur
- **Temps réel** : Mise à jour automatique des classements et statuts
- **API REST** : Endpoints pour récupérer les données des jeux
- **Design responsive** : Compatible mobile et desktop

### 🔧 PlaceholderAPI
- **Placeholders complets** : Accès à toutes les données via PlaceholderAPI
- **Support des classements** : Affichage des scores et rangs des joueurs
- **Statuts des jeux** : Informations sur les jeux en cours et terminés

## 📋 Prérequis

- **Minecraft** : Version 1.21+
- **Paper/Spigot** : Serveur Minecraft compatible
- **Java** : Version 21+
- **PlaceholderAPI** : Plugin optionnel pour les placeholders
- **Plugin Jump** : Dépendance pour le mini-jeu Jump

## 🚀 Installation

1. **Téléchargez le plugin** depuis les releases
2. **Placez le fichier JAR** dans le dossier `plugins/` de votre serveur
3. **Redémarrez le serveur**
4. **Configurez le plugin** via le fichier `config.yml`
5. **Installez PlaceholderAPI** (optionnel mais recommandé)

## ⚙️ Configuration

### Configuration de base (`config.yml`)

```yaml
# Configuration du serveur web
web:
  host: "0.0.0.0"  # Adresse d'écoute
  port: 8080        # Port du serveur web
  url: "http://votre-serveur.com:8080"  # URL publique

# Configuration des jeux
games:
  jump:
    enabled: true
    arenas:
      - "Arene1"
      - "Arene2"
```

### Configuration des permissions

```yaml
# Permissions disponibles
decathlon.admin     # Permissions d'administration (OP par défaut)
decathlon.user      # Permissions pour jouer au décathlon
decathlon.bypass    # Permissions pour ne pas jouer (OP par défaut)
decathlon.reload    # Permissions pour recharger la config (OP par défaut)
```

## 🎮 Commandes

### Commande principale
```
/decathlon <sous-commande>
```

### Sous-commandes disponibles

| Commande | Description | Permission |
|----------|-------------|------------|
| `/decathlon start <jeu> <arène>` | Démarrer un jeu | `decathlon.admin` |
| `/decathlon stop` | Arrêter le jeu en cours | `decathlon.admin` |
| `/decathlon join <jeu> <arène>` | Rejoindre un jeu | `decathlon.user` |
| `/decathlon status` | Voir le statut des jeux | `decathlon.user` |
| `/decathlon classement` | Voir le classement global | `decathlon.user` |
| `/decathlon help` | Afficher l'aide | `decathlon.user` |
| `/decathlon reload` | Recharger la configuration | `decathlon.reload` |

## 🔗 PlaceholderAPI

### Placeholders disponibles

#### Informations générales
- `%decathlon_current_game%` - Numéro du jeu actuel
- `%decathlon_total_games%` - Nombre total de jeux joués
- `%decathlon_active_game%` - Numéro du jeu en cours
- `%decathlon_active_game_name%` - Nom du jeu en cours

#### Classement global
- `%decathlon_global_ranking%` - Top 10 du classement global
- `%decathlon_global_ranking_top%` - Premier du classement

#### Informations joueur
- `%decathlon_player_score%` - Score du joueur
- `%decathlon_player_rank%` - Rang du joueur

#### Historique des jeux
- `%decathlon_last_game%` - Dernier jeu joué
- `%decathlon_last_game_winner%` - Gagnant du dernier jeu
- `%decathlon_last_game_date%` - Date du dernier jeu

#### États des jeux individuels
- `%decathlon_game_1_status%` à `%decathlon_game_10_status%` - Statut des jeux
- `%decathlon_game_1_name%` à `%decathlon_game_10_name%` - Noms des jeux

#### Statistiques avancées
- `%decathlon_games_finished%` - Nombre de jeux terminés
- `%decathlon_games_in_progress%` - Nombre de jeux en cours
- `%decathlon_total_participants%` - Nombre total de participants
- `%decathlon_website_url%` - URL du site web

#### Placeholders par rang spécifique
- `%decathlon_rankof_X_global%` - Joueur au rang X du classement global
- `%decathlon_scoreof_X_global%` - Score du joueur au rang X du classement global
- `%decathlon_rankof_X_game_Y%` - Joueur au rang X du jeu Y
- `%decathlon_scoreof_X_game_Y%` - Score du joueur au rang X du jeu Y

**Exemples :**
- `%decathlon_rankof_1_global%` - Premier du classement global
- `%decathlon_scoreof_1_global%` - Score du premier du classement global
- `%decathlon_rankof_3_game_2%` - Troisième du jeu #2
- `%decathlon_scoreof_3_game_2%` - Score du troisième du jeu #2

### Exemples d'utilisation

#### Exemple basique (DeluxeMenus)
```yaml
menu_items:
  decathlon_info:
    material: DIAMOND_SWORD
    display_name: "&bDécathlon GAHE"
    lore:
      - "&7Jeu actuel: &e%decathlon_active_game_name%"
      - "&7Votre score: &a%decathlon_player_score%"
      - "&7Votre rang: &6#%decathlon_player_rank%"
      - "&7Total de jeux: &b%decathlon_total_games%"
```

#### Exemple avec classement par rang (DeluxeMenus)
```yaml
menu_items:
  podium:
    material: GOLD_BLOCK
    display_name: "&6&lPODIUM"
    lore:
      - "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
      - "&6🥇 &e1er: &f%decathlon_rankof_1_global% &7(&a%decathlon_scoreof_1_global%&7)"
      - "&7🥈 &e2ème: &f%decathlon_rankof_2_global% &7(&a%decathlon_scoreof_2_global%&7)"
      - "&c🥉 &e3ème: &f%decathlon_rankof_3_global% &7(&a%decathlon_scoreof_3_global%&7)"
      - "&8&m━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
```

#### Exemple avec classement d'un jeu spécifique
```yaml
menu_items:
  game_2_ranking:
    material: EMERALD
    display_name: "&aClassement Jeu #2"
    lore:
      - "&7Jeu: &e%decathlon_game_2_name%"
      - "&7Statut: %decathlon_game_2_status%"
      - ""
      - "&6&lTop 3 du jeu:"
      - "&e1er: &f%decathlon_rankof_1_game_2% &7(&a%decathlon_scoreof_1_game_2%&7)"
      - "&e2ème: &f%decathlon_rankof_2_game_2% &7(&a%decathlon_scoreof_2_game_2%&7)"
      - "&e3ème: &f%decathlon_rankof_3_game_2% &7(&a%decathlon_scoreof_3_game_2%&7)"
```

#### Exemple pour un scoreboard (ScoreboardAPI)
```yaml
scoreboard:
  title: "&6&lDÉCATHLON GAHE"
  lines:
    - "&7Jeu actuel: &e%decathlon_active_game_name%"
    - "&7Votre rang: &6#%decathlon_player_rank%"
    - "&7Votre score: &a%decathlon_player_score%"
    - ""
    - "&6&lTOP 3:"
    - "&e1. &f%decathlon_rankof_1_global% &7(&a%decathlon_scoreof_1_global%&7)"
    - "&e2. &f%decathlon_rankof_2_global% &7(&a%decathlon_scoreof_2_global%&7)"
    - "&e3. &f%decathlon_rankof_3_global% &7(&a%decathlon_scoreof_3_global%&7)"
```

## 🌐 Interface Web

### Accès au site
Une fois le plugin démarré, accédez au site web via l'URL configurée dans `config.yml`.

### Fonctionnalités du site
- **Tableau de bord** : Vue d'ensemble des jeux et classements
- **Classement en temps réel** : Mise à jour automatique des scores
- **Historique des jeux** : Liste de tous les jeux joués
- **Statuts des jeux** : Indicateurs visuels des jeux en cours/terminés

### API Endpoints

```
GET /api/games          # Récupérer tous les états des jeux
GET /api/games/{id}      # Récupérer l'état d'un jeu spécifique
```

## 🏗️ Architecture

### Structure du projet

```
src/main/java/fr/mathis_bruel/endorah/decathlonGAHE/
├── commands/           # Gestion des commandes
│   ├── DecathlonCommand.java
│   ├── DecathlonTabCompleter.java
│   └── handlers/       # Gestionnaires de sous-commandes
├── expansions/         # Extensions PlaceholderAPI
│   └── DecathlonExpansion.java
├── listeners/          # Gestionnaires d'événements
│   ├── JumpGameListener.java
│   └── ListenerManager.java
├── manager/            # Gestionnaires principaux
│   ├── Games.java      # Énumération des jeux
│   ├── GamesManager.java
│   ├── GameHistoryEntry.java
│   ├── GameStatus.java
│   └── WebManager.java
└── Main.java          # Classe principale
```

### Classes principales

- **`Main`** : Classe principale du plugin
- **`GamesManager`** : Gestion des jeux et classements
- **`WebManager`** : Serveur web et API
- **`DecathlonExpansion`** : Extension PlaceholderAPI
- **`GameHistoryEntry`** : Modèle pour l'historique des jeux

## 🔧 Développement

### Compilation

```bash
# Cloner le projet
git clone <repository-url>
cd DecathlonGAHE

# Compiler avec Gradle
./gradlew build

# Le JAR sera généré dans build/libs/
```

### Dépendances

- **Paper API** : API Minecraft
- **PlaceholderAPI** : Système de placeholders
- **Plugin Jump** : Mini-jeu Jump (dépendance externe)

## 📝 Changelog

### Version 1.0-SNAPSHOT
- ✅ Système de gestion des jeux complet
- ✅ Interface web intégrée
- ✅ Support PlaceholderAPI
- ✅ Système de classement automatique
- ✅ Historique des jeux
- ✅ API REST

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à :
1. Fork le projet
2. Créer une branche pour votre fonctionnalité
3. Commiter vos changements
4. Pousser vers la branche
5. Ouvrir une Pull Request

## 📄 Licence

Ce projet est sous licence [MIT](LICENSE).

## 👨‍💻 Auteur

**Mathis Bruel** - Développeur principal
- Pour **Endorah** - Serveur Minecraft

## 🆘 Support

Pour obtenir de l'aide :
- Ouvrez une issue sur GitHub
- Contactez l'auteur sur Discord
- Consultez la documentation PlaceholderAPI

## 🔮 Roadmap

- [ ] Support de nouveaux mini-jeux
- [ ] Interface d'administration web
- [ ] Système de récompenses
- [ ] Intégration avec d'autres plugins
- [ ] Mode multijoueur avancé
- [ ] Statistiques détaillées

---

**DecathlonGAHE** - Organisez des événements épiques sur votre serveur Minecraft ! 🏆
