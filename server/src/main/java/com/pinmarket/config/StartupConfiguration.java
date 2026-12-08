package com.pinmarket.config;
import com.pinmarket.service.MinioStorageService;import org.springframework.boot.context.event.ApplicationReadyEvent;import org.springframework.context.event.EventListener;import org.springframework.stereotype.Component;
@Component public class StartupConfiguration {
 private final MinioStorageService storage;public StartupConfiguration(MinioStorageService storage){this.storage=storage;}
 @EventListener public void initializeBucket(ApplicationReadyEvent event){storage.initialize();}
}
