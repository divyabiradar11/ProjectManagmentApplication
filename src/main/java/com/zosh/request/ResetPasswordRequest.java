package com.zosh.request;

import lombok.Data;

@Data
public class ResetPasswordRequest {
	
	private String password;
   private String email;
	private String token;


}
