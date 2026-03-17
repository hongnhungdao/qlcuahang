"""Decorator @tool đăng ký hàm vào TOOLS/FUNCTION_MAP, parse docstring Google style."""
import inspect
from typing import get_type_hints
import docstring_parser

TOOLS = []
FUNCTION_MAP = {}


def create_tool_response(success: bool, message: str, data: dict = None, error: str = None) -> dict:
    """Chuẩn hóa response tool: success, message, optional data/error."""
    response = {
        "success": success,
        "message": message
    }
    
    if data is not None:
        response["data"] = data
        
    if error is not None:
        response["error"] = error
        
    return response

def tool(func):
    """Đăng ký hàm làm tool: parse docstring (Args/Returns) -> schema JSON."""
    doc = docstring_parser.parse(func.__doc__ or "")
    # build schema from signature
    sig = inspect.signature(func)
    hints = get_type_hints(func)
    properties = {}
    required = []
    for param in doc.params:
        # get type annotation
        ann = hints.get(param.arg_name, str)
        # simple Python type -> JSON type mapping
        t = "string"
        if ann in (int, float, bool):
            t = "number" if ann in (int, float) else "boolean"
        properties[param.arg_name] = {
            "type": t,
            "description": param.description
        }
        required.append(param.arg_name)

    # return description
    return_desc = doc.returns.description if doc.returns else ""

    schema = {
        "type": "object",
        "properties": properties,
        "required": required
    }

    # register tool
    TOOLS.append({
        "type": "function",
        "function": {
            "name": func.__name__,
            # Dùng cả short_description + long_description để model thấy đủ context (schema, ví dụ...)
            "description": (
                ((doc.short_description or "") + "\n" + (doc.long_description or "")).strip()
            ),
            "parameters": schema,
            "returns": {"description": return_desc}
        }
    })
    FUNCTION_MAP[func.__name__] = func
    return func

def format_tools_for_prompt(tools_list=None):
    """Format danh sách tools thành chuỗi cho prompt. Mặc định dùng TOOLS."""
    if tools_list is None:
        tools_list = TOOLS
        
    if not tools_list:
        return ""
    
    prompt = "\n## Available Tools\n"
    prompt += "You have access to the following tools. To use a tool, respond with a JSON object containing 'tool_calls' array:\n\n"
    
    for idx, tool in enumerate(tools_list):
        func_info = tool.get("function", {})
        name = func_info.get("name", "")
        description = func_info.get("description", "")
        parameters = func_info.get("parameters", {})
        
        prompt += f"{idx+1}.\nName: {name}\n"
        prompt += f"Description: {description}\n"
        
        # Format parameters
        if parameters.get("properties"):
            prompt += "Parameters:\n"
            for param_name, param_info in parameters["properties"].items():
                param_type = param_info.get("type", "string")
                param_desc = param_info.get("description", "")
                required = param_name in parameters.get("required", [])
                req_text = " (required)" if required else " (optional)"
                prompt += f"  - {param_name} ({param_type}){req_text}: {param_desc}\n"
        
    return prompt

# Export for compatibility
TOOLS_LIST = TOOLS
FUNCTION_MAP_LIST = FUNCTION_MAP