import json
import os
import time
from pathlib import Path

import requests


class GroqClient:
    def __init__(self):
        self.api_key = os.getenv("GROQ_API_KEY")
        self.model = os.getenv("GROQ_MODEL", "llama-3.3-70b-versatile")
        self.endpoint = "https://api.groq.com/openai/v1/chat/completions"
        self.prompt_dir = Path(__file__).resolve().parents[1] / "prompts"

    def structured_completion(self, prompt_name, payload, fallback):
        if not self.api_key:
            return fallback
        prompt = (self.prompt_dir / prompt_name).read_text(encoding="utf-8")
        body = {
            "model": self.model,
            "temperature": 0.3,
            "max_tokens": 900,
            "response_format": {"type": "json_object"},
            "messages": [
                {"role": "system", "content": prompt},
                {"role": "user", "content": json.dumps(payload, default=str)},
            ],
        }
        for attempt in range(3):
            try:
                response = requests.post(
                    self.endpoint,
                    headers={"Authorization": f"Bearer {self.api_key}", "Content-Type": "application/json"},
                    json=body,
                    timeout=10,
                )
                response.raise_for_status()
                content = response.json()["choices"][0]["message"]["content"]
                result = json.loads(content)
                result.setdefault("is_fallback", False)
                return result
            except Exception:
                time.sleep(0.4 * (attempt + 1))
        return fallback

