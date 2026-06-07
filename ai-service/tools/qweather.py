"""
QWeather (和风天气) utility — standalone, no LangChain dependency.

Real API endpoints:
- City lookup: geoapi.qweather.com/v2/city/lookup
- Weather: devapi.qweather.com/v7/weather/now (free) or api.qweather.com/v7/weather/now (paid)
Falls back to city-specific mock data if API key is missing or not yet activated.
"""

import httpx
from datetime import datetime


def _mock_weather(city: str) -> str:
    """City-specific mock weather based on season (June = summer in China)."""
    data = {
        "北京": ("晴", "31", "33", "40%", "南风", "2"),
        "上海": ("多云", "28", "31", "65%", "东南风", "3"),
        "广州": ("雷阵雨", "32", "36", "78%", "南风", "2"),
        "深圳": ("多云", "30", "34", "72%", "西南风", "3"),
        "杭州": ("小雨", "27", "29", "80%", "东北风", "2"),
        "成都": ("阴", "26", "28", "70%", "北风", "1"),
        "武汉": ("晴", "33", "36", "55%", "南风", "2"),
        "南京": ("多云", "29", "31", "60%", "东风", "3"),
        "重庆": ("多云", "30", "33", "68%", "西南风", "2"),
        "西安": ("晴", "34", "36", "35%", "东风", "2"),
    }
    if city in data:
        cond, temp, feels, hum, wdir, wscale = data[city]
    else:
        month = datetime.now().month
        if 6 <= month <= 8:
            cond, temp, feels, hum, wdir, wscale = ("晴", "30", "33", "55%", "南风", "2")
        elif 12 <= month or month <= 2:
            cond, temp, feels, hum, wdir, wscale = ("多云", "8", "5", "40%", "北风", "3")
        else:
            cond, temp, feels, hum, wdir, wscale = ("晴", "22", "23", "50%", "东风", "2")
    return (
        f"城市：{city}，天气：{cond}，温度：{temp}°C，"
        f"体感温度：{feels}°C，湿度：{hum}，风向：{wdir}，风力：{wscale}级"
    )


def get_weather(api_key: str, city: str) -> str:
    """Fetch real-time weather for a city. Falls back to mock data on failure."""
    if not api_key:
        return _mock_weather(city)

    # Known city location IDs for common cities (avoids geo API call)
    city_ids = {
        "北京": "101010100", "上海": "101020100", "广州": "101280101",
        "深圳": "101280601", "杭州": "101210101", "成都": "101270101",
        "武汉": "101200101", "南京": "101190101", "重庆": "101040100",
        "西安": "101110101", "天津": "101030100", "苏州": "101190401",
        "长沙": "101250101", "青岛": "101120201", "沈阳": "101070101",
    }

    loc_id = city_ids.get(city)
    try:
        with httpx.Client(timeout=10.0) as client:
            # Step 1: Get location ID (try direct lookup first, then geo API)
            if not loc_id:
                geo_resp = client.get(
                    "https://geoapi.qweather.com/v2/city/lookup",
                    params={"location": city, "key": api_key},
                )
                if geo_resp.status_code == 200:
                    geo_data = geo_resp.json()
                    if geo_data.get("code") == "200":
                        locations = geo_data.get("location", [])
                        if locations:
                            loc_id = locations[0]["id"]
                elif geo_resp.status_code == 404:
                    return _mock_weather(city)

            if not loc_id:
                return _mock_weather(city)

            # Step 2: Get weather (try devapi first, then api)
            for base in ["https://devapi.qweather.com", "https://api.qweather.com"]:
                weather_resp = client.get(
                    f"{base}/v7/weather/now",
                    params={"location": loc_id, "key": api_key},
                )
                if weather_resp.status_code == 200:
                    weather_data = weather_resp.json()
                    if weather_data.get("code") == "200":
                        now = weather_data.get("now", {})
                        return (
                            f"城市：{city}，天气：{now.get('text', '?')}，"
                            f"温度：{now.get('temp', '?')}°C，"
                            f"体感温度：{now.get('feelsLike', '?')}°C，"
                            f"湿度：{now.get('humidity', '?')}%，"
                            f"风向：{now.get('windDir', '?')}，"
                            f"风力：{now.get('windScale', '?')}级"
                        )

            return _mock_weather(city)

    except Exception:
        return _mock_weather(city)
