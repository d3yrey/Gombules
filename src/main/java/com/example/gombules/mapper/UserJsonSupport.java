package com.example.gombules.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserJsonSupport {

    private final ObjectMapper objectMapper;//jsona cevirmek ve jsondan cevrmek ucun objectmapper lazimdir
    //dtodan entityye cevirmek ucun
    @Named("dislikedFoodsToJson")
    @SneakyThrows
    public String toDislikedFoodsJson(List<String> foods) {
        return objectMapper.writeValueAsString(foods != null ? foods : List.of());
    }
    //entityden dtoya ceivrmek ucun
    @Named("dislikedFoodsFromJson")
    @SneakyThrows//checked exceptionlari kecmek ucun
    public List<String> fromDislikedFoodsJson(String json) {
        if (json == null || json.isBlank()) return List.of();
        return objectMapper.readValue(json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
    }
}