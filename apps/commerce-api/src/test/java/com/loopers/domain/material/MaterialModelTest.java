package com.loopers.domain.material;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaterialModelTest {

    private static MaterialContent content(String description, List<String> materialTypes) {
        return new MaterialContent(description, null, null, materialTypes, null, List.of(), null,
            null, null, List.of(), null, null, null);
    }

    @DisplayName("소재를 등록할 때,")
    @Nested
    class Create {
        @DisplayName("사진과 설명만 있어도 게스트 소재가 만들어진다.")
        @Test
        void createsGuestMaterial_withPhotoAndDescriptionOnly() {
            MaterialModel material = new MaterialModel(null, "guest-hash", content("원단 심", null), List.of("uploads/a.jpg"));

            assertAll(
                () -> assertThat(material.getUserId()).isNull(),
                () -> assertThat(material.getGuestToken()).isEqualTo("guest-hash"),
                () -> assertThat(material.getImages()).hasSize(1),
                () -> assertThat(material.getMaterialTypes()).isEmpty()
            );
        }

        @DisplayName("로그인 사용자가 등록하면 guest_token 은 비운다.")
        @Test
        void clearsGuestToken_whenLoggedIn() {
            MaterialModel material = new MaterialModel(1L, "guest-hash", content("원단 심", null), List.of("uploads/a.jpg"));
            assertThat(material.getGuestToken()).isNull();
        }

        @DisplayName("설명이 비어 있으면 INVALID_MATERIAL_INPUT 예외가 발생한다.")
        @Test
        void throws_whenDescriptionBlank() {
            CoreException e = assertThrows(CoreException.class,
                () -> new MaterialModel(null, "g", content("  ", null), List.of("uploads/a.jpg")));
            assertThat(e.getErrorType()).isEqualTo(ErrorType.INVALID_MATERIAL_INPUT);
        }

        @DisplayName("사진이 6장이면 예외가 발생한다.")
        @Test
        void throws_whenTooManyImages() {
            List<String> six = List.of("1", "2", "3", "4", "5", "6");
            CoreException e = assertThrows(CoreException.class, () -> new MaterialModel(null, "g", content("심", null), six));
            assertThat(e.getErrorType()).isEqualTo(ErrorType.INVALID_MATERIAL_INPUT);
        }

        @DisplayName("'모름'을 다른 선택지와 함께 고르면 예외가 발생한다.")
        @Test
        void throws_whenUnknownWithOthers() {
            CoreException e = assertThrows(CoreException.class,
                () -> new MaterialModel(null, "g", content("심", List.of("모름", "플라스틱")), List.of("a")));
            assertThat(e.getErrorType()).isEqualTo(ErrorType.INVALID_MATERIAL_INPUT);
        }

        @DisplayName("분류에 없는 값을 고르면 예외가 발생한다.")
        @Test
        void throws_whenUnknownOption() {
            CoreException e = assertThrows(CoreException.class,
                () -> new MaterialModel(null, "g", content("심", List.of("강철")), List.of("a")));
            assertThat(e.getErrorType()).isEqualTo(ErrorType.INVALID_MATERIAL_INPUT);
        }
    }
}
