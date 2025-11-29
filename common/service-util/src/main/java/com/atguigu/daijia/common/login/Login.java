package com.atguigu.daijia.common.login;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//自定义注解
//
@Target(ElementType.METHOD)//注解作用类型为：方法
@Retention(RetentionPolicy.RUNTIME)//作用时机：运行是作用
public @interface Login {

}
