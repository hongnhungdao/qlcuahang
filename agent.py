import time
import drug_tools  # noqa: F401
import httpx
from google import genai
from google.genai import types

from config import GEMINI_API_KEY, MODEL_ID
from tools import TOOLS_LIST, FUNCTION_MAP_LIST
from prompt import get_system_prompt

def _truncate(s: str, max_len: int = 200) -> str:
    s = (s or "").strip()
    return s if len(s) <= max_len else s[: max_len - 3] + "..."

def _grounding_trace(candidate) -> str | None:
    gm = getattr(candidate, "grounding_metadata", None)
    if not gm: return None
    chunks = getattr(gm, "grounding_chunks", None) or []
    urls = [
        str(getattr(ch.web, "uri", None) or getattr(ch.web, "title", None))
        for ch in chunks[:6] if getattr(ch, "web", None)
    ]
    if urls:
        return "Nguồn tham khảo: " + _truncate(" | ".join(urls), 180)
    return None

class PharmacyAI:
    def __init__(self):
        if not GEMINI_API_KEY:
            raise ValueError("Thiếu GEMINI_API_KEY trong .env")
        self.client = genai.Client(api_key=GEMINI_API_KEY)
        self.model_id = MODEL_ID
        self.system_prompt = get_system_prompt()
        self.history_messages = []

        self._fn_tools = [
            types.Tool(
                function_declarations=[
                    {k: v for k, v in t["function"].items() if k != "returns"}
                    for t in TOOLS_LIST
                ]
            )
        ]
        self._search_tools = [types.Tool(google_search=types.GoogleSearch())]

    def _generate_with_retry(self, **kwargs):
        for i in range(2):
            try:
                return self.client.models.generate_content(**kwargs)
            except Exception as e:
                err_str = str(e).lower()
                if "503" in err_str or "unavailable" in err_str or "quota" in err_str:
                    time.sleep(1)
                    continue
                raise

    def generate(self, user_query: str, image_bytes: bytes | None = None) -> str:
        final = ""
        for event in self.generate_events(user_query, image_bytes=image_bytes):
            if event.get("type") == "text":
                final += event.get("content") or ""
        return final

    def generate_events(self, user_query: str, image_bytes: bytes | None = None):
        parts = [types.Part.from_text(text=user_query)]
        if image_bytes:
            parts.append(types.Part.from_bytes(data=image_bytes, mime_type="image/jpeg"))
            
        contents = self._build_contents(parts)
        
        try:
            # Lấy câu trả lời cuối cùng và LƯU LẠI VÀO LỊCH SỬ
            final_text = yield from self._smart_routing_flow(contents, parts)
            if final_text:
                self._append_history(user_query, final_text)
        except Exception as e:
            yield {"type": "text", "content": f"Lỗi Server Python: {str(e)}"}

    def _smart_routing_flow(self, contents: list, original_parts: list):
        try:
            resp = self._generate_with_retry(
                model=self.model_id,
                contents=contents,
                config=types.GenerateContentConfig(
                    tools=self._fn_tools,
                    system_instruction=self.system_prompt,
                    temperature=0.1
                ),
            )
        except Exception as e:
            msg = f"Lỗi gọi AI: {str(e)}"
            yield {"type": "text", "content": msg}
            return msg

        cands = getattr(resp, "candidates", None) or []
        if not cands or cands[0].content is None:
            ans = yield from self._force_google_search(original_parts)
            return ans

        cand = cands[0]
        content = cand.content
        
        tool_call, final_text = None, ""
        for p in (getattr(content, "parts", None) or []):
            if getattr(p, "function_call", None):
                tool_call = p.function_call
            if getattr(p, "text", None):
                final_text += p.text or ""

        if tool_call:
            fn_name, fn_args = tool_call.name, tool_call.args
            try:
                result = FUNCTION_MAP_LIST[fn_name](**fn_args) if fn_name in FUNCTION_MAP_LIST else "[]"
            except Exception as e:
                result = f"Error: {str(e)}"

            if not result or str(result).strip() in ["[]", "None", "Error"]:
                ans = yield from self._force_google_search(original_parts)
                return ans
            
            contents.append(content)
            contents.append(types.Content(role="tool", parts=[types.Part.from_function_response(name=fn_name, response={"result": result})]))
            
            try:
                final_resp = self._generate_with_retry(
                    model=self.model_id,
                    contents=contents,
                    config=types.GenerateContentConfig(tools=self._fn_tools, temperature=0.1)
                )
                f_cand = getattr(final_resp, "candidates", [None])[0]
                if f_cand and f_cand.content:
                    ans = "".join(p.text for p in f_cand.content.parts if getattr(p, "text", None))
                    yield {"type": "text", "content": ans}
                    return ans
            except Exception:
                pass

        if final_text.strip():
            lower_text = final_text.lower()
            if any(kw in lower_text for kw in ["không có", "không kinh doanh", "tên thuốc", "couldn't", "sorry", "tài liệu"]):
                ans = yield from self._force_google_search(original_parts)
                return ans
                
            yield {"type": "text", "content": final_text}
            return final_text

        ans = yield from self._force_google_search(original_parts)
        return ans

    def _force_google_search(self, original_parts):
        try:
            yield {"type": "tool", "content": "Đang tra cứu chuyên sâu trên Internet..."}
            
            search_contents = self._build_contents(original_parts)
            
            # Lệnh gắt: Ép trả lời thẳng vào trọng tâm, không lan man
            prompt = "\n\n[LỆNH TỐI CAO]: Dùng Google Search trả lời. Khách hỏi gì trả lời ĐÚNG cái đó, siêu ngắn gọn. NẾU KHÔNG TÌM THẤY thì nói rõ. KHÔNG liệt kê linh tinh. KHÔNG DÙNG TỪ 'tài liệu được cung cấp'. Trả lời Tiếng Việt 100%."
            search_contents[-1].parts.append(types.Part.from_text(text=prompt))
            
            resp = self._generate_with_retry(
                model=self.model_id,
                contents=search_contents,
                config=types.GenerateContentConfig(
                    tools=self._search_tools, 
                    system_instruction="Bạn là Trợ lý Dược. Hãy trả lời cực kỳ ngắn gọn, đúng trọng tâm câu hỏi. KHÔNG lan man.",
                    temperature=0.3,
                    safety_settings=[
                        {"category": "HARM_CATEGORY_HATE_SPEECH", "threshold": "BLOCK_NONE"},
                        {"category": "HARM_CATEGORY_HARASSMENT", "threshold": "BLOCK_NONE"},
                        {"category": "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold": "BLOCK_NONE"},
                        {"category": "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold": "BLOCK_NONE"}
                    ]
                )
            )
            cand = resp.candidates[0]
            
            if cand.finish_reason == "SAFETY":
                msg = "Thông tin y khoa này bị hạn chế bởi bộ lọc an toàn. Vui lòng tham khảo ý kiến bác sĩ."
                yield {"type": "text", "content": msg}
                return msg

            trace = _grounding_trace(cand)
            if trace: yield {"type": "tool", "content": trace}
            
            ans = "".join(p.text for p in cand.content.parts if p.text)
            if ans and "tên thuốc" not in ans.lower():
                yield {"type": "text", "content": ans}
                return ans
                
            msg = "Rất xin lỗi, hiện tại tôi không thể tra cứu thêm thông tin. Bạn vui lòng gõ tên thuốc bằng chữ nhé."
            yield {"type": "text", "content": msg}
            return msg
            
        except Exception as e:
            msg = f"Lỗi khi tra cứu mạng (Python): {str(e)}"
            yield {"type": "text", "content": msg}
            return msg

    def _build_contents(self, latest_parts):
        out = []
        for m in self.history_messages:
            role = "user" if m["role"] == "user" else "model"
            out.append(types.Content(role=role, parts=[types.Part.from_text(text=m["content"])]))
        out.append(types.Content(role="user", parts=latest_parts))
        return out

    def _append_history(self, user_msg: str, model_msg: str):
        self.history_messages.append({"role": "user", "content": user_msg})
        self.history_messages.append({"role": "model", "content": model_msg})