// Récupère et affiche les données des jeux depuis l'API
async function updateGamesDisplay() {
    try {
        const response = await fetch('/api/games');
        const data = await response.json();

        const gamesList = document.querySelector('.main_jeu_list');
        if (!gamesList) return;

        // Vider la liste existante
        gamesList.innerHTML = '';

        // Pour chaque jeu (1 à 10)
        for (let i = 1; i <= 10; i++) {
            const gameData = data.games[i];
            const gameItem = createGameElement(gameData);
            gamesList.appendChild(gameItem);
        }
    } catch (error) {
        console.error('Erreur lors de la récupération des données des jeux:', error);
    }
}

// Crée un élément HTML pour un jeu selon son état
function createGameElement(gameData) {
    const div = document.createElement('div');
    div.className = 'main_jeu_item';

    // Créer l'en-tête
    const header = document.createElement('div');
    header.className = 'main_jeu_item_header';

    const number = document.createElement('h3');
    number.className = 'main_jeu_item_header_number';
    number.textContent = gameData.gameNumber;
    header.appendChild(number);

    const title = document.createElement('h4');
    title.className = 'main_jeu_item_header_title';
    title.textContent = gameData.gameName;
    header.appendChild(title);

    div.appendChild(header);

    // Créer le corps selon le statut
    const body = document.createElement('div');
    body.className = 'main_jeu_item_body';

    if (gameData.status === 'unavailable') {
        body.classList.add('unavailable');
        body.textContent = 'Jeu non dévoilé';
    } else if (gameData.status === 'in-progress') {
        body.classList.add('in-progress');
        body.textContent = 'Jeu en cours !';
    } else if (gameData.status === 'finished') {
        // Créer un tableau avec le classement
        const table = document.createElement('table');

        // Ajouter une ligne pour chaque joueur
        for (const rankKey in gameData.rankings) {
            const rankData = gameData.rankings[rankKey];
            const row = document.createElement('tr');
            row.className = 'main_jeu_item_body_row';

            // Rang
            const tdRank = document.createElement('td');
            tdRank.textContent = rankKey;
            row.appendChild(tdRank);

            // Image
            const tdImg = document.createElement('td');
            const img = document.createElement('img');
            img.src = 'https://mc-heads.net/avatar/' + encodeURIComponent(rankData.name) + '/32';
            img.alt = 'joueur';
            img.onerror = function() {
                this.src = 'assets/img/Tete_Skin.png';
            };
            tdImg.appendChild(img);
            row.appendChild(tdImg);

            // Nom du joueur
            const tdName = document.createElement('td');
            tdName.textContent = rankData.name;
            row.appendChild(tdName);

            // Score
            const tdScore = document.createElement('td');
            tdScore.textContent = rankData.score + 'p';
            row.appendChild(tdScore);

            table.appendChild(row);
        }

        body.appendChild(table);
    }

    div.appendChild(body);
    return div;
}

// Mettre à jour la page au chargement
document.addEventListener('DOMContentLoaded', () => {
    updateGamesDisplay();
    setInterval(updateGamesDisplay, 1000);
});

