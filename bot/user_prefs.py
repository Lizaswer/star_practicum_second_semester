"""
Хранилище ручного выбора языка пользователем.
Живёт в памяти процесса — сбрасывается при перезапуске бота.
Когда backend будет готов, можно перенести в профиль пользователя на сервере,
чтобы выбор сохранялся постоянно, а не только на время работы этого процесса.
"""

_LANG_OVERRIDES: dict[int, str] = {}


def set_lang_override(user_id: int, lang: str) -> None:
    _LANG_OVERRIDES[user_id] = lang


def get_lang_override(user_id: int) -> str | None:
    return _LANG_OVERRIDES.get(user_id)


def clear_lang_override(user_id: int) -> None:
    _LANG_OVERRIDES.pop(user_id, None)