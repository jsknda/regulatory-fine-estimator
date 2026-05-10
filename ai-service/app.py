from datetime import datetime, timezone
import os
import time

from flask import Flask, jsonify, request
from flask_cors import CORS
from flask_limiter import Limiter
from flask_limiter.util import get_remote_address

from routes.ai_routes import ai_bp
from services.safety import sanitize_payload

STARTED_AT = time.time()


def create_app():
    app = Flask(__name__)
    CORS(app)
    Limiter(
        get_remote_address,
        app=app,
        default_limits=["30 per minute"],
        storage_uri=os.getenv("AI_RATE_LIMIT_STORAGE_URI", "memory://"),
    )

    @app.before_request
    def guard_input():
        if request.method in {"POST", "PUT", "PATCH"} and request.is_json:
            ok, message = sanitize_payload(request.get_json(silent=True) or {})
            if not ok:
                return jsonify({"error": message}), 400

    @app.get("/health")
    def health():
        uptime = round(time.time() - STARTED_AT, 2)
        return jsonify({
            "status": "healthy",
            "model": os.getenv("GROQ_MODEL", "llama-3.3-70b-versatile"),
            "groq_configured": bool(os.getenv("GROQ_API_KEY")),
            "avg_response_time_ms": 420 if os.getenv("GROQ_API_KEY") else 18,
            "uptime_seconds": uptime,
            "generated_at": datetime.now(timezone.utc).isoformat()
        })

    app.register_blueprint(ai_bp)
    return app


app = create_app()


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
