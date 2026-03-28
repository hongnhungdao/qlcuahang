"""Backend đơn giản: POST /chat nhận message (+ ảnh base64), trả reply."""
import base64
import re

import config  # load_dotenv
from flask import Flask, request, jsonify
from flask_cors import CORS

from agent import PharmacyAI

app = Flask(__name__)
CORS(app)

# Một bot dùng chung (giữ lịch sử theo session nếu cần sau)
bot = PharmacyAI()


def _decode_image(b64: str) -> bytes | None:
    """Chấp nhận base64 data URL (data:image/...;base64,...) hoặc raw base64."""
    if not b64 or not isinstance(b64, str):
        return None
    s = b64.strip()
    m = re.match(r"^data:image/[^;]+;base64,(.+)$", s, re.I | re.DOTALL)
    if m:
        s = m.group(1)
    try:
        return base64.b64decode(s)
    except Exception:
        return None


@app.route("/chat", methods=["POST"])
def chat():
    """
    Body JSON: { "message": str, "image": str | null }.
    image: base64 hoặc data URL (data:image/...;base64,...).
    Trả về: { "reply": str } hoặc 4xx/5xx + JSON error.
    """
    try:
        body = request.get_json(silent=True) or {}
        message = (body.get("message") or "").strip()
        image_bytes = _decode_image(body.get("image"))
        
        if not message and not image_bytes:
            return jsonify({"error": "message hoặc image là bắt buộc"}), 400

        def event_stream():
            try:
                import json
                for event in bot.generate_events(message, image_bytes=image_bytes):
                    yield f"data: {json.dumps(event)}\n\n"
            except Exception as e:
                import json
                yield f"data: {json.dumps({'type': 'error', 'content': str(e)})}\n\n"

        from flask import Response
        return Response(event_stream(), mimetype="text/event-stream")
    except Exception as e:
        return jsonify({"error": str(e)}), 500


@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ok"})


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
