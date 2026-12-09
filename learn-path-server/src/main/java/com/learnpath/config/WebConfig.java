package com.learnpath.config;

import com.learnpath.filter.TokenParseFilter;
import com.learnpath.interceptor.LoginInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private LoginInterceptor loginInterceptor;

    @Resource
    private com.learnpath.interceptor.RoleInterceptor roleInterceptor;

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
        registry.addViewController("/admin").setViewName("forward:/admin/index.html");
        registry.addViewController("/admin/").setViewName("forward:/admin/index.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Paths.get(System.getProperty("user.dir"), "..", "upload").normalize().toAbsolutePath() + "/";
        registry.addResourceHandler("/upload/**").addResourceLocations("file:" + uploadPath);
        registry.addResourceHandler("/admin/**").addResourceLocations("classpath:/admin/");
        registry.addResourceHandler("/**").addResourceLocations("classpath:/static/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/", "/index.html",
                        "/admin", "/admin/**",
                        "/static/**",
                        "/upload/**",
                        "/user/login", "/user/register", "/user/resetPassword",
                        "/*/front/**",
                        "/*/info/**"
                );
        registry.addInterceptor(roleInterceptor).addPathPatterns("/**");
    }

    @Bean
    public TokenParseFilter tokenParseFilter() {
        return new TokenParseFilter();
    }
}
