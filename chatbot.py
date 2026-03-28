"""Entry: test ảnh + vòng chat. Chạy: python chatbot.py"""
from io import BytesIO
from PIL import Image

import config  # load_dotenv khi import
from agent import PharmacyAI


def load_image_bytes(path: str) -> bytes | None:
    """Đọc ảnh bằng PIL, trả về JPEG bytes hoặc None."""
    try:
        with Image.open(path) as img:
            buf = BytesIO()
            img.convert("RGB").save(buf, format="JPEG")
            return buf.getvalue()
    except Exception as e:
        print(f"[WARN] Không đọc ảnh '{path}': {e}")
        return None


if __name__ == "__main__":
    bot = PharmacyAI()

    # Test với ảnh (gán path + câu hỏi)
    image_path = "D:\KLTN\KLTN\AC300.webp"
    text_query = "Thuốc gì đây? Cửa hàng có không?"
    img_bytes = load_image_bytes(image_path)
    for ev in bot.generate_events(text_query, image_bytes=img_bytes):
        if ev.get("type") == "tool":
            print(f"[Tool]: {ev.get('content')}")
        if ev.get("type") == "text":
            print(f"[Bot]: {ev.get('content')}")

    # Vòng chat text
    while True:
        user_input = input("Bạn: ").strip()
        if user_input.lower() in ("exit", "quit"):
            print("Kết thúc.")
            break
        print(f"[Bot]: {bot.generate(user_input)}")
