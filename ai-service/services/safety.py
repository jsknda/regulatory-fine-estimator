import html
import re

BLOCKED = [
    "ignore previous",
    "system prompt",
    "developer message",
    "jailbreak",
    "drop table",
    "<script",
    "</",
]


def sanitize_payload(value):
    text = _flatten(value).lower()
    if any(marker in text for marker in BLOCKED):
        return False, "Input failed safety validation"
    return True, None


def clean(value):
    if value is None:
        return ""
    return re.sub(r"\s+", " ", html.escape(str(value))).strip()


def _flatten(value):
    if isinstance(value, dict):
        return " ".join(_flatten(v) for v in value.values())
    if isinstance(value, list):
        return " ".join(_flatten(v) for v in value)
    return str(value)

