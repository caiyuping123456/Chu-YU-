package com.atguigu.daijia.customer.service.impl;

import com.atguigu.daijia.common.constant.RedisConstant;
import com.atguigu.daijia.common.execption.GuiguException;
import com.atguigu.daijia.common.result.Result;
import com.atguigu.daijia.common.result.ResultCodeEnum;
import com.atguigu.daijia.customer.client.CustomerInfoFeignClient;
import com.atguigu.daijia.customer.service.CustomerService;
import com.atguigu.daijia.model.vo.customer.CustomerLoginVo;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class CustomerServiceImpl implements CustomerService {

    @Resource
    private CustomerInfoFeignClient client;
    @Resource
    private RedisTemplate redisTemplate;

    //微信小程序登录
    @Override
    public String login(String code) {
        //拿着code进行远程调用
        Result<Long> login = client.login(code);
        //判断是否失败
        Integer codeResult = login.getCode();
        if (codeResult!=200) {
            //失败返回错误信息
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        //获取远程调用放回用户id
        Long customerId = login.getData();
        if (customerId==null){
            //判断用户id是否为空，如果为控，放回错误
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        String token = UUID.randomUUID().toString().replaceAll("-", "");
        //将id放到Redis,设置过期时间
        //key:token,value:customerId
        //设置30分钟
        redisTemplate.opsForValue()
                .set(RedisConstant.USER_LOGIN_KEY_PREFIX+token,
                        customerId.toString(),RedisConstant.USER_LOGIN_KEY_TIMEOUT,
                        TimeUnit.SECONDS);
        //放回token
        return token;
    }

    //获取用户信息
    @Override
    public CustomerLoginVo getCustomerInfo(Long customerId) {
        //根据id进行远程调用
        Result<CustomerLoginVo> customerLoginInfo = client.getCustomerLoginInfo(customerId);
        if (customerLoginInfo.getCode().intValue()!=200) {
            throw new GuiguException(customerLoginInfo.getCode(), customerLoginInfo.getMessage());
        }
        CustomerLoginVo data = customerLoginInfo.getData();
        if(data==null){
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        //返回用户信息
        return data;
    }

    /*//获取用户信息
    @Override
    public CustomerLoginVo getCustomerInfo(String token) {
        //根据token查询redis对应的userId
        String customerId = (String) redisTemplate.opsForValue().get(RedisConstant.USER_LOGIN_KEY_PREFIX + token);
        if (!StringUtils.hasText(customerId)) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        //根据id进行远程调用
        Result<CustomerLoginVo> customerLoginInfo = client.getCustomerLoginInfo(Long.parseLong(customerId));
        if (customerLoginInfo.getCode().intValue()!=200) {
            throw new GuiguException(customerLoginInfo.getCode(), customerLoginInfo.getMessage());
        }
        CustomerLoginVo data = customerLoginInfo.getData();
        if(data==null){
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        //返回用户信息
        return data;
    }
*/

}
