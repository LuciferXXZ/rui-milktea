"""
TeaShopAgent — Simple AI chatbot with memory (no LangChain dependency)

Uses OpenAI API directly via httpx, Redis for session memory,
and a built-in QWeather function for weather-linked recommendations.
"""

import json
from datetime import timedelta

import redis

from config import OPENAI_API_KEY, OPENAI_BASE_URL, OPENAI_MODEL, QWEATHER_API_KEY, REDIS_HOST, REDIS_PORT, REDIS_PASSWORD
from tools.qweather import get_weather

SYSTEM_PROMPT = """你是「瑞茶」奶茶店的AI点单助手，名叫"小瑞"。

你的核心能力：
1. 推荐饮品：根据天气、用户口味偏好推荐合适的奶茶
2. 记录偏好：记住用户提到的口味、杯型、糖度、温度等要求
3. 灵活记忆回溯：能回忆起对话历史中的多个关键信息点

关键行为准则：
- 记住用户的杯型选择、糖度偏好、温度要求、身份角色、历史提问
- 当用户提出新请求时，综合所有历史记忆点给出更精准的回应
- 语气亲切活泼，像朋友一样交流，使用适当的emoji

菜单参考：
经典系列：经典珍珠奶茶 ¥18、黑糖珍珠鲜奶 ¥21、芋圆奶茶 ¥19、红豆奶茶 ¥18、布丁奶茶 ¥20、椰果奶茶 ¥17、仙草冻奶茶 ¥18、焦糖珍珠奶茶 ¥19、奥利奥奶茶 ¥21、琥珀珍珠奶茶 ¥18、三拼奶茶 ¥22、椰奶珍珠 ¥20、黑钻奶茶 ¥18
果茶系列：杨枝甘露 ¥24、多肉葡萄 ¥26、满杯红柚 ¥23、冰爽芒果波波茶 ¥22、草莓多多 ¥24、葡萄多多 ¥22、百香果绿茶 ¥17、冰爽柠檬茶 ¥16、荔枝多多 ¥23、西瓜啵啵 ¥18、金桔柠檬茶 ¥15、奇异果波波 ¥22、芒果西番莲 ¥21、凤梨四季春 ¥20、橙香茉莉 ¥19
茶饮系列：茉莉绿茶 ¥14、四季春茶 ¥15、桃子乌龙茶 ¥19、白桃乌龙 ¥21、桂花乌龙 ¥17、铁观音奶茶 ¥19、龙井奶绿 ¥22、乌龙玛奇朵 ¥20、大红袍奶茶 ¥24
特色系列：芝士奶盖草莓 ¥25、芝士奶盖绿茶 ¥23、抹茶拿铁 ¥22、巧克力奶茶 ¥21、芋泥波波茶 ¥23、芒果芝士奶盖 ¥25、黑糖波波鲜奶 ¥23、焦糖玛奇朵 ¥23、奥利奥芝士奶茶 ¥24、杨枝甘露冰冰茶 ¥26、提拉米苏奶茶 ¥25、雪顶咖啡奶茶 ¥24、牛油果奶昔 ¥25
咖啡系列：生椰拿铁 ¥22、鸳鸯奶茶 ¥20、提神咖啡奶茶 ¥20、榛果拿铁 ¥23、摩卡奶茶 ¥22、焦糖拿铁 ¥21
热饮系列：暖心红糖姜茶 ¥16、蜂蜜柚子茶 ¥16、桂圆红枣茶 ¥17、燕麦牛奶 ¥18、黑芝麻糊奶茶 ¥19、姜汁撞奶 ¥18
特调系列：玫瑰奶茶 ¥21、桂花酒酿奶茶 ¥20、薰衣草奶茶 ¥19、薄荷巧克力奶茶 ¥20、紫薯奶茶 ¥19、南瓜拿铁 ¥22、栗子奶茶 ¥23

当你需要查询天气时，告诉我城市名，我会为你查询实时天气并给出推荐！"""


