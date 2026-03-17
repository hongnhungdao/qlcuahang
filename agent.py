"""Agent PharmacyAI: chat + ảnh + tool loop (Gemini)."""
import drug_tools  # noqa: F401 - đăng ký tools vào TOOLS_LIST / FUNCTION_MAP_LIST
from google import genai
from google.genai import types

from config import GEMINI_API_KEY, MODEL_ID
from tools import TOOLS_LIST, FUNCTION_MAP_LIST
from prompt import get_system_prompt


class PharmacyAI:
    def __init__(self):
        self.client = genai.Client(api_key=GEMINI_API_KEY)
        self.model_id = MODEL_ID
        self.system_prompt = get_system_prompt()
        self.history_messages = []

    def _generate_with_retry(self, **kwargs):
        """Wrapper để gọi Gemini API với cơ chế retry khi gặp lỗi (ví dụ 503)."""
        import time
        max_retries = 3
        delay = 2
        for i in range(max_retries):
            try:
                return self.client.models.generate_content(**kwargs)
            except Exception as e:
                err_str = str(e).lower()
                if "503" in err_str or "unavailable" in err_str or "quota" in err_str:
                    if i < max_retries - 1:
                        print(f"[Retry] API error: {e}. Retrying in {delay}s...")
                        time.sleep(delay)
                        delay *= 2  # Exponential backoff
                        continue
                raise e  # Re-raise if not handled or max retries reached

    def generate(self, user_query: str, image_bytes: bytes | None = None) -> str:
        """Trả về câu trả lời cuối cùng (string)."""
        final = ""
        for event in self.generate_events(user_query, image_bytes=image_bytes):
            if event.get("type") == "text":
                final = event.get("content") or ""
        return final

    def generate_events(self, user_query: str, image_bytes: bytes | None = None):
        """Stream event để UI hiển thị tiến trình (tool/text)."""
        parts = [types.Part(text=user_query)]
        if image_bytes:
            parts.append(types.Part(inline_data=types.Blob(mime_type="image/jpeg", data=image_bytes)))
        contents = self._build_contents(parts)

        tools_config = [
            types.Tool(
                function_declarations=[
                    {k: v for k, v in t["function"].items() if k != "returns"}
                    for t in TOOLS_LIST
                ]
            )
        ]

        while True:
            response = self._generate_with_retry(
                model=self.model_id,
                contents=contents,
                config=types.GenerateContentConfig(
                    tools=tools_config,
                    system_instruction=self.system_prompt,
                ),
            )
            candidates = getattr(response, "candidates", None) or []
            if not candidates or candidates[0].content is None:
                yield {"type": "text", "content": "Xin lỗi, không nhận được phản hồi từ mô hình."}
                return

            content = candidates[0].content
            response_parts = getattr(content, "parts", None)

            # STOP rỗng sau tool result -> gọi lại không tools để ép text
            if not response_parts:
                text = self._retry_no_tools(contents)
                if text:
                    self._append_history(user_query, text)
                    yield {"type": "text", "content": text}
                    return
                contents.append(content)
                contents.append(types.Content(role="user", parts=[types.Part(text="Hãy trả lời ngắn gọn dựa trên kết quả vừa nhận.")]))
                continue

            tool_call, final_text = None, ""
            for p in response_parts:
                if getattr(p, "function_call", None):
                    tool_call = p.function_call
                if getattr(p, "text", None):
                    final_text += (p.text or "")

            if tool_call:
                fn_name, fn_args = tool_call.name, tool_call.args
                print(f"[Tool] {fn_name}({fn_args})")
                result = FUNCTION_MAP_LIST[fn_name](**fn_args)
                print(f"[Result] {result}")
                
                # Format to truncate for frontend
                args_str = str(fn_args)
                res_str = str(result)
                if len(args_str) > 100: args_str = args_str[:97] + "..."
                if len(res_str) > 150: res_str = res_str[:147] + "..."
                
                yield {"type": "tool", "content": f"Gọi tool: {fn_name}({args_str})\nKết quả: {res_str}"}
                
                contents.append(content)
                contents.append(types.Content(role="tool", parts=[types.Part(function_response=types.FunctionResponse(name=fn_name, response=result))]))
                continue

            if final_text.strip():
                self._append_history(user_query, final_text)
                yield {"type": "text", "content": final_text}
                return

            contents.append(content)
            contents.append(types.Content(role="user", parts=[types.Part(text="Hãy tiếp tục trả lời cho người dùng.")]))
            continue

    def _retry_no_tools(self, contents) -> str | None:
        """Một lần generate không tools để ép model trả text."""
        r = self._generate_with_retry(
            model=self.model_id,
            contents=contents,
            config=types.GenerateContentConfig(system_instruction=self.system_prompt),
        )
        cands = getattr(r, "candidates", None) or []
        if not cands or not cands[0].content or not getattr(cands[0].content, "parts", None):
            return None
        return "".join(p.text or "" for p in cands[0].content.parts if getattr(p, "text", None)).strip() or None

    def _build_contents(self, latest_parts):
        """Lịch sử (user/model) + turn hiện tại (user + parts)."""
        out = []
        for m in self.history_messages:
            role = "user" if m["role"] == "user" else "model"
            out.append(types.Content(role=role, parts=[types.Part(text=m["content"])]))
        out.append(types.Content(role="user", parts=latest_parts))
        return out

    def _append_history(self, user_msg: str, model_msg: str):
        self.history_messages.append({"role": "user", "content": user_msg})
        self.history_messages.append({"role": "model", "content": model_msg})
