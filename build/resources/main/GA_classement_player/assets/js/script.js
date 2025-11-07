async function updatePodiumDisplay() {
    try {
        const response = await fetch('/api/ranking');
        const data = await response.json();

        const podiumContainer = document.querySelector('.podium-static');
        if (!podiumContainer) return;

        podiumContainer.innerHTML = '';

        const ranking = data.ranking;
        if (!ranking || Object.keys(ranking).length === 0) {
            return;
        }

        const positions = ['second', 'first', 'third'];
        const order = [2, 1, 3];

        order.forEach((pos) => {
            const playerData = ranking[pos];
            if (!playerData) return;

            const position = positions[order.indexOf(pos)];
            const podiumCol = createPodiumColumn(pos, playerData, position);
            podiumContainer.appendChild(podiumCol);
        });
    } catch (error) {
        console.error('Erreur lors de la récupération du classement:', error);
    }
}

function createPodiumColumn(rank, playerData, position) {
    const col = document.createElement('div');
    col.className = `podium-col ${position}`;

    const player = document.createElement('div');
    player.className = `podium-player ${position}`;

    const avatar = document.createElement('div');
    avatar.className = 'podium-avatar';

    const img = document.createElement('img');
    img.src = 'assets/img/persoMinecraft.png';
    img.alt = 'avatar';

    avatar.appendChild(img);
    player.appendChild(avatar);

    const stand = document.createElement('div');
    stand.className = `stand ${position}`;

    const label = document.createElement('div');
    label.className = 'stand-label';
    label.textContent = `TOP ${rank}`;

    const score = document.createElement('div');
    score.className = 'stand-score';
    score.textContent = `${playerData.name} - ${playerData.score} pts`;

    stand.appendChild(label);
    stand.appendChild(score);

    col.appendChild(player);
    col.appendChild(stand);

    return col;
}

async function updateGamesDisplay() {
    try {
        const response = await fetch('/api/games');
        const data = await response.json();

        const gamesList = document.querySelector('.main_jeu_list');
        if (!gamesList) return;

        gamesList.innerHTML = '';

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
            img.src = 'assets/img/Tete_Skin.png';
            img.alt = 'joueur';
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

function truncatePlayerNames() {
    const scoreElements = document.querySelectorAll('.stand-score');
    scoreElements.forEach(element => {
        const text = element.textContent.trim();
        const match = text.match(/^(.+?)\s*-\s*(\d+)\s*pts$/);
        if (match) {
            let playerName = match[1].trim();
            const score = match[2];
            if (playerName.length > 10) {
                playerName = playerName.substring(0, 10) + '...';
            }
            element.textContent = `${playerName} - ${score} pts`;
        }
    });
}

function forceGifReload() {
    const banner = document.querySelector('.banner');
    if (banner) {
        const timestamp = Date.now();
        const gifUrl = `assets/img/animation/anime_ink.gif?t=${timestamp}`;
        banner.style.webkitMaskImage = `url("${gifUrl}")`;
        banner.style.maskImage = `url("${gifUrl}")`;
    }
}

document.addEventListener('DOMContentLoaded', () => {
    forceGifReload();
    updatePodiumDisplay();
    updateGamesDisplay();
    truncatePlayerNames();
    setInterval(() => {
        updatePodiumDisplay();
        updateGamesDisplay();
        truncatePlayerNames();
    }, 5000);
});




// cryptage
function corruptText(text) {
    const chars = '█▓▒░▄▀▌▒▓█░▒▓▄▀▌█▓▒░▓▒░▄▀▌▒▓█░▒▓▄▀▌!@#$%^&*()_+-=[]{}|;:,.<>?~`0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ';
    return text.split('').map((char, i) => {
        if (char === ' ') return ' ';
        return chars[Math.floor(Math.random() * chars.length)];
    }).join('');
}

function applyCorruption(element) {
    const textNodes = [];
    
    function findTextNodes(node) {
        if (node.nodeType === 3 && node.textContent.trim()) {
            textNodes.push(node);
        } else {
            for (let child of node.childNodes) {
                findTextNodes(child);
            }
        }
    }
    
    findTextNodes(element);
    
    textNodes.forEach(node => {
        const originalText = node.textContent;
        node.textContent = corruptText(originalText);
    });
}

document.addEventListener('DOMContentLoaded', () => {
    const corruptedItems = document.querySelectorAll('.main_jeu_item.corrupted');
    corruptedItems.forEach(item => {
        applyCorruption(item);
    });
});