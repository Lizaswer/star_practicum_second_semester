export const speakersData = [
  { 
    id: 1, 
    name: "Анна Воронцова", 
    city: "Новосибирск", 
    nps: 9.7,
    topics: ["Data Science", "AI/ML"], 
    externalTalks: 4, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 2, 
    name: "Дмитрий Кузнецов", 
    city: "Екатеринбург", 
    nps: 9.5,
    topics: ["Backend", "Architecture"], 
    externalTalks: 3, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 3, 
    name: "Елена Соколова", 
    city: "Москва", 
    nps: 9.8,
    topics: ["Mobile", "Kotlin"], 
    externalTalks: 7, 
    potential: true, 
    regionMoscow: true 
  },
  { 
    id: 4, 
    name: "Игорь Морозов", 
    city: "Санкт-Петербург", 
    nps: 8.5,
    topics: ["DevOps", "Cloud"], 
    externalTalks: 3, 
    potential: false, 
    regionMoscow: false 
  },
  { 
    id: 5, 
    name: "Татьяна Лебедева", 
    city: "Казань", 
    nps: 9.6,
    topics: ["Data Science", "Analytics"], 
    externalTalks: 5, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 6, 
    name: "Сергей Павлов", 
    city: "Москва", 
    nps: 9.2,
    topics: ["AI/ML", "Computer Vision"], 
    externalTalks: 6, 
    potential: true, 
    regionMoscow: true 
  },
  { 
    id: 7, 
    name: "Ольга Романова", 
    city: "Самара", 
    nps: 9.4,
    topics: ["Backend", "Java"], 
    externalTalks: 2, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 8, 
    name: "Максим Гришин", 
    city: "Москва", 
    nps: 8.5,
    topics: ["Frontend"], 
    externalTalks: 1, 
    potential: false, 
    regionMoscow: true 
  },
  { 
    id: 9, 
    name: "Наталья Климова", 
    city: "Новосибирск", 
    nps: 9.4,
    topics: ["Data Science", "ML Engineering"], 
    externalTalks: 3, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 10, 
    name: "Алексей Белов", 
    city: "Екатеринбург", 
    nps: 9.3,
    topics: ["AI/ML", "Recommend Systems"], 
    externalTalks: 4, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 11, 
    name: "Марина Волкова", 
    city: "Санкт-Петербург", 
    nps: 9.6,
    topics: ["Data Science", "Python"], 
    externalTalks: 5, 
    potential: true, 
    regionMoscow: false 
  },
  { 
    id: 12, 
    name: "Константин Новиков", 
    city: "Москва", 
    nps: 8.7,
    topics: ["Backend", "Go"], 
    externalTalks: 2, 
    potential: false, 
    regionMoscow: true 
  }
];

export const candidatesConfig = [
  { id: 1, name: "Анна Воронцова", priority: "high", reason: "Высокий NPS, активность" },
  { id: 2, name: "Дмитрий Кузнецов", priority: "medium", reason: "Экспертиза в архитектуре" },
  { id: 3, name: "Елена Соколова", priority: "high", reason: "Лидер по NPS и выступлениям" },
  { id: 5, name: "Татьяна Лебедева", priority: "high", reason: "Аналитика, регион Казань" },
  { id: 6, name: "Сергей Павлов", priority: "medium", reason: "AI/ML эксперт" },
  { id: 7, name: "Ольга Романова", priority: "medium", reason: "Backend, регион Самара" },
  { id: 9, name: "Наталья Климова", priority: "medium", reason: "ML Engineering" },
  { id: 10, name: "Алексей Белов", priority: "medium", reason: "Рекомендательные системы" },
  { id: 11, name: "Марина Волкова", priority: "high", reason: "Data Science, Python" }
];


export const getHighPotential = () => speakersData.filter(s => s.potential === true);


export const getCandidates = () => {
  return speakersData.filter(speaker => 
    candidatesConfig.some(candidate => candidate.id === speaker.id)
  );
};

// Получить кандидатов с приоритетами
export const getCandidatesWithPriority = () => {
  return speakersData
    .filter(speaker => candidatesConfig.some(c => c.id === speaker.id))
    .map(speaker => ({
      ...speaker,
      priority: candidatesConfig.find(c => c.id === speaker.id)?.priority,
      promotionReason: candidatesConfig.find(c => c.id === speaker.id)?.reason
    }))
    .sort((a, b) => {
      const priorityOrder = { high: 1, medium: 2, low: 3 };
      return priorityOrder[a.priority] - priorityOrder[b.priority];
    });
};

export const getMoscowSpeakers = () => speakersData.filter(s => s.regionMoscow === true);
export const getByCity = (city) => speakersData.filter(s => s.city === city);

export const getExternalSpeakers = () => {
  return speakersData.filter(speaker => 
    !candidatesConfig.some(candidate => candidate.id === speaker.id)
  );
};


export const getTopSpeakersByNPS = (limit = 5) => {
  return [...speakersData]
    .sort((a, b) => b.nps - a.nps)
    .slice(0, limit);
};


export const getRegionActivity = () => {
  return speakersData.reduce((acc, speaker) => {
    acc[speaker.city] = (acc[speaker.city] || 0) + speaker.externalTalks;
    return acc;
  }, {});
};


export const getSpeakersStats = () => {
  const candidates = getCandidates();
  const external = getExternalSpeakers();
  
  return {
    total: speakersData.length,
    candidates: candidates.length,
    external: external.length,
    highPriorityCandidates: candidatesConfig.filter(c => c.priority === 'high').length,
    avgNps: (speakersData.reduce((sum, s) => sum + s.nps, 0) / speakersData.length).toFixed(1),
    cities: [...new Set(speakersData.map(s => s.city))].length,
    totalTalks: speakersData.reduce((sum, s) => sum + s.externalTalks, 0),
    moscowSpeakers: getMoscowSpeakers().length
  };
};