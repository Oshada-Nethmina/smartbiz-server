package com.smartbiz.smartbiz_backend.config;

import com.smartbiz.smartbiz_backend.enums.ReportPeriod;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Lets clients send ?period=monthly in any letter case. */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, ReportPeriod.class,
                value -> ReportPeriod.valueOf(value.trim().toUpperCase(Locale.ROOT)));
    }
}
