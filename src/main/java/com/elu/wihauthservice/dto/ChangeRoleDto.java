package com.elu.wihauthservice.dto;

import com.elu.wihauthservice.model.enums.RoleTypeUser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ChangeRoleDto {
    public String email;
    public RoleTypeUser roleType;
}
