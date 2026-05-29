package com.inmobile.test.mapper;

import com.inmobile.test.dtos.LeaderboardEntryDTO;
import com.inmobile.test.dtos.UserDTO;
import com.inmobile.test.dtos.requests.CreateUserRequest;
import com.inmobile.test.dtos.responses.CreateUserResponse;
import com.inmobile.test.models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "password", ignore = true)
    User toUser(CreateUserRequest request);

    CreateUserResponse toUserResponse(User user);

    UserDTO toUserDTO(User user);

    LeaderboardEntryDTO toLeaderboardEntryDTO(User user);
}
