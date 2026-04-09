function setupProfileNavigation() {
    const navItems = document.querySelectorAll('.profile-nav .nav-item');
    const sections = document.querySelectorAll('.profile-section');
    
    navItems.forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const sectionId = item.getAttribute('data-section');
            navItems.forEach(nav => nav.classList.remove('active'));
            item.classList.add('active');
            sections.forEach(section => section.classList.remove('active-section'));
            document.getElementById(`section-${sectionId}`).classList.add('active-section');
        });
    });
}

function loadSpeakerEvents() {
    const eventsContainer = document.getElementById('eventsList');
    if (!eventsContainer) return;
    
    const events = [
        { title: "AI в банковской сфере", event: "TechConf 2026", date: "15.03.2026", status: "completed", nps: 9.8 },
        { title: "Data Science для бизнеса", event: "DataDays", date: "10.02.2026", status: "completed", nps: 9.5 },
        { title: "ML в production", event: "DevRel Meetup", date: "05.04.2026", status: "upcoming" }
    ];
    
    eventsContainer.innerHTML = events.map(e => `
        <div class="event-item">
            <div class="event-info">
                <h4>${e.title}</h4>
                <p>${e.event} • ${e.date}</p>
            </div>
            <span class="event-status ${e.status}">${e.status === 'completed' ? `NPS ${e.nps}` : 'Предстоит'}</span>
        </div>
    `).join('');
}

function loadSpeakerMedia() {
    const mediaContainer = document.getElementById('mediaList');
    if (!mediaContainer) return;
    
    const media = [
        { type: "video", title: "Как ИИ меняет банкинг", duration: "45 мин" },
        { type: "presentation", title: "ML в production", pages: "32 слайда" },
        { type: "podcast", title: "Карьерный путь инженера", duration: "30 мин" }
    ];
    
    mediaContainer.innerHTML = media.map(m => `
        <div class="media-item-card">
            <i class="fas fa-${m.type === 'video' ? 'video' : m.type === 'presentation' ? 'file-powerpoint' : 'headphones'}"></i>
            <div class="media-info">
                <h4>${m.title}</h4>
                <p>${m.duration || m.pages || ''}</p>
            </div>
        </div>
    `).join('');
}

function loadFeedback() {
    const feedbackContainer = document.getElementById('feedbackList');
    if (!feedbackContainer) return;
    
    const feedbacks = [
        { author: "Организатор конференции", nps: 10, text: "Отличное выступление! Очень ждём спикера на следующих мероприятиях." },
        { author: "Слушатель", nps: 9, text: "Очень познавательно, спасибо!" },
        { author: "Коллега", nps: 10, text: "Профессиональный подход, отличные слайды." }
    ];
    
    feedbackContainer.innerHTML = feedbacks.map(f => `
        <div class="feedback-item">
            <div class="feedback-header">
                <span class="feedback-author">${f.author}</span>
                <span class="feedback-nps">NPS ${f.nps}</span>
            </div>
            <div class="feedback-text">${f.text}</div>
        </div>
    `).join('');
}

function loadDevRelSpeakers() {
    const speakersContainer = document.getElementById('speakersList');
    if (!speakersContainer) return;
    
    const speakers = [
        { name: "Анна Воронцова", city: "Новосибирск", nps: 9.7, topics: "Data Science, AI/ML" },
        { name: "Дмитрий Кузнецов", city: "Екатеринбург", nps: 9.5, topics: "Backend, Architecture" },
        { name: "Елена Соколова", city: "Москва", nps: 9.8, topics: "Mobile, Kotlin" },
        { name: "Татьяна Лебедева", city: "Казань", nps: 9.6, topics: "Data Science, Analytics" }
    ];
    
    speakersContainer.innerHTML = speakers.map(s => `
        <div class="compact-card">
            <div class="compact-avatar">${s.name.charAt(0)}</div>
            <div class="compact-info">
                <h4>${s.name}</h4>
                <p>${s.city} • ${s.topics}</p>
            </div>
            <div class="compact-nps">NPS ${s.nps}</div>
        </div>
    `).join('');
}

function loadDevRelCandidates() {
    const candidatesContainer = document.getElementById('candidatesList');
    if (!candidatesContainer) return;
    
    const candidates = [
        { name: "Алексей Белов", city: "Екатеринбург", nps: 9.3, potential: 92, topics: "AI/ML" },
        { name: "Марина Волкова", city: "Санкт-Петербург", nps: 9.6, potential: 88, topics: "Data Science" }
    ];
    
    candidatesContainer.innerHTML = candidates.map(c => `
        <div class="compact-card">
            <div class="compact-avatar">${c.name.charAt(0)}</div>
            <div class="compact-info">
                <h4>${c.name}</h4>
                <p>${c.city} • ${c.topics}</p>
            </div>
            <div class="compact-nps">Потенциал ${c.potential}%</div>
        </div>
    `).join('');
}

function loadDevRelEvents() {
    const eventsContainer = document.getElementById('eventsList');
    if (!eventsContainer) return;
    
    const events = [
        { title: "DevRel Meetup", date: "25.03.2026", location: "Москва", status: "completed" },
        { title: "TechConf 2026", date: "15.04.2026", location: "Санкт-Петербург", status: "upcoming" },
        { title: "Data Science Day", date: "10.05.2026", location: "Новосибирск", status: "upcoming" }
    ];
    
    eventsContainer.innerHTML = events.map(e => `
        <div class="event-item">
            <div class="event-info">
                <h4>${e.title}</h4>
                <p>${e.location} • ${e.date}</p>
            </div>
            <span class="event-status ${e.status}">${e.status === 'completed' ? 'Завершено' : 'Предстоит'}</span>
        </div>
    `).join('');
}

function setupSpeakerSearch() {
    const searchInput = document.getElementById('speakerSearch');
    if (!searchInput) return;
    
    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase();
        const cards = document.querySelectorAll('#speakersList .compact-card');
        cards.forEach(card => {
            const name = card.querySelector('h4')?.textContent.toLowerCase() || '';
            card.style.display = name.includes(query) ? 'flex' : 'none';
        });
    });
}

function setupProfileSettings() {
    const form = document.getElementById('profileSettingsForm');
    if (!form) return;
    
    form.addEventListener('submit', (e) => {
        e.preventDefault();
        alert('Изменения сохранены!');
    });
}

window.loadSpeakerEvents = loadSpeakerEvents;
window.loadSpeakerMedia = loadSpeakerMedia;
window.loadFeedback = loadFeedback;
window.loadDevRelSpeakers = loadDevRelSpeakers;
window.loadDevRelCandidates = loadDevRelCandidates;
window.loadDevRelEvents = loadDevRelEvents;
window.setupProfileNavigation = setupProfileNavigation;
window.setupSpeakerSearch = setupSpeakerSearch;
window.setupProfileSettings = setupProfileSettings;