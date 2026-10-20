def clean_text(value):
    if isinstance(value, str):
        return value.strip()
    return ""


def build_catalog_index(catalog):
    if not isinstance(catalog, list) or not catalog:
        raise ValueError("Каталог работ должен быть непустым массивом")

    index = {}
    for number, entry in enumerate(catalog, start=1):
        if not isinstance(entry, dict):
            raise ValueError(f"Строка каталога {number}: ожидается объект")

        code = clean_text(entry.get("work_code"))
        name = clean_text(entry.get("name"))
        minutes = entry.get("minutes_per_unit")
        if not code or not name:
            raise ValueError(f"Строка каталога {number}: укажите код и название работы")
        if code in index:
            raise ValueError(f"Строка каталога {number}: повторный код работы «{code}»")
        if type(minutes) is not int or minutes <= 0:
            raise ValueError(f"Строка каталога {number}: норма должна быть положительным целым числом")

        index[code] = (name, minutes)

    return index


def estimate_effort(catalog, work_items):
    index = build_catalog_index(catalog)
    if not isinstance(work_items, list) or not work_items:
        raise ValueError("Позиции заказа должны быть непустым массивом")

    items = []
    total_minutes = 0
    for number, item in enumerate(work_items, start=1):
        if not isinstance(item, dict):
            raise ValueError(f"Позиция {number}: ожидается объект")

        code = clean_text(item.get("work_code"))
        quantity = item.get("quantity")
        if not code:
            raise ValueError(f"Позиция {number}: укажите код работы")
        if code not in index:
            raise ValueError(f"Позиция {number}: неизвестный код работы «{code}»")
        if type(quantity) is not int or quantity <= 0:
            raise ValueError(f"Позиция {number}: количество должно быть положительным целым числом")

        name, minutes = index[code]
        line_minutes = minutes * quantity
        items.append({
            "work_code": code,
            "name": name,
            "minutes_per_unit": minutes,
            "quantity": quantity,
            "line_minutes": line_minutes,
        })
        total_minutes += line_minutes

    return {"items": items, "total_minutes": total_minutes}
