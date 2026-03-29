package ru.kulsinbai.bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import ru.kulsinbai.bot.config.ReportAppProperties;

@SpringBootApplication
@EnableConfigurationProperties(ReportAppProperties.class)
@EnableScheduling
public class KulsinbaiMediaBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(KulsinbaiMediaBotApplication.class, args);
    }
}