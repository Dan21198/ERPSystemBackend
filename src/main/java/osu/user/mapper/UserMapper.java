package osu.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import osu.auth.model.RegisterUserDto;
import osu.user.model.User;
import osu.user.model.UserDto;

import java.util.List;


@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "id", ignore = true)
    User toEntity(UserDto userDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    User toEntity(RegisterUserDto registerUserDto);

    List<UserDto> toDtos(List<User> users);
}