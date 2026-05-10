from flask import Blueprint, jsonify, request

from services.fallback import describe_fallback, recommend_fallback, report_fallback
from services.groq_client import GroqClient

ai_bp = Blueprint("ai", __name__)
client = GroqClient()


@ai_bp.post("/describe")
def describe():
    payload = request.get_json()
    fallback = describe_fallback(payload)
    result = client.structured_completion("describe.txt", payload, fallback)
    return jsonify(result)


@ai_bp.post("/recommend")
def recommend():
    payload = request.get_json()
    fallback = recommend_fallback(payload)
    result = client.structured_completion("recommend.txt", payload, fallback)
    return jsonify(result)


@ai_bp.post("/generate-report")
def generate_report():
    payload = request.get_json()
    fallback = report_fallback(payload)
    result = client.structured_completion("report.txt", payload, fallback)
    return jsonify(result)

