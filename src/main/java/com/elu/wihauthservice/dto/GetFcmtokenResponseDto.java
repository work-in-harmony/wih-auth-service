package com.elu.wihauthservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GetFcmtokenResponseDto {

    private String email;
    private String fcmToken;
    private Boolean success;

}
