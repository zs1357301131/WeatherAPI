package com.weather.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.weather.dto.WeatherResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import redis.clients.jedis.Jedis;

@Service
public class WeatherService {

    @Value("${WEATHER_API_KEY}")
    private String API_KEY;

    private final RestTemplate restTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String BASE_URL = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/"; // [location]/[date1]/[date2]?key=YOUR_API_KEY

    public WeatherService(RestTemplate restTemplate, RedisTemplate<String, Object> redisTemplate) {
        this.restTemplate = restTemplate;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 以下内容将检索city未来15天的天气预报，从当天开始的午夜（请求地点的当地时间）开始。
     * 比如2025.09.20为当天日期，则从09.20 T 00：00：00到10.04 T 23：00：00都被记录
     */
    public Object getWeather(String city){  // 存入的是一个对象，得到的是一个object类
        long startTime = System.currentTimeMillis();
        Object response = redisTemplate.opsForValue().get(city);
        if(response == null){
            response = (WeatherResponse) restTemplate.getForObject(BASE_URL + city + "?key=" + API_KEY, WeatherResponse.class);
            redisTemplate.opsForValue().set(city, response, 3600, TimeUnit.SECONDS);
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            System.out.println(city + "未查询到-用时：" + duration + "ms");
        }
        else{
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            System.out.println(city + "-查询到-用时：" + duration + "ms");
        }
        return response;
    }

    public Object getWeather(String city, String date1){ // 以下内容将检索city date1对应单日的天气数据，支持yyyy-MM-ddTHH
        long startTime = System.currentTimeMillis();
        Object response = redisTemplate.opsForValue().get(city + ":" + date1); // 最高优先级
        if(response == null){  // 未查到，需要判断date1是否在未来的15天以内，如果在，需要判断是否已经存在缓存中
            LocalDate startDate = Instant.ofEpochMilli(startTime)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            LocalDate endDate = startDate.plusDays(15);

            String targetDateStr = date1.substring(0, 10);
            LocalDate targetDate = LocalDate.parse(targetDateStr, DateTimeFormatter.ISO_LOCAL_DATE);

            boolean isWithin15Days = targetDate.isAfter(startDate.minusDays(1)) // 大于等于startDate
                    && targetDate.isBefore(endDate.plusDays(1)); // 小于等于endDate

            if(isWithin15Days){
                response = redisTemplate.opsForValue().get(city);
                if(response == null){  // 不存在，需要重新构建缓存
                    response = restTemplate.getForObject(BASE_URL + city + "/" + date1 + "?key=" + API_KEY, WeatherResponse.class);
                    redisTemplate.opsForValue().set(city + ":" + date1, response, 3600, TimeUnit.SECONDS);
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;
                    System.out.println(city + "-" + date1 + "都未查询到-用时：" + duration + "ms");
                }
                else{   // 存在，提取即可
                    response = RedisDateTimeExtractor(city, targetDate);
                    long endTime = System.currentTimeMillis();
                    long duration = endTime - startTime;
                    System.out.println(city + "-查询到-" + date1 + "未查询到-用时：" + duration + "ms");
                }
            }
        }
        else{
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            System.out.println(city + "-" + date1 + "-查询到-用时：" + duration + "ms");
        }
        return response;
    }

    public Object getWeather(String city, String date1, String date2){  //以下内容将检索city date1到date2对应单日的天气数据
        long startTime = System.currentTimeMillis();
        Object response = redisTemplate.opsForValue().get(city + ":" + date1 + ":" + date2);
        if(response == null){
            response = restTemplate.getForObject(BASE_URL + city + "/" + date1 + "/" + date2 + "?key=" + API_KEY, String.class);
            redisTemplate.opsForValue().set(city + ":" + date1 + ":" + date2, response, 3600, TimeUnit.SECONDS);
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            System.out.println(city + "未查询到-用时：" + duration + "ms");
        }
        else{
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            System.out.println(city + "-查询到-用时：" + duration + "ms");
        }
        return response;
    }

    private Object RedisDateTimeExtractor(String key, LocalDate targetDate){
        Jedis jedis = null;
        try {
            jedis = new Jedis("localhost", 6379);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String jsonStr = jedis.get(key);
        ObjectMapper objectMapper = new ObjectMapper();
        try{
            JsonNode rootNode = objectMapper.readTree(jsonStr);
            JsonNode daysNode = rootNode.get("days");
            if(daysNode != null && daysNode.isArray()){
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                for(JsonNode dayNode : daysNode){
                    String dayDatetime = dayNode.get("datetime").asText();
                    LocalDate dayDayTime = LocalDate.parse(dayDatetime, formatter);
                    if(targetDate.isEqual(dayDayTime)){
                        return dayNode;
                    }
                }
            }
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
