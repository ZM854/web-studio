import argparse
import json
import sys
from pathlib import Path

from brief import validate_brief
from estimate import estimate_effort


def main():
    parser = argparse.ArgumentParser(
        description="Проверка брифа и предварительная оценка трудоёмкости заказа."
    )
    parser.add_argument("file", type=Path, help="Путь к JSON-файлу заказа")
    args = parser.parse_args()

    try:
        with args.file.open(encoding="utf-8-sig") as file:
            order = json.load(file)
    except OSError as error:
        print(f"Не удалось прочитать файл: {error}", file=sys.stderr)
        return 2
    except UnicodeDecodeError:
        print("Файл должен быть в кодировке UTF-8.", file=sys.stderr)
        return 2
    except json.JSONDecodeError as error:
        print(f"Ошибка JSON: строка {error.lineno}, столбец {error.colno}.", file=sys.stderr)
        return 2

    if not isinstance(order, dict):
        print("Заказ должен быть JSON-объектом.", file=sys.stderr)
        return 2

    issues = validate_brief(order.get("customer"), order.get("brief"))
    if issues:
        for issue in issues:
            print(issue, file=sys.stderr)
        return 1

    try:
        result = estimate_effort(order.get("catalog"), order.get("work_items"))
    except ValueError as error:
        print(error, file=sys.stderr)
        return 1

    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
