// ========== СОСТОЯНИЕ ФИЛЬТРОВ ==========
let ratingFilters = {
    npsHigh: false,
    topics: new Set(),
    notMoscow: false
};

// ========== ФУНКЦИЯ ОТРИСОВКИ КАРТОЧЕК ==========
function renderSpeakers(containerId, speakers, showPotentialBadge = false) {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    if (speakers.length === 0) {
        container.innerHTML = '<div class="empty-state">✨ Нет спикеров по заданным критериям</div>';
        return;
    }
    
    container.innerHTML = speakers.map(s => `
        <div class="speaker-card">
            <div class="card-header">
                <div class="speaker-name">${s.name}</div>
                <div class="nps-badge"><i class="fas fa-star"></i> NPS ${s.nps}</div>
            </div>
            <div class="speaker-meta">
                <span><i class="fas fa-map-marker-alt"></i> ${s.city}</span>
                <span><i class="fas fa-microphone-alt"></i> ${s.externalTalks} внешн. выступлений</span>
            </div>
            <div class="topics">
                ${s.topics.map(t => `<span class="topic-tag">${t}</span>`).join('')}
            </div>
            <div class="stat-row">
                <span>📊 Потенциал ${s.potential ? '🔥 высокий' : '⚡ средний'}</span>
                ${showPotentialBadge && s.potential ? '<span class="candidate-badge"><i class="fas fa-arrow-up"></i> Кандидат на продвижение</span>' : ''}
            </div>
        </div>
    `).join('');
}

// ========== ФИЛЬТРАЦИЯ ДЛЯ РЕЙТИНГА ==========
function getFilteredSpeakersForRating() {
    let filtered = [...speakersData];
    
    if (ratingFilters.npsHigh) {
        filtered = filtered.filter(s => s.nps >= 9.4);
    }
    
    if (ratingFilters.topics.size > 0) {
        filtered = filtered.filter(s => s.topics.some(topic => {
            const topicLower = topic.toLowerCase();
            if (ratingFilters.topics.has('ds') && topicLower.includes('data science')) return true;
            if (ratingFilters.topics.has('backend') && topicLower.includes('backend')) return true;
            if (ratingFilters.topics.has('mobile') && topicLower.includes('mobile')) return true;
            if (ratingFilters.topics.has('ai') && (topicLower.includes('ai') || topicLower.includes('ml'))) return true;
            return false;
        }));
    }
    
    if (ratingFilters.notMoscow) {
        filtered = filtered.filter(s => s.city !== "Москва");
    }
    
    return filtered.sort((a, b) => b.nps - a.nps);
}

function updateRatingTab() {
    const filtered = getFilteredSpeakersForRating();
    renderSpeakers('ratingSpeakersContainer', filtered, false);
}

// ========== ОБНОВЛЕНИЕ ВСЕХ ВКЛАДОК ==========
function updateAllTabs() {
    // Кандидаты на продвижение
    const candidates = speakersData.filter(s => s.potential === true);
    renderSpeakers('candidatesContainer', candidates, true);
    
    // Внешний след
    const externalSpeakers = speakersData.filter(s => s.externalTalks > 0);
    renderSpeakers('externalSpeakersList', externalSpeakers, false);
    
    // Тематический профиль
    document.getElementById('topicDsTotal').innerHTML = speakersData.filter(s => s.topics.some(t => t.includes('Data Science'))).length;
    document.getElementById('topicBackendTotal').innerHTML = speakersData.filter(s => s.topics.some(t => t.includes('Backend'))).length;
    document.getElementById('topicAiTotal').innerHTML = speakersData.filter(s => s.topics.some(t => t.includes('AI') || t.includes('ML'))).length;
    document.getElementById('topicMobileTotal').innerHTML = speakersData.filter(s => s.topics.some(t => t.includes('Mobile'))).length;
    renderSpeakers('topicsGrid', speakersData, false);
}

// ========== НАСТРОЙКА ФИЛЬТРОВ ==========
function setupFilters() {
    const chips = document.querySelectorAll('.chip-filter');
    
    chips.forEach(chip => {
        chip.addEventListener('click', function() {
            const filterType = this.getAttribute('data-filter-type');
            const filterValue = this.getAttribute('data-filter-value');
            
            if (filterType === 'nps') {
                ratingFilters.npsHigh = !ratingFilters.npsHigh;
            } else if (filterType === 'region') {
                ratingFilters.notMoscow = !ratingFilters.notMoscow;
            } else if (filterType === 'topic') {
                if (ratingFilters.topics.has(filterValue)) {
                    ratingFilters.topics.delete(filterValue);
                } else {
                    ratingFilters.topics.add(filterValue);
                }
            }
            
            // Обновляем стили кнопок
            chips.forEach(c => {
                const cType = c.getAttribute('data-filter-type');
                const cValue = c.getAttribute('data-filter-value');
                let isActive = false;
                
                if (cType === 'nps') isActive = ratingFilters.npsHigh;
                else if (cType === 'region') isActive = ratingFilters.notMoscow;
                else if (cType === 'topic') isActive = ratingFilters.topics.has(cValue);
                
                if (isActive) c.classList.add('active');
                else c.classList.remove('active');
            });
            
            updateRatingTab();
        });
    });
    
    const resetBtn = document.getElementById('resetFiltersBtn');
    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            ratingFilters = { npsHigh: false, topics: new Set(), notMoscow: false };
            const chips = document.querySelectorAll('.chip-filter');
            chips.forEach(c => c.classList.remove('active'));
            updateRatingTab();
        });
    }
}

// ========== ПЕРЕКЛЮЧЕНИЕ ВКЛАДОК ==========
function setupTabs() {
    const tabs = document.querySelectorAll('.tab-btn');
    
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const tabId = tab.getAttribute('data-tab');
            
            // Обновляем активные кнопки
            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            
            // Обновляем контент
            document.querySelectorAll('.tab-content').forEach(content => {
                content.classList.remove('active-tab');
            });
            document.getElementById(`${tabId}-tab`).classList.add('active-tab');
        });
    });
}

// ========== ИНИЦИАЛИЗАЦИЯ ==========
document.addEventListener('DOMContentLoaded', () => {
    updateRatingTab();
    updateAllTabs();
    setupFilters();
    setupTabs();
});