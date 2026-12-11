package com.example.miniEComm.application.auth.api;

import com.example.miniEComm.application.auth.dto.LoginRequestDTO;
import com.example.miniEComm.application.auth.dto.LoginResponseDTO;

public interface AuthModuleInterface {

    LoginResponseDTO login(LoginRequestDTO request);
}