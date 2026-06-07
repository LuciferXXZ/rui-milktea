"""Rui Tea AI Service — FastAPI Application Entry Point

提供:
- GET  /api/ai/health           — 健康检查
- POST /api/ai/chat             — 多轮对话点单助手（带 Redis 记忆）
- POST /api/ai/recommend        — 天气联动饮品推荐
- GET  /api/ai/memory/{session_id}   — 获取会话记忆快照
- DELETE /api/ai/memory/{session_id} — 清除会话记忆
"""

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional

from agent.tea_agent import tea_agent
from tools.qweather import get_weather
from config import QWEATHER_API_KEY

# ---------------------------------------------------------------------------
# App
# ---------------------------------------------------------------------------
app = FastAPI(title="Rui Tea AI Service", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# ---------------------------------------------------------------------------
# Request / Response Models
# ---------------------------------------------------------------------------
class ChatRequest(BaseModel):
    session_id: str = "default"
    message: str


class ChatResponse(BaseModel):
    session_id: str
    reply: str
    memory_count: int


class RecommendRequest(BaseModel):
    weather: Optional[str] = None   # 手动传入天气描述
    city: Optional[str] = None      # 城市名，自动获取实时天气


# ---------------------------------------------------------------------------
# Routes
# ---------------------------------------------------------------------------
@app.get("/api/ai/health")
def health():
    return {"status": "ok", "service": "Rui Tea AI Service"}


@app.post("/api/ai/chat", response_model=ChatResponse)
def chat(request: ChatRequest):
    """Multi-turn chat with memory and auto weather detection."""
    if not request.message.strip():
        raise HTTPException(status_code=400, detail="消息不能为空")

    message = request.message
    # Auto-detect city weather queries and pre-fetch weather data
    cities = ["北京", "上海", "广州", "深圳", "杭州", "成都", "武汉", "南京", "重庆", "西安",
              "天津", "苏州", "长沙", "郑州", "东莞", "青岛", "沈阳", "宁波", "昆明", "大连"]
    weather_keywords = ["天气", "下雨", "晴天", "温度", "冷", "热", "降温", "刮风", "闷热"]
    for city in cities:
        if city in message and any(kw in message for kw in weather_keywords):
            weather_info = get_weather(QWEATHER_API_KEY, city)
            message = f"{message}\n\n[{city}实时天气]：{weather_info}"
            break

    result = tea_agent.chat(request.session_id, message)
    return ChatResponse(**result)


@app.post("/api/ai/recommend")
def recommend(request: RecommendRequest):
    """Weather-linked recommendation with real-time weather fetch."""
    city = request.city or "北京"

    if request.weather:
        weather_info = f"当前天气情况：{request.weather}。"
    else:
        weather_info = get_weather(QWEATHER_API_KEY, city)

    message = (
        f"以下是{city}的实时天气信息：\n{weather_info}\n\n"
        f"请根据以上天气情况为我推荐合适的奶茶饮品，"
        f"给出2-3款具体推荐并说明有吸引力的推荐理由。"
    )

    result = tea_agent.chat(f"recommend_{city}", message)
    return {
        "city": city,
        "weather": weather_info,
        "recommendation": result["reply"],
    }


@app.get("/api/ai/memory/{session_id}")
def get_memory(session_id: str):
    """获取会话记忆快照 — 演示灵活记忆回溯能力

    返回对话中提取的关键信息点，包括：
    - 偏好类（杯型、糖度、温度）
    - 身份信息类（职业、角色）
    - 询问推荐类
    - 天气相关类
    """
    return tea_agent.get_memory_snapshot(session_id)


@app.delete("/api/ai/memory/{session_id}")
def clear_memory(session_id: str):
    """清除指定会话的全部记忆"""
    tea_agent.clear_memory(session_id)
    return {"status": "cleared", "session_id": session_id}


# ---------------------------------------------------------------------------
# Entry point
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
