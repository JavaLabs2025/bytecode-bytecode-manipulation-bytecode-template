package org.example.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.experimental.UtilityClass;
import org.example.service.util.ObjectMapperUtil;

@UtilityClass
public class ObjectMapperConfiguration {
    public static ObjectMapperUtil getObjectMapper() {
        return new ObjectMapperUtil(new ObjectMapper());
    }
}
