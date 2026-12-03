package com.loopers.interfaces.api.upload;

import com.loopers.support.error.ErrorType;
import com.loopers.support.error.ValidationErrorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UploadV1Dto {

    @ValidationErrorType(ErrorType.INVALID_MATERIAL_INPUT)
    public record PrepareRequest(
        @Size(max = 255) String fileName,
        @NotBlank(message = "contentType을 입력해 주세요.") String contentType,
        @NotNull(message = "sizeBytes를 입력해 주세요.") Long sizeBytes
    ) {
    }
}
