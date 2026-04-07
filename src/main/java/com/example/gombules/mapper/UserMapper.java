package com.example.gombules.mapper;

import com.example.gombules.dao.entity.User;
import com.example.gombules.model.request.OngoingUserRequest;
import com.example.gombules.model.request.RegistrationRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = UserJsonSupport.class)
public interface UserMapper {

    /**
     * RegistrationRequest → User entity
     * weight, height, goal, activityLevel, motivationLevel, healthNotes, dislikedFoods
     * bu mərhələdə boş qalır — sonra OngoingUserRequest ilə doldurulacaq.
     */
    //
    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "name",          source = "fullName")
    @Mapping(target = "weight",        ignore = true)
    @Mapping(target = "height",        ignore = true)
    @Mapping(target = "goal",          ignore = true)
    @Mapping(target = "motivationLevel", ignore = true)
    @Mapping(target = "activityLevel", ignore = true)
    @Mapping(target = "healthNotes",   ignore = true)
    @Mapping(target = "dislikedFoods", ignore = true)
    //user entitye cevirir registration vaxti istifadecei yaradir
    User toUser(RegistrationRequest request);

    /**
     * OngoingUserRequest məlumatları ilə mövcud User-i yeniləyir.
     * id, name, email, phone, age, gender, country, createdAt toxunulmur.
     */
    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "createdAt",     ignore = true)
    @Mapping(target = "name",          ignore = true)
    @Mapping(target = "email",         ignore = true)
    @Mapping(target = "phone",         ignore = true)
    @Mapping(target = "age",           ignore = true)
    @Mapping(target = "gender",        ignore = true)
    @Mapping(target = "country",       ignore = true)
    @Mapping(target = "weight",        source = "weightKg")
    @Mapping(target = "height",        source = "heightCm")
    @Mapping(target = "goal",          expression = "java(request.getGoal().getCode())")
    @Mapping(target = "dislikedFoods", source = "dislikedFoods", qualifiedByName = "dislikedFoodsToJson")
    //ongoinguserrequestden gelen melumatlarla useri yeniləyir
    void updateUserFromOngoing(OngoingUserRequest request, @MappingTarget User user);
}