from datetime import datetime, timezone


def describe_fallback(p):
    risk = int(p.get("risk_score", 50))
    band = "critical" if risk >= 80 else "high" if risk >= 60 else "moderate" if risk >= 35 else "low"
    exposure_min = p.get("estimated_fine_min")
    exposure_max = p.get("estimated_fine_max")
    repeat_text = "repeat-offense history materially increases regulator scrutiny" if p.get("repeat_offense") else "no repeat-offense flag lowers aggravating exposure"
    cooperation_text = {
        "HIGH": "strong cooperation should support mitigation credit",
        "MODERATE": "moderate cooperation leaves room for stronger regulator engagement",
        "LOW": "low cooperation may increase penalty and remediation pressure",
    }.get(p.get("cooperation_level"), "cooperation level needs confirmation")
    return {
        "is_fallback": True,
        "generated_at": _now(),
        "risk_band": band,
        "confidence": "medium",
        "description": (
            f"{p.get('company_name')} has a {band} enforcement exposure under {p.get('regulation')} "
            f"in {p.get('jurisdiction')} linked to {p.get('violation_type')}. The current estimated penalty "
            f"range is {exposure_min} to {exposure_max}, with a risk score of {risk}."
        ),
        "regulatory_context": (
            f"The case combines {p.get('severity')} severity, {p.get('affected_records')} affected records, "
            f"{repeat_text}, and {cooperation_text}."
        ),
        "key_factors": [
            f"Severity classified as {p.get('severity')}",
            f"{p.get('affected_records')} records affected",
            "Repeat offense" if p.get("repeat_offense") else "No repeat offense flagged",
            f"Cooperation level: {p.get('cooperation_level')}",
        ],
        "fine_range": {
            "minimum": exposure_min,
            "maximum": exposure_max,
            "currency": "USD",
        },
    }


def recommend_fallback(p):
    urgent = p.get("severity") in {"HIGH", "CRITICAL"} or int(p.get("risk_score", 0)) >= 65
    return {
        "is_fallback": True,
        "generated_at": _now(),
        "recommendations": [
            {
                "action_type": "containment",
                "description": "Freeze risky processing paths, preserve evidence, and assign an accountable incident owner.",
                "priority": "HIGH",
                "owner": "Legal and Compliance",
                "target_days": 2 if urgent else 5,
            },
            {
                "action_type": "regulatory_response",
                "description": "Prepare a regulator-ready chronology, impact assessment, and remediation plan.",
                "priority": "HIGH" if p.get("severity") in {"HIGH", "CRITICAL"} else "MEDIUM",
                "owner": "Regulatory Affairs",
                "target_days": 5 if urgent else 10,
            },
            {
                "action_type": "control_improvement",
                "description": "Update access controls, monitoring, and staff training mapped to the violated obligation.",
                "priority": "MEDIUM",
                "owner": "Security and Operations",
                "target_days": 14,
            },
        ],
        "escalation": "Escalate to executive risk committee" if urgent else "Track through standard compliance governance",
    }


def report_fallback(p):
    description = describe_fallback(p)
    recommendations = recommend_fallback(p)
    return {
        "is_fallback": True,
        "generated_at": _now(),
        "title": f"Regulatory Fine Exposure Report: {p.get('company_name')}",
        "summary": description["description"],
        "overview": {
            "regulation": p.get("regulation"),
            "jurisdiction": p.get("jurisdiction"),
            "risk_score": p.get("risk_score"),
            "fine_range": [p.get("estimated_fine_min"), p.get("estimated_fine_max")],
        },
        "key_items": description["key_factors"],
        "recommendations": recommendations["recommendations"],
        "next_steps": [
            "Confirm affected-record count and revenue basis used in the estimate.",
            "Prepare evidence pack showing containment, notification, and remediation actions.",
            "Assign named owners and due dates for each mitigation action.",
        ],
        "executive_note": recommendations["escalation"],
    }


def _now():
    return datetime.now(timezone.utc).isoformat()
