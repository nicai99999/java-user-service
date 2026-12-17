package com.chaoyi.test_w2_9_20.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static final String KEY = "chao";
	
	//接收业务数据,生成token并返回
    public static String genToken(Map<String, Object> claims) {
        return JWT.create()//创建一个JWT构建器，开始建一个新的token
                .withClaim("claims", claims) // 把 claims 放进 token 的载荷里
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 12)) // 设置 token 过期时间为 12 小时
                .sign(Algorithm.HMAC256(KEY));//使用 HMAC256 算法，密钥是 KEY，对 token 签名，对token签名防止被篡改
    }

	//接收token,验证token,并返回业务数据
    public static Map<String, Object> parseToken(String token) {
        return JWT.require(Algorithm.HMAC256(KEY))//创建一个验证器，指定验证用的算法是HMAC256和密钥
                .build()//构建出最终的验证器对象
                .verify(token) // 验证 token
                .getClaim("claims") // 获取 claims 载荷
                .asMap();//把 Claim 对象转成 Map<String, Object>
    }

}
