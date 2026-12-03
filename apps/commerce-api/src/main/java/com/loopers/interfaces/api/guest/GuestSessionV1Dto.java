package com.loopers.interfaces.api.guest;

public class GuestSessionV1Dto {
    public record GuestSessionResponse(String expiresAt) {
    }
}
