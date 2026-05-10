# AI Service

Flask microservice for the Regulatory Fine Estimator. It exposes:

- `POST /describe`
- `POST /recommend`
- `POST /generate-report`
- `GET /health`

Set `GROQ_API_KEY` to use Groq. If no key is configured or Groq fails, the service returns deterministic fallback JSON with `is_fallback: true`.

Run locally:

```bash
pip install -r requirements.txt
flask --app app run --port 5000
```
