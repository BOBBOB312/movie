package com.movie.auth.dto;

public class AuthDtos {
    public static class RegisterReq {
        public String username;
        public String email;
        public String password;
    }

    public static class LoginReq {
        public String username;
        public String password;
        public String deviceId;
    }

    public static class RefreshReq {
        public String refreshToken;
        public String deviceId;
    }

    public static class LogoutReq {
        public String accessToken;
        public String deviceId;
    }

    public static class TokenResp {
        public String accessToken;
        public String refreshToken;
        public long expiresIn;

        public TokenResp(String accessToken, String refreshToken, long expiresIn) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresIn = expiresIn;
        }
    }
}
