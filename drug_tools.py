"""Tool gọi DB và RAG cho chatbot thuốc. Đăng ký vào TOOLS/FUNCTION_MAP qua @tool."""
from decimal import Decimal
import mysql.connector

from tools import tool, create_tool_response
from config import DB


def _guardrail_sql(sql: str) -> str:
    """Chỉ cho SELECT, một câu, tự thêm LIMIT 20."""
    raw = sql.strip()
    low = raw.lower()
    if not low.startswith("select"):
        raise ValueError("Only SELECT allowed")
    if ";" in raw.rstrip(";"):
        raise ValueError("Multiple statements not allowed")
    if "limit" not in low:
        return raw + " LIMIT 20"
    return raw


def _rows_to_json_safe(rows):
    """Decimal -> float để JSON serialize."""
    out = []
    for row in rows:
        out.append({k: float(v) if isinstance(v, Decimal) else v for k, v in row.items()})
    return out


@tool
def query_drug_database(sql_query: str):
    """
    Thực thi SQL SELECT trên DB nhà thuốc. Schema và quy tắc xem system prompt.

    Args:
        sql_query (str): Câu SELECT hợp lệ (chỉ đọc).
    Returns:
        dict: success, message, data.results hoặc data.error khi lỗi.
    """
    conn = cursor = None
    try:
        conn = mysql.connector.connect(**DB)
        cursor = conn.cursor(dictionary=True)
        cursor.execute(_guardrail_sql(sql_query))
        data = _rows_to_json_safe(cursor.fetchall())
        return create_tool_response(True, "Đã truy xuất database thành công", data={"results": data})
    except Exception as e:
        return create_tool_response(False, "Lỗi SQL", error=str(e))
    finally:
        if cursor:
            cursor.close()
        if conn:
            conn.close()


@tool
def rag_knowledge_base(query: str):
    """
    Tìm thông tin bổ sung từ tài liệu/RAG. Dùng khi DB không đủ.

    Args:
        query (str): Từ khóa tìm kiếm.
    """
    return create_tool_response(
        True,
        "Đã truy xuất tài liệu thành công",
        data={"info": "Tài liệu: " + query, "data": "Tính năng đang phát triển."},
    )
