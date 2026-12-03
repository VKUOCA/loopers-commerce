package com.loopers.infrastructure.sample;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loopers.domain.sample.Sample;
import com.loopers.domain.sample.SampleRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** resources/samples.json 을 기동 시 한 번 읽는다 (운영 ERD 에 샘플 테이블 없음) */
@Component
public class JsonSampleRepository implements SampleRepository {

    private final Map<String, Sample> samples = new LinkedHashMap<>();

    public JsonSampleRepository(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource("samples.json").getInputStream()) {
            List<Sample> list = objectMapper.readValue(in, new TypeReference<List<Sample>>() {
            });
            list.forEach(s -> samples.put(s.sampleId(), s));
        } catch (IOException e) {
            throw new UncheckedIOException("samples.json 을 읽지 못했습니다.", e);
        }
    }

    @Override
    public List<Sample> findAll() {
        return List.copyOf(samples.values());
    }

    @Override
    public Optional<Sample> find(String sampleId) {
        return Optional.ofNullable(samples.get(sampleId));
    }
}
