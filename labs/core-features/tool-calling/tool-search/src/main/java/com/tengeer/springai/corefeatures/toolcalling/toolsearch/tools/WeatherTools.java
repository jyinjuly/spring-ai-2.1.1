package com.tengeer.springai.corefeatures.toolcalling.toolsearch.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class WeatherTools {

    @Tool(description = "获取某个城市的天气")
    public String getWeather(@ToolParam(description = "城市名称") String city) {
        return city + "今天（2026-12-31）的天气晴朗！";
    }

}
