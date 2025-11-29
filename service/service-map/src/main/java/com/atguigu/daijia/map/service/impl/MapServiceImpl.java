package com.atguigu.daijia.map.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.daijia.common.execption.GuiguException;
import com.atguigu.daijia.common.result.ResultCodeEnum;
import com.atguigu.daijia.map.service.MapService;
import com.atguigu.daijia.model.form.map.CalculateDrivingLineForm;
import com.atguigu.daijia.model.vo.map.DrivingLineVo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class MapServiceImpl implements MapService {

    @Value("${tencent.map.key}")
    private String key;    // 腾讯地图服务

    @Resource
    private RestTemplate restTemplate;

    @Override
    public DrivingLineVo calculateDrivingLine(CalculateDrivingLineForm calculateDrivingLineForm) {
        String url = "https://apis.map.qq.com/ws/direction/v1/driving/?from={from}&to={to}&key={key}";
        //用来封装from,to,key
        //注意：是纬经度，中间使用逗号隔开
        Map<String,String> map = new HashMap<>();
        map.put("from", calculateDrivingLineForm.getStartPointLatitude()+","+calculateDrivingLineForm.getStartPointLongitude());
        map.put("to", calculateDrivingLineForm.getEndPointLatitude()+","+calculateDrivingLineForm.getEndPointLongitude());
        map.put("key", key);

        JSONObject result = restTemplate.getForObject(url, JSONObject.class, map);
        if (result.getIntValue("status") != 0){
            throw new GuiguException(ResultCodeEnum.MAP_FAIL);
        }

        //获取第一条路线就是最优路线
        JSONObject o = result.getJSONObject("result").getJSONArray("routes").getJSONObject(0);

        DrivingLineVo drivingLineVo = new DrivingLineVo();
        //获取距离(向上保留两位数字)
        drivingLineVo.setDistance(o.getBigDecimal("distance").divide(new BigDecimal(1000).setScale(2, RoundingMode.HALF_UP)));
        //时间
        drivingLineVo.setDuration(o.getBigDecimal("duration"));
        //经纬度
        drivingLineVo.setPolyline(o.getJSONArray("polyline"));

        return drivingLineVo;
    }
}
