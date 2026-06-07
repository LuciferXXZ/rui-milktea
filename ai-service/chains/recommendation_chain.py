"""LCEL 多模型动态路由链

根据用户意图复杂度，将请求路由到不同模型:
- DeepSeek: 基础闲聊、天气推荐、简单点单
- GPT: 复杂推理、个性化多轮对话
"""

from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser
from langchain_openai import ChatOpenAI
from config import settings

# --- 模型定义 ---
deepseek_llm = ChatOpenAI(
    model="deepseek-chat",
    api_key=settings.deepseek_api_key,
    base_url=settings.deepseek_base_url,
    temperature=0.7,
    max_tokens=1024,
)

gpt_llm = None
if settings.openai_api_key:
    gpt_llm = ChatOpenAI(
        model="gpt-4o-mini",
        api_key=settings.openai_api_key,
        temperature=0.7,
        max_tokens=1024,
    )


def _complexity_check(user_input: str) -> bool:
    """简单规则判断是否需要复杂推理
    复杂关键词: 对比、推荐理由、搭配、偏好、帮我决定
    """
    complex_keywords = ["对比", "哪个好", "推荐", "搭配", "帮我决定", "建议", "为什么", "区别", "适合"]
    return any(kw in user_input for kw in complex_keywords)


def get_llm_for_request(user_input: str):
    """根据意图复杂度动态路由模型"""
    if gpt_llm and _complexity_check(user_input):
        return gpt_llm
    return deepseek_llm


# --- 推荐链 ---
recommendation_prompt = ChatPromptTemplate.from_messages([
    ("system", """你是 Rui Tea 奶茶店的 AI 推荐师。根据天气、顾客偏好和心情，推荐最合适的饮品。

推荐原则:
- 天气热 (>28°C): 优先冰饮、果茶
- 天气冷 (<15°C): 优先热饮、姜茶、奶茶
- 下雨天: 推荐暖饮、巧克力类
- 心情不好: 推荐甜饮、巧克力
- 提神需求: 推荐咖啡类、抹茶类
- 健康需求: 推荐纯茶、果茶

输出格式: 推荐1-2款饮品，给出简短理由。"""),
    ("user", "天气: {weather}\n偏好: {preference}\n心情: {mood}\n请为我推荐饮品。")
])

recommendation_chain = recommendation_prompt | deepseek_llm | StrOutputParser()


# --- 闲聊链 ---
chat_prompt = ChatPromptTemplate.from_messages([
    ("system", "你是 Rui Tea 奶茶店的 AI 助手，友好、专业地帮助顾客了解饮品和下单。"),
    ("user", "{input}")
])

chat_chain = chat_prompt | deepseek_llm | StrOutputParser()


async def get_recommendation(weather: str = "", preference: str = "", mood: str = "") -> str:
    return await recommendation_chain.ainvoke({
        "weather": weather or "未知",
        "preference": preference or "无特别偏好",
        "mood": mood or "正常"
    })


async def chat(input_text: str) -> str:
    return await chat_chain.ainvoke({"input": input_text})
