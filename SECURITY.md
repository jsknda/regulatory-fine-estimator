# SECURITY.md

## Executive Summary

The Regulatory Fine Estimator protects regulatory case data using JWT authentication, server-side validation, prompt-injection screening, least-secret configuration, request rate limiting, and structured audit logging. The Groq API key is optional and must be supplied through environment variables only.

## Threats and Controls

| Threat | Control |
| --- | --- |
| Unauthenticated API access | Spring Security requires JWT on all business endpoints. |
| Prompt injection | Backend and Flask service reject common instruction-override patterns. |
| XSS or HTML input | Text input is sanitized and rendered as text in React. |
| Secret leakage | `.env` is ignored; config uses environment variables. |
| AI outage | Flask returns structured fallback responses instead of HTTP 500. |
| Excessive AI calls | Flask rate limits requests to 30 per minute per IP. |
| Data loss from deletes | Fine records use soft delete. |

## Verification Checklist

- Login required for `/api/fines/**`.
- Missing JWT returns `401`.
- Prompt injection strings return `400`.
- Groq errors return `{ "is_fallback": true }`.
- `.env` is not committed.
- PostgreSQL schema changes are managed by Flyway.

## Residual Risks

- This capstone uses demo-grade seeded users and local Docker credentials.
- Production deployment should add TLS, managed secrets, centralized logs, and a WAF.
- Email is configured but should be connected to a real SMTP provider only after secret management is in place.
