package com.example.movie.service;

import com.example.movie.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    private static class CaptchaRecord {
        String code;
        long expireTime;
        public CaptchaRecord(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
    }

    // JVM 内存存储验证码映射 <Email, Captcha>
    private final ConcurrentHashMap<String, CaptchaRecord> cache = new ConcurrentHashMap<>();

    public void sendVerificationCode(String email) {
        // 生成 6 位纯数字验证码
        String code = String.format("%06d", new Random().nextInt(1000000));
        
        // 从数据库动态获取配置
        String subject = sysConfigMapper.findByKey("EMAIL_SUBJECT").getConfigValue();
        String template = sysConfigMapper.findByKey("EMAIL_TEMPLATE").getConfigValue();
        int expireMinutes = Integer.parseInt(sysConfigMapper.findByKey("CAPTCHA_EXPIRE").getConfigValue());
        
        // 渲染文本发送
        String text = String.format(template, code, expireMinutes);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("2501025420@qq.com");
        message.setTo(email);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);

        // 刷新缓存
        cache.put(email, new CaptchaRecord(code, System.currentTimeMillis() + expireMinutes * 60 * 1000L));
    }

    public boolean verifyCode(String email, String code) {
        CaptchaRecord record = cache.get(email);
        if (record == null) return false;
        if (System.currentTimeMillis() > record.expireTime) {
            cache.remove(email); // 过期
            return false;
        }
        boolean match = record.code.equals(code);
        if (match) {
            cache.remove(email); // 验证成功后清理掉，防止重用
        }
        return match;
    }
}
