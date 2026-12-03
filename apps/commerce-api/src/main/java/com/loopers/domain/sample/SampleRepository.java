package com.loopers.domain.sample;

import java.util.List;
import java.util.Optional;

public interface SampleRepository {
    List<Sample> findAll();

    Optional<Sample> find(String sampleId);
}
