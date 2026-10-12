SITE_TYPES = ("landing", "corporate", "store")


def has_text(value):
    return isinstance(value, str) and bool(value.strip())


def validate_brief(customer, brief):
    issues = []

    if not isinstance(customer, dict):
        issues.append("customer: ожидается объект")
    elif not has_text(customer.get("contact")):
        issues.append("customer.contact: укажите контакт заказчика")

    if not isinstance(brief, dict):
        issues.append("brief: ожидается объект")
        return issues

    site_type = brief.get("site_type")
    if not isinstance(site_type, str) or site_type.strip() not in SITE_TYPES:
        issues.append("brief.site_type: укажите landing, corporate или store")

    if not has_text(brief.get("goal")):
        issues.append("brief.goal: укажите цель сайта")
    if not has_text(brief.get("audience")):
        issues.append("brief.audience: укажите целевую аудиторию")

    form_required = brief.get("form_required")
    if not isinstance(form_required, bool):
        issues.append("brief.form_required: укажите true или false")
    elif form_required and not has_text(brief.get("form_recipient")):
        issues.append("brief.form_recipient: укажите получателя заявок")

    return issues
