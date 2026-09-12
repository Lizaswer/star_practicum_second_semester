def _normalize_key(match: dict) -> tuple:
    """
    Ключ дедупликации: ФИО (нормализовано) + мероприятие (нормализовано).
    Дату не включаем в ключ, т.к. у части источников (Habr, YouTube без даты
    мероприятия) event_date всегда None — строгое совпадение по дате
    исключило бы дедупликацию именно в тех случаях, где она нужнее всего.
    """
    name = match["full_name_hint"].strip().lower()
    # заголовок мероприятия/статьи может отличаться в деталях (например,
    # "Доклад на HighLoad++ (Компания)" vs просто "HighLoad++") —
    # берём первые несколько слов как приближённый ключ, а не точное совпадение
    title_key = " ".join(match["title"].strip().lower().split()[:4])
    return (name, title_key)


def deduplicate_matches(matches: list[dict]) -> list[dict]:
    """
    Объединяет совпадения из разных источников, относящиеся к одному
    и тому же спикеру и мероприятию. Если дубликаты найдены — оставляем
    первое вхождение, но собираем все source_url в дополнительное поле
    для наглядности при верификации.
    """
    seen: dict[tuple, dict] = {}
    result = []

    for match in matches:
        key = _normalize_key(match)

        if key not in seen:
            merged = dict(match)
            merged["also_found_at"] = []
            seen[key] = merged
            result.append(merged)
        else:
            # уже видели такую запись — не создаём дубль, но сохраняем
            # ссылку на второй источник, это полезно DevRel при верификации
            seen[key]["also_found_at"].append(match["source_url"])

    return result