class TeaShopAgent:

    def __init__(self):
        self.redis_client = redis.Redis(
            host=REDIS_HOST,
            port=REDIS_PORT,
            password=REDIS_PASSWORD or None,
            decode_responses=True,
        )

    # ------------------------------------------------------------------
    # Memory helpers
    # ------------------------------------------------------------------
    def _get_memory_key(self, session_id: str) -> str:
        return f"tea:memory:{session_id}"

    def _load_memory(self, session_id: str) -> list:
        key = self._get_memory_key(session_id)
        data = self.redis_client.get(key)
        if data:
            return json.loads(data)
        return []

    def _save_memory(self, session_id: str, history: list):
        key = self._get_memory_key(session_id)
        if len(history) > 40:
            history = history[-40:]
        self.redis_client.setex(
            key,
            timedelta(hours=1),
            json.dumps(history, ensure_ascii=False),
        )

    # ------------------------------------------------------------------
    # Chat
    # ------------------------------------------------------------------
    def chat(self, session_id: str, user_message: str) -> dict:
        """Process a user message and return AI reply with memory."""
        history = self._load_memory(session_id)

        # Build messages array for OpenAI API
        import httpx

        messages = [{"role": "system", "content": SYSTEM_PROMPT}]
        messages.extend(history)
        messages.append({"role": "user", "content": user_message})

        # Try calling OpenAI API
        reply = self._call_openai(messages)

        # Persist the new turn
        history.append({"role": "user", "content": user_message})
        history.append({"role": "assistant", "content": reply})
        self._save_memory(session_id, history)

        return {
            "session_id": session_id,
            "reply": reply,
            "memory_count": len(history),
        }

    def _call_openai(self, messages: list) -> str:
        """Call OpenAI API. Falls back to a rule-based response if API key is not set."""
        import httpx

        if not OPENAI_API_KEY:
            return self._fallback_reply(messages[-1]["content"] if messages else "")

        try:
            with httpx.Client(timeout=30.0) as client:
                resp = client.post(
                    f"{OPENAI_BASE_URL}/chat/completions",
                    headers={
                        "Authorization": f"Bearer {OPENAI_API_KEY}",
                        "Content-Type": "application/json",
                    },
                    json={
                        "model": OPENAI_MODEL,
                        "messages": messages,
                        "temperature": 0.7,
                        "max_tokens": 500,
                    },
                )
                if resp.status_code == 200:
                    data = resp.json()
                    return data["choices"][0]["message"]["content"]
                else:
                    return self._fallback_reply(messages[-1]["content"] if messages else "")
        except Exception:
            return self._fallback_reply(messages[-1]["content"] if messages else "")

    def _fallback_reply(self, user_message: str) -> str:
        """Simple rule-based fallback when OpenAI API is not available."""
        msg = user_message.lower()

        # Weather-related
        if any(kw in msg for kw in ["天气", "下雨", "晴天", "冷", "热", "降温"]):
            city = "北京"
            for c in ["北京", "上海", "广州", "深圳", "杭州", "成都", "武汉"]:
                if c in user_message:
                    city = c
                    break
            weather_info = get_weather(QWEATHER_API_KEY, city)
            return (
                f"{weather_info}\n\n"
                f"根据天气情况，我的推荐是：\n"
                f"🌧️ 如果是雨天/冷天：来一杯暖心红糖姜茶(¥16)暖暖身子！或者经典珍珠奶茶(¥18)也很不错～\n"
                f"☀️ 如果是晴天/热天：推荐冰爽柠檬茶(¥16)或百香果绿茶(¥17)，清爽解暑！\n"
                f"💡 想了解其他口味，随时告诉我你的偏好哦～"
            )

        # Recommendations
        if any(kw in msg for kw in ["推荐", "建议", "什么好喝", "喝什么", "点"]):
            return (
                "给你推荐几款热门饮品：\n"
                "🌟 经典珍珠奶茶 ¥18 — 经典中的经典，Q弹珍珠+香浓奶茶\n"
                "🌟 冰爽芒果波波茶 ¥22 — 果味清新，夏日必选\n"
                "🌟 芝士奶盖草莓 ¥25 — 奶盖控的最爱，酸甜可口\n"
                "🌟 暖心红糖姜茶 ¥16 — 温暖舒心，姨妈期好伴侣\n\n"
                "告诉我你的口味偏好（甜的/清爽的/浓郁的），我可以更精准推荐哦～"
            )

        # Greetings
        if any(kw in msg for kw in ["你好", "嗨", "hello", "hi", "在吗"]):
            return (
                "嗨～欢迎来到瑞茶！🧋 我是你的AI点单助手小瑞～\n"
                "我可以帮你：\n"
                "📋 推荐饮品 — 告诉我你的口味偏好\n"
                "🌤️ 天气推荐 — 根据天气给你搭配最合适的茶\n"
                "💾 记住偏好 — 我会记住你喜欢的口味、杯型、糖度\n\n"
                "今天想喝点什么呢？"
            )

        # Default
        return (
            "收到你的消息啦～🧋\n"
            "想喝奶茶了吗？告诉我你的口味（甜一点/清爽一点/浓郁一点的），"
            "或者直接说你想尝试的类型，小瑞来帮你挑！"
            "也可以问问我关于天气推荐的饮品哦～"
        )

    # ------------------------------------------------------------------
    # Memory snapshot
    # ------------------------------------------------------------------
    def get_memory_snapshot(self, session_id: str) -> dict:
        history = self._load_memory(session_id)
        key_points = []

        for msg in history:
            if msg["role"] != "user":
                continue
            content = msg["content"]
            if any(kw in content for kw in ["杯", "糖", "冰", "温度", "热", "常温", "少糖", "半糖", "全糖", "无糖", "三分", "少冰", "多冰", "去冰"]):
                key_points.append({"type": "偏好", "content": content})
            elif any(kw in content for kw in ["推荐", "建议", "什么好喝", "喝什么"]):
                key_points.append({"type": "询问推荐", "content": content})
            elif any(kw in content for kw in ["我是", "我做", "我的工作", "职业", "上班"]):
                key_points.append({"type": "身份信息", "content": content})
            elif any(kw in content for kw in ["天气", "下雨", "晴天", "冷", "热"]):
                key_points.append({"type": "天气相关", "content": content})

        return {
            "session_id": session_id,
            "total_messages": len(history),
            "key_points": key_points,
        }

    def clear_memory(self, session_id: str):
        key = self._get_memory_key(session_id)
        self.redis_client.delete(key)


tea_agent = TeaShopAgent()
