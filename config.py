"""Env và cấu hình dùng chung."""
from dotenv import load_dotenv
import os

load_dotenv()

GEMINI_API_KEY = os.getenv("GEMINI_API_KEY")
MODEL_ID = "gemini-2.5-flash-lite"

# DB (dùng trong drug_tools)
DB = {
    "host": "localhost",
    "user": "root",
    "password": "",
    "database": "qlcuahang",
    "port": 3306
}